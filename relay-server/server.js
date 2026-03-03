/**
 * MPC Relay Server
 *
 * Protocol:
 *  1. Client connects via WebSocket.
 *  2. Client sends a text frame: JSON { "type": "join", "room": "ABCD", "role": "host"|"joiner" }
 *  3. Once both "host" and "joiner" have joined the same room, server sends each:
 *       { "type": "ready" }
 *  4. All subsequent binary frames are forwarded verbatim to the peer.
 *  5. When either client disconnects, the peer receives close and the room is deleted.
 */

'use strict';

const { WebSocketServer } = require('ws');
const http = require('http');

const PORT = process.env.PORT || 3000;

// rooms: Map<roomCode, { host: WebSocket|null, joiner: WebSocket|null }>
const rooms = new Map();

// ── HTTP health-check endpoint (Render.com requires HTTP) ──────────────────
const httpServer = http.createServer((req, res) => {
    res.writeHead(200);
    res.end('MPC Relay OK\n');
});

const wss = new WebSocketServer({ server: httpServer });

wss.on('connection', (ws) => {
    let joinedRoom = null;
    let myRole = null;

    ws.on('message', (data, isBinary) => {
        // ── Handshake (text frame) ──────────────────────────────────────────────
        if (!isBinary) {
            if (joinedRoom) return; // already joined, ignore text

            let msg;
            try { msg = JSON.parse(data.toString()); } catch { ws.close(4000, 'bad json'); return; }

            if (msg.type !== 'join' || !msg.room || !msg.role) {
                ws.close(4001, 'bad join'); return;
            }

            const code = String(msg.room).toUpperCase().slice(0, 8);
            const role = msg.role === 'host' ? 'host' : 'joiner';

            if (!rooms.has(code)) rooms.set(code, { host: null, joiner: null });
            const room = rooms.get(code);

            if (room[role] && room[role].readyState === 1 /* OPEN */) {
                ws.close(4002, 'slot taken'); return;
            }

            room[role] = ws;
            joinedRoom = code;
            myRole = role;

            console.log(`[${code}] ${role} joined`);

            // If both slots filled → notify both parties
            const peer = role === 'host' ? room.joiner : room.host;
            if (peer && peer.readyState === 1) {
                const ready = JSON.stringify({ type: 'ready' });
                ws.send(ready);
                peer.send(ready);
                console.log(`[${code}] READY — relay active`);
            }
            return;
        }

        // ── Data relay (binary frame) ───────────────────────────────────────────
        if (!joinedRoom) { ws.close(4003, 'not joined'); return; }

        const room = rooms.get(joinedRoom);
        if (!room) return;

        const peer = myRole === 'host' ? room.joiner : room.host;
        if (peer && peer.readyState === 1) {
            peer.send(data, { binary: true });
        }
    });

    ws.on('close', () => {
        if (!joinedRoom) return;
        const room = rooms.get(joinedRoom);
        if (!room) return;

        console.log(`[${joinedRoom}] ${myRole} disconnected — closing room`);

        // Close peer if still open
        const peer = myRole === 'host' ? room.joiner : room.host;
        if (peer && peer.readyState === 1) peer.close(1001, 'peer disconnected');

        rooms.delete(joinedRoom);
    });

    ws.on('error', (err) => console.error('ws error:', err.message));

    // Heartbeat — Render.com's free tier idles after 15 min; clients ping every 30 s
    ws.isAlive = true;
    ws.on('pong', () => { ws.isAlive = true; });
});

// Ping all clients every 30 s to detect stale connections
setInterval(() => {
    wss.clients.forEach((ws) => {
        if (!ws.isAlive) { ws.terminate(); return; }
        ws.isAlive = false;
        ws.ping();
    });
}, 30_000);

httpServer.listen(PORT, () => console.log(`MPC Relay listening on port ${PORT}`));
