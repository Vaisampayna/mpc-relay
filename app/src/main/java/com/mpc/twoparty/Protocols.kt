package com.mpc.twoparty

import java.security.SecureRandom
import kotlin.math.sqrt

/**
 * Semi-honest 2-party MPC protocols.
 *
 * Core primitive: [secureLongSum] — both parties learn a + b without revealing a or b individually.
 *   1. HOST picks random r, sends (a + r)  →  JOINER
 *   2. JOINER sends (a + r + b)            →  HOST
 *   3. HOST computes total = received − r, broadcasts total  →  JOINER
 *   4. Both now know a + b.
 */
object Protocols {

    private val rng = SecureRandom()

    // ── Core: Secure Sum ────────────────────────────────────────────────────

    suspend fun secureLongSum(conn: MpcConnection, isHost: Boolean, local: Long): Long =
        if (isHost) {
            val r = rng.nextLong()
            conn.writeLong(local + r)          // send blinded value
            val totalBlinded = conn.readLong() // receive peer's combo
            val total = totalBlinded - r
            conn.writeLong(total)              // reveal total to peer
            total
        } else {
            val blinded = conn.readLong()      // host's blinded value
            conn.writeLong(blinded + local)    // add our value, send back
            conn.readLong()                    // host reveals total
        }

    // ── Stat 1: Mean ────────────────────────────────────────────────────────

    suspend fun mean(
        conn: MpcConnection, isHost: Boolean, values: LongArray,
        progress: (String, Int) -> Unit
    ): Pair<Double, String> {
        progress("Sharing blinded sums…", 20)
        val totalSum   = secureLongSum(conn, isHost, values.sum())
        progress("Sharing counts…", 55)
        val totalCount = secureLongSum(conn, isHost, values.size.toLong())
        progress("Computing mean…", 90)
        val mean = totalSum.toDouble() / totalCount
        return mean to "μ = ${"%.4f".format(mean)}   (n = $totalCount)"
    }

    // ── Stat 2 & 3: Variance / Std Dev ─────────────────────────────────────

    suspend fun variance(
        conn: MpcConnection, isHost: Boolean, values: LongArray,
        progress: (String, Int) -> Unit
    ): Pair<Double, String> {
        progress("Sharing blinded sum…", 15)
        val totalSum   = secureLongSum(conn, isHost, values.sum())
        progress("Sharing blinded sum-of-squares…", 40)
        val totalSumSq = secureLongSum(conn, isHost, values.sumOf { it * it })
        progress("Sharing count…", 65)
        val totalCount = secureLongSum(conn, isHost, values.size.toLong())
        progress("Computing variance…", 90)
        val mu  = totalSum.toDouble() / totalCount
        val v   = (totalSumSq.toDouble() / totalCount) - mu * mu
        return v to "σ² = ${"%.4f".format(v)}   (n = $totalCount)"
    }

    suspend fun stdDev(
        conn: MpcConnection, isHost: Boolean, values: LongArray,
        progress: (String, Int) -> Unit
    ): Pair<Double, String> {
        val (v, _) = variance(conn, isHost, values) { msg, p -> progress(msg, p * 9 / 10) }
        progress("Computing std-dev…", 95)
        val sd = sqrt(v.coerceAtLeast(0.0))
        return sd to "σ = ${"%.4f".format(sd)}"
    }

    // ── Stat 4: Median (secure binary search) ──────────────────────────────

