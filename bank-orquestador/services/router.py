import socket
import json
from services.load_balancer import select_server
from config.servers import SERVERS


def route_request(request):
    server = select_server()

    if server is None:
        return {
            "success": False,
            "error": "No hay servidores bancarios disponibles."
        }

    server_name = next(
        name for name, config in SERVERS.items()
        if config == server
    )

    try:
        with socket.create_connection(
            (server["host"], server["port"]), timeout=5
        ) as sock:
            sock.sendall(
                (json.dumps(request) + "\n").encode("utf-8")
            )

            response = sock.makefile("r").readline()

            if not response:
                raise ConnectionError("El servidor no respondió.")

            result = json.loads(response)
            result["server"] = server_name
            return result

    except Exception as error:
        return {
            "success": False,
            "server": server_name,
            "error": str(error)
        }
