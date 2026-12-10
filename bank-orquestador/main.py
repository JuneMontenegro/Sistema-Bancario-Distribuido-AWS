import socketserver
import json
from services.router import route_request
from config.servers import ORCHESTRATOR_HOST, ORCHESTRATOR_PORT


class BankOrchestratorHandler(socketserver.StreamRequestHandler):

    def handle(self):
        try:
            raw_request = self.rfile.readline(65536)

            if not raw_request:
                return

            request = json.loads(raw_request.decode("utf-8"))
            response = route_request(request)

            self.wfile.write(
                (json.dumps(response) + "\n").encode("utf-8")
            )

            print(
                f"Solicitud {request.get('operation')} "
                f"atendida por {response.get('server', 'ninguno')}"
            )

        except Exception as error:
            response = {
                "success": False,
                "error": str(error)
            }

            self.wfile.write(
                (json.dumps(response) + "\n").encode("utf-8")
            )


class BankOrchestratorServer(socketserver.ThreadingTCPServer):
    allow_reuse_address = True
    daemon_threads = True


if __name__ == "__main__":
    HOST = ORCHESTRATOR_HOST
    PORT = ORCHESTRATOR_PORT

    server = BankOrchestratorServer(
        (HOST, PORT),
        BankOrchestratorHandler
    )

    print(f"BANK-Orquestador ONLINE en {HOST}:{PORT}")

    try:
        server.serve_forever()
    except KeyboardInterrupt:
        print("\nOrquestador detenido.")
        server.shutdown()
        server.server_close()