    suspend fun median(
        conn: MpcConnection, isHost: Boolean, values: LongArray,
        progress: (String, Int) -> Unit
    ): Pair<Double, String> {
        val localMin   = values.min()
        val localMax   = values.max()
        val localCount = values.size.toLong()

        progress("Exchanging value ranges…", 5)

        // Exchange min / max / count in the open (acceptable leakage)
        val (globalMin, globalMax, totalCount) = if (isHost) {
            conn.writeLong(localMin); conn.writeLong(localMax); conn.writeLong(localCount)
            val pMin = conn.readLong(); val pMax = conn.readLong(); val pCnt = conn.readLong()
            val gMin = minOf(localMin, pMin); val gMax = maxOf(localMax, pMax)
            val tot  = localCount + pCnt
            conn.writeLong(gMin); conn.writeLong(gMax); conn.writeLong(tot)
            Triple(gMin, gMax, tot)
        } else {
            val pMin = conn.readLong(); val pMax = conn.readLong(); val pCnt = conn.readLong()
            conn.writeLong(localMin); conn.writeLong(localMax); conn.writeLong(localCount)
            Triple(conn.readLong(), conn.readLong(), conn.readLong())
        }

        val kRank = (totalCount + 1) / 2
        var lo = globalMin; var hi = globalMax
        var iter = 0

        progress("Secure binary search…", 15)
        while (lo < hi) {
            val mid   = lo + (hi - lo) / 2
            val leq   = values.count { it <= mid }.toLong()
            val total = secureLongSum(conn, isHost, leq)
            if (total >= kRank) hi = mid else lo = mid + 1
            val pct = 15 + (iter.coerceAtMost(60) * 80 / 60)
            progress("Binary search step ${++iter}…", pct)
        }

        progress("Median found!", 97)
        return lo.toDouble() to "median = $lo   (n = $totalCount, rank $kRank)"
    }

    // ── Stat 5: Mode (masked frequency histogram) ───────────────────────────

    suspend fun mode(
        conn: MpcConnection, isHost: Boolean, values: LongArray,
        progress: (String, Int) -> Unit
    ): Pair<Double, String> {
        progress("Exchanging value ranges…", 5)

        val localMin = values.min(); val localMax = values.max()
        val (globalMin, globalMax) = if (isHost) {
            conn.writeLong(localMin); conn.writeLong(localMax)
            val pMin = conn.readLong(); val pMax = conn.readLong()
            val gMin = minOf(localMin, pMin); val gMax = maxOf(localMax, pMax)
            conn.writeLong(gMin); conn.writeLong(gMax)
            gMin to gMax
        } else {
            val pMin = conn.readLong(); val pMax = conn.readLong()
            conn.writeLong(localMin); conn.writeLong(localMax)
            conn.readLong() to conn.readLong()
        }

        val range   = (globalMax - globalMin + 1).coerceAtMost(2000).toInt()
        val bucket  = ((globalMax - globalMin + 1).toDouble() / range).toLong().coerceAtLeast(1)

        progress("Building local histogram…", 20)
        val localHist = LongArray(range)
        values.forEach { v ->
            val b = ((v - globalMin) / bucket).toInt().coerceIn(0, range - 1)
            localHist[b]++
        }

        progress("Applying cryptographic masks…", 35)
        val masks      = LongArray(range) { rng.nextLong() }
        val maskedHist = LongArray(range) { i -> localHist[i] + masks[i] }

        progress("Exchanging masked histograms…", 50)
        val peerMasked: LongArray = if (isHost) {
            conn.writeLongArray(maskedHist); conn.readLongArray(range)
        } else {
            val r = conn.readLongArray(range); conn.writeLongArray(maskedHist); r
        }

        progress("Exchanging masks…", 70)
        val combined  = LongArray(range) { i -> maskedHist[i] + peerMasked[i] }
        val peerMasks: LongArray = if (isHost) {
            conn.writeLongArray(masks); conn.readLongArray(range)
        } else {
            val r = conn.readLongArray(range); conn.writeLongArray(masks); r
        }

        progress("Computing mode…", 88)
        val totalHist = LongArray(range) { i -> combined[i] - masks[i] - peerMasks[i] }
        val maxFreq   = totalHist.max()
        val modeBucket = totalHist.indexOfFirst { it == maxFreq }
        val modeVal   = globalMin + modeBucket * bucket + if (bucket > 1) bucket / 2 else 0

        progress("Done!", 100)
        return modeVal.toDouble() to "mode = $modeVal   (frequency ≥ $maxFreq)"
    }
}
