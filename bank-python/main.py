import json
import socketserver
import threading
from decimal import Decimal

from services.auth_service import authenticate_user
from services.account_service import (
    get_user_accounts,
    deposit,
    withdraw
)

HOST = "0.0.0.0"
PORT = 5002

tcp_server = None


def process_request(data):
    operation = data.get("operation", "").upper()

    try:
        if operation == "AUTH":
            usuario = authenticate_user(
                data.get("username", ""),
                data.get("password", "")
            )

            if not usuario:
                return {
                    "success": False,
                    "message": "Credenciales incorrectas o usuario inactivo."
                }

            return {
                "success": True,
                "message": "Autenticacion exitosa.",
                "user": {
                    "id": usuario["id_usuario"],
                    "username": usuario["nombre_usuario"],
                    "full_name": usuario["nombre_completo"]
                }
            }

        elif operation == "BALANCE":
            user_id = int(data["user_id"])
            account_number = data["account_number"]

            cuentas = get_user_accounts(user_id)

            if cuentas is None:
                return {
                    "success": False,
                    "message": "Error al consultar las cuentas."
                }

            for cuenta in cuentas:
                if cuenta["numero_cuenta"] == account_number:
                    return {
                        "success": True,
                        "message": "Consulta realizada correctamente.",
                        "account_number": account_number,
                        "balance": str(cuenta["saldo"])
                    }

            return {
                "success": False,
                "message": "Cuenta no encontrada o no autorizada."
            }

        elif operation in ("DEPOSIT", "WITHDRAW"):
            user_id = int(data["user_id"])
            account_number = data["account_number"]
            amount = data["amount"]

            if operation == "DEPOSIT":
                result = deposit(user_id, account_number, amount)
            else:
                result = withdraw(user_id, account_number, amount)

            response = {
                key: str(value) if isinstance(value, Decimal) else value
                for key, value in result.items()
            }

            response["success"] = response.pop("exito")
            return response

        elif operation == "STATUS":
            with tcp_server.active_lock:
                active = max(0, tcp_server.active_connections - 1)

            return {
                "success": True,
                "server": "BANK-Python",
                "status": "ONLINE",
                "active_connections": active
            }

        else:
            return {
                "success": False,
                "message": "Operacion no reconocida."
            }

    except (KeyError, TypeError, ValueError):
        return {
            "success": False,
            "message": "Solicitud incompleta o parametros invalidos."
        }

    except Exception as error:
        print(f"Error procesando solicitud: {error}")
        return {
            "success": False,
            "message": "Error interno del servidor."
        }


class BankRequestHandler(socketserver.StreamRequestHandler):

    def handle(self):
        with self.server.active_lock:
            self.server.active_connections += 1

        try:
            request = self.rfile.readline(65536)

            if not request:
                return

            data = json.loads(request.decode("utf-8"))
            response = process_request(data)

            self.wfile.write(
                (json.dumps(response) + "\n").encode("utf-8")
            )
            self.wfile.flush()

        except (json.JSONDecodeError, UnicodeDecodeError):
            response = {
                "success": False,
                "message": "Formato de solicitud invalido."
            }

            self.wfile.write(
                (json.dumps(response) + "\n").encode("utf-8")
            )
            self.wfile.flush()

        except Exception as error:
            print(f"Error de comunicacion: {error}")

        finally:
            with self.server.active_lock:
                self.server.active_connections -= 1


class BankTCPServer(socketserver.ThreadingTCPServer):
    allow_reuse_address = True
    daemon_threads = True


if __name__ == "__main__":

    with BankTCPServer((HOST, PORT), BankRequestHandler) as server:
        tcp_server = server
        server.active_connections = 0
        server.active_lock = threading.Lock()

        print("===================================")
        print(" SERVIDOR BANCARIO BANK-PYTHON")
        print("===================================")
        print("Estado: ONLINE")
        print(f"Direccion: {HOST}")
        print(f"Puerto TCP: {PORT}")
        print("Esperando solicitudes...")
        print("===================================")

        try:
            server.serve_forever()

        except KeyboardInterrupt:
            print("\nDeteniendo servidor BANK-Python...")
