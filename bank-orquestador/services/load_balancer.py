import socket
import json
from config.servers import SERVERS

_last_selected = None


def get_server_status(server):
    try:
        with socket.create_connection(
            (server["host"], server["port"]), timeout=2
        ) as sock:
            sock.sendall(b'{"operation":"STATUS"}\n')
            response = sock.makefile("r").readline()
            return json.loads(response)
    except Exception:
        return None


def select_server():
    global _last_selected

    available = []

    for name, server in SERVERS.items():
        status = get_server_status(server)

        if (
            status
            and status.get("success") is True
            and status.get("status") == "ONLINE"
        ):
            connections = status.get("active_connections", 0)
            available.append((name, server, connections))

    if not available:
        return None

    min_connections = min(item[2] for item in available)

    least_loaded = [
        item for item in available
        if item[2] == min_connections
    ]

    if len(least_loaded) == 1:
        selected = least_loaded[0]
    else:
        candidates = [
            item for item in least_loaded
            if item[0] != _last_selected
        ]
        selected = candidates[0] if candidates else least_loaded[0]

    _last_selected = selected[0]

    return selected[1]
