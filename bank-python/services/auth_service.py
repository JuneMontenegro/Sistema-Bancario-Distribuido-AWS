import bcrypt
from config.database import get_connection


def authenticate_user(nombre_usuario, contrasena):
    connection = get_connection()

    if connection is None:
        return None

    cursor = None

    try:
        cursor = connection.cursor(dictionary=True)

        query = """
            SELECT id_usuario, nombre_usuario, nombre_completo,
                   contrasena_hash, estado
            FROM usuarios
            WHERE nombre_usuario = %s
        """

        cursor.execute(query, (nombre_usuario,))
        usuario = cursor.fetchone()

        if not usuario:
            return None

        if usuario["estado"] != "ACTIVO":
            return None

        hash_guardado = usuario["contrasena_hash"].encode("utf-8")

        if bcrypt.checkpw(contrasena.encode("utf-8"), hash_guardado):
            usuario.pop("contrasena_hash")
            return usuario

        return None

    except Exception as error:
        print(f"Error durante la autenticación: {error}")
        return None

    finally:
        if cursor is not None:
            cursor.close()

        if connection.is_connected():
            connection.close()
