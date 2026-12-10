from decimal import Decimal, InvalidOperation
from config.database import get_connection


def get_user_accounts(id_usuario):
    connection = get_connection()

    if connection is None:
        return None

    cursor = None

    try:
        cursor = connection.cursor(dictionary=True)

        query = """
            SELECT id_cuenta, numero_cuenta, saldo, estado
            FROM cuentas
            WHERE id_usuario = %s
              AND estado = 'ACTIVA'
            ORDER BY id_cuenta
        """

        cursor.execute(query, (id_usuario,))
        return cursor.fetchall()

    except Exception as error:
        print(f"Error al consultar las cuentas: {error}")
        return None

    finally:
        if cursor is not None:
            cursor.close()

        if connection.is_connected():
            connection.close()


def _update_balance(id_usuario, numero_cuenta, monto, operacion):

    try:
        monto = Decimal(str(monto))

        if not monto.is_finite() or monto <= 0:
            return {
                "exito": False,
                "mensaje": "El monto debe ser positivo."
            }

        if monto.as_tuple().exponent < -2:
            return {
                "exito": False,
                "mensaje": "El monto no puede tener más de dos decimales."
            }

    except (InvalidOperation, ValueError):
        return {
            "exito": False,
            "mensaje": "Monto inválido."
        }

    connection = get_connection()

    if connection is None:
        return {
            "exito": False,
            "mensaje": "No hay conexión con la base de datos."
        }

    cursor = None

    try:
        connection.start_transaction()

        cursor = connection.cursor(dictionary=True)

        cursor.execute("""
            SELECT id_cuenta, saldo
            FROM cuentas
            WHERE numero_cuenta = %s
              AND id_usuario = %s
              AND estado = 'ACTIVA'
            FOR UPDATE
        """, (numero_cuenta, id_usuario))

        cuenta = cursor.fetchone()

        if not cuenta:
            connection.rollback()
            return {
                "exito": False,
                "mensaje": "Cuenta no encontrada o no autorizada."
            }

        saldo_actual = cuenta["saldo"]

        if operacion == "RETIRO" and saldo_actual < monto:
            connection.rollback()
            return {
                "exito": False,
                "mensaje": "Saldo insuficiente."
            }

        if operacion == "CONSIGNACION":
            nuevo_saldo = saldo_actual + monto

            cursor.execute("""
                UPDATE cuentas
                SET saldo = saldo + %s
                WHERE id_cuenta = %s
            """, (monto, cuenta["id_cuenta"]))

        else:
            nuevo_saldo = saldo_actual - monto

            cursor.execute("""
                UPDATE cuentas
                SET saldo = saldo - %s
                WHERE id_cuenta = %s
            """, (monto, cuenta["id_cuenta"]))

        connection.commit()

        return {
            "exito": True,
            "mensaje": f"{operacion.capitalize()} realizada correctamente.",
            "numero_cuenta": numero_cuenta,
            "saldo_anterior": saldo_actual,
            "monto": monto,
            "nuevo_saldo": nuevo_saldo
        }

    except Exception as error:
        connection.rollback()
        print(f"Error en la operación bancaria: {error}")

        return {
            "exito": False,
            "mensaje": "No se pudo completar la operación."
        }

    finally:
        if cursor is not None:
            cursor.close()

        if connection.is_connected():
            connection.close()


def deposit(id_usuario, numero_cuenta, monto):
    return _update_balance(
        id_usuario,
        numero_cuenta,
        monto,
        "CONSIGNACION"
    )


def withdraw(id_usuario, numero_cuenta, monto):
    return _update_balance(
        id_usuario,
        numero_cuenta,
        monto,
        "RETIRO"
    )
