# Sistema Bancario Distribuido y Orquestado en AWS

**Universidad Nacional de Colombia**  
**Asignatura:** Sistemas Operativos  
**Proyecto:** Sistema Bancario Distribuido y Orquestado en AWS  
**Autores:** Juan Montenegro y Carlos Giraldo

---

## 1. Introducción

El proyecto consiste en el desarrollo de un sistema bancario distribuido que permite realizar operaciones financieras básicas mediante una arquitectura cliente-servidor, incorporando mecanismos de orquestación, balanceo de carga, concurrencia y persistencia de datos.

El sistema está compuesto por un cliente desarrollado en Java, un orquestador implementado en Python, dos servidores de aplicación independientes —uno desarrollado en Java y otro en Python— y una base de datos centralizada en MySQL.

La comunicación entre los componentes se realiza mediante sockets TCP y mensajes estructurados en formato JSON. El orquestador recibe las solicitudes del cliente, verifica la disponibilidad de los servidores y selecciona el nodo encargado de procesar cada petición.

La infraestructura se despliega en Amazon Web Services (AWS), utilizando instancias EC2 independientes para alojar los componentes principales.

El proyecto permite aplicar conceptos de sistemas operativos, comunicación entre procesos, concurrencia, distribución de carga, gestión de servicios y consistencia de datos en un entorno distribuido.

---

## 2. Objetivos

### Objetivo general

Desarrollar e implementar un sistema bancario distribuido mediante una arquitectura cliente-servidor, incorporando mecanismos de orquestación, balanceo de carga, concurrencia y control transaccional sobre una base de datos centralizada.

### Objetivos específicos

- Implementar comunicación entre componentes mediante sockets TCP.
- Desarrollar un cliente bancario en Java para realizar operaciones financieras.
- Implementar un orquestador en Python que reciba y distribuya solicitudes.
- Desarrollar servidores de aplicación independientes en Java y Python.
- Centralizar la información bancaria en MySQL.
- Incorporar mecanismos de concurrencia y control transaccional para proteger la integridad de los saldos.
- Desplegar los componentes del sistema en instancias EC2 de AWS.
- Permitir el envío manual de mensajes JSON para realizar pruebas directas del protocolo.
- Verificar el funcionamiento de las operaciones bancarias, la comunicación TCP y el balanceo entre servidores.

---

## 3. Arquitectura del sistema

La arquitectura se compone de cinco elementos principales.

### Cliente bancario

Desarrollado en Java 21.

Es el componente de interacción con el usuario. Permite iniciar sesión, consultar saldos, realizar consignaciones y retiros, y cerrar sesión.

También incluye una consola manual de protocolo TCP/JSON que permite enviar solicitudes directamente al orquestador sin utilizar las opciones del menú bancario.

El cliente se comunica únicamente con el orquestador.

### Orquestador

Desarrollado en Python.

Es el punto de entrada de las solicitudes del cliente. Se encarga de:

- Recibir solicitudes TCP.
- Interpretar mensajes JSON.
- Consultar el estado de los servidores de aplicación.
- Seleccionar un servidor disponible.
- Distribuir las solicitudes.
- Recibir la respuesta del servidor seleccionado.
- Devolver la respuesta al cliente.

### Servidor bancario Java

Desarrollado en Java 21 y administrado mediante Maven.

Procesa solicitudes bancarias recibidas desde el orquestador. Implementa operaciones de autenticación, consulta de saldo, consignación, retiro y consulta de estado.

Utiliza MySQL como fuente centralizada de información bancaria.

### Servidor bancario Python

Desarrollado en Python.

Es un segundo nodo de procesamiento que permite atender solicitudes bancarias de forma independiente al servidor Java.

Implementa servicios de autenticación y gestión de cuentas, utilizando MySQL como fuente centralizada de información.

### Base de datos

Desarrollada en MySQL 8.

Almacena usuarios y cuentas bancarias. Es compartida por los servidores de aplicación, permitiendo que ambos trabajen sobre la misma fuente de datos.

### Infraestructura AWS

El despliegue utiliza instancias EC2 independientes para el orquestador, los servidores de aplicación y la base de datos.

La comunicación interna se realiza mediante direcciones IP privadas y puertos TCP definidos para cada componente.

---

## 4. Flujo de comunicación

El flujo general de una operación bancaria es:

**Cliente Java → BANK-Orquestador → BANK-Java o BANK-Python → MySQL**

El cliente envía una solicitud al orquestador mediante TCP.

El orquestador consulta el estado de los servidores de aplicación y selecciona un nodo disponible según el mecanismo de balanceo implementado.

El servidor seleccionado procesa la solicitud y accede a MySQL cuando la operación lo requiere.

La respuesta retorna al orquestador, que finalmente la transmite al cliente.

Los servidores de aplicación no reciben solicitudes directamente desde el cliente bancario.

---

## 5. Estructura del repositorio

```text
Sistema-Bancario-Distribuido-AWS/
│
├── bank-client/
│   ├── src/bank/client/
│   │   └── BankClient.java
│   └── pom.xml
│
├── bank-java/
│   ├── src/main/java/com/banco/
│   │   ├── config/
│   │   ├── model/
│   │   ├── server/
│   │   └── service/
│   └── pom.xml
│
├── bank-orquestador/
│   ├── config/
│   │   └── servers.py
│   ├── services/
│   │   ├── load_balancer.py
│   │   └── router.py
│   ├── main.py
│   └── requirements.txt
│
├── bank-python/
│   ├── config/
│   │   └── database.py
│   ├── services/
│   │   ├── account_service.py
│   │   └── auth_service.py
│   ├── main.py
│   └── requirements.txt
│
├── database/
│   └── schema.sql
│
├── docs/
│
├── .gitignore
└── README.md
```

---

## 6. Tecnologías utilizadas

| Tecnología | Uso |
|---|---|
| Java 21 | Cliente y servidor bancario Java |
| Apache Maven | Compilación y administración de dependencias Java |
| Python 3 | Orquestador y servidor bancario Python |
| MySQL 8 | Base de datos centralizada |
| TCP Sockets | Comunicación entre componentes |
| JSON | Formato de mensajes del protocolo |
| AWS EC2 | Infraestructura de despliegue |
| InnoDB | Transacciones y control de integridad en MySQL |

### Dependencias Java

El servidor Java utiliza:

- MySQL Connector/J para conexión con MySQL.
- Jackson Databind para manejo de JSON.
- BCrypt para verificación de contraseñas.

El cliente Java utiliza las bibliotecas estándar de Java para comunicación TCP y manejo de JSON mediante las funciones implementadas.

### Dependencias Python

El servidor Python utiliza:

- `mysql-connector-python`
- `python-dotenv`
- `bcrypt`

El orquestador utiliza `python-dotenv` para la lectura de configuración.

---

## 7. Base de datos

La base de datos se denomina:

`banco_distribuido`

Su estructura principal contiene las tablas `usuarios` y `cuentas`.

### Tabla usuarios

Almacena información de los usuarios que pueden acceder al sistema.

Incluye:

- Identificador.
- Nombre de usuario.
- Hash de contraseña.
- Nombre completo.
- Estado.
- Fecha de creación.

El nombre de usuario cuenta con una restricción de unicidad.

### Tabla cuentas

Almacena información financiera de las cuentas bancarias.

Incluye:

- Identificador de cuenta.
- Número de cuenta.
- Identificador del usuario propietario.
- Saldo.
- Estado.
- Fecha de creación.

La relación entre usuarios y cuentas se establece mediante una clave foránea.

### Integridad de los datos

La estructura incorpora:

- Claves primarias.
- Restricciones de unicidad.
- Claves foráneas.
- Restricción para impedir saldos negativos.
- Estados definidos para usuarios y cuentas.
- Motor InnoDB para el control transaccional.

El script de creación se encuentra en:

`database/schema.sql`

**Advertencia:** el script contiene instrucciones `DROP TABLE`. Ejecutarlo sobre una base de datos existente puede eliminar las tablas y los datos almacenados. Antes de utilizarlo en un entorno con información, realizar un respaldo y verificar el contenido del script.

Para ejecutar operaciones bancarias se requiere disponer de usuarios y cuentas de prueba válidos.

---

## 8. Protocolo TCP/JSON

Los componentes utilizan sockets TCP para transmitir solicitudes y respuestas.

Los mensajes se estructuran en formato JSON y se delimitan mediante un salto de línea (`\n`). Cada conexión procesa una solicitud y recibe una respuesta JSON delimitada de la misma manera.

### Operaciones soportadas

| Operación | Descripción |
|---|---|
| `AUTH` | Autenticación de usuario |
| `BALANCE` | Consulta de saldo |
| `DEPOSIT` | Consignación |
| `WITHDRAW` | Retiro |
| `STATUS` | Consulta del estado del servidor |

### Solicitud de estado

```json
{"operation":"STATUS"}
```

### Ejemplo de respuesta de estado

```json
{
  "success": true,
  "server": "BANK-Java",
  "status": "ONLINE",
  "active_connections": 0
}
```

El nombre del servidor y el número de conexiones activas dependen del nodo que responda.

### Solicitud de autenticación

```json
{
  "operation": "AUTH",
  "username": "usuario_prueba",
  "password": "contrasena_prueba"
}
```

### Solicitud de consulta de saldo

```json
{
  "operation": "BALANCE",
  "user_id": 1,
  "account_number": "1000000001"
}
```

### Solicitud de consignación

```json
{
  "operation": "DEPOSIT",
  "user_id": 1,
  "account_number": "1000000001",
  "amount": "50000.00"
}
```

### Solicitud de retiro

```json
{
  "operation": "WITHDRAW",
  "user_id": 1,
  "account_number": "1000000001",
  "amount": "10000.00"
}
```

Los identificadores, usuarios, cuentas y montos de los ejemplos deben corresponder a registros válidos de la base de datos.

---

## 9. Consola manual de protocolo

El cliente bancario incluye una opción adicional para realizar pruebas directas del protocolo.

Al ejecutar el cliente, se presenta el menú principal:

```text
1. Iniciar sesion
2. Salir
3. Consola de protocolo TCP/JSON
```

La opción 3 permite escribir una solicitud JSON manualmente y enviarla al orquestador.

Ejemplo:

```text
JSON > {"operation":"STATUS"}
```

La consola muestra:

- Destino de la conexión.
- IP y puerto del orquestador.
- Mensaje JSON enviado.
- Respuesta recibida.
- Errores de comunicación, si se presentan.

La consola permite probar solicitudes sin utilizar los botones o las opciones del menú bancario.

Las solicitudes de autenticación ocultan el valor de la contraseña en los registros del cliente.

---

## 10. Balanceo de carga

El orquestador implementa un mecanismo de selección basado en el menor número de conexiones activas, conocido como **Least Connections**.

El proceso consiste en:

1. Consultar el estado de los servidores de aplicación.
2. Identificar los servidores disponibles.
3. Obtener las conexiones activas reportadas por cada servidor.
4. Seleccionar el servidor con menor cantidad de conexiones activas.
5. Alternar la selección cuando existe un empate.
6. Enviar la solicitud al servidor seleccionado.
7. Recibir y devolver la respuesta al cliente.

La implementación se encuentra en:

- `bank-orquestador/services/load_balancer.py`
- `bank-orquestador/services/router.py`

El mecanismo permite distribuir solicitudes entre los servidores disponibles.

El comportamiento ante fallos o pérdida de comunicación debe verificarse mediante pruebas específicas de indisponibilidad.

---

## 11. Concurrencia y consistencia

Los servidores utilizan mecanismos de atención concurrente para procesar múltiples conexiones TCP.

El servidor Java utiliza un `ExecutorService` para atender conexiones mediante tareas concurrentes.

El servidor Python utiliza `ThreadingTCPServer` y un bloqueo para proteger el contador de conexiones activas.

Las operaciones bancarias se procesan sobre una base de datos centralizada.

En el servidor Python se implementan transacciones y bloqueo de registros mediante `SELECT ... FOR UPDATE`.

Las operaciones utilizan `COMMIT` para confirmar los cambios y `ROLLBACK` para revertirlos cuando ocurre un error.

Estas medidas buscan proteger la integridad de los saldos ante solicitudes simultáneas.

La concurrencia de conexiones y la consistencia transaccional son aspectos diferentes y deben evaluarse mediante pruebas independientes.

---

## 12. Operaciones bancarias

### Autenticación

Permite verificar las credenciales del usuario y comprobar su estado antes de autorizar el acceso.

Las contraseñas se verifican mediante BCrypt.

### Consulta de saldo

Permite consultar el saldo de una cuenta bancaria asociada al usuario.

### Consignación

Permite incrementar el saldo de una cuenta mediante un monto válido.

### Retiro

Permite disminuir el saldo de una cuenta, verificando que exista disponibilidad suficiente.

Las operaciones de modificación de saldo utilizan validaciones y mecanismos transaccionales para proteger la información almacenada.

---

## 13. Despliegue en AWS

El sistema utiliza cuatro instancias EC2 independientes.

| Instancia | Componente | Puerto |
|---|---|---|
| BANK-Orquestador | Orquestador Python | TCP 5000 |
| BANK-Java | Servidor bancario Java | TCP 5001 |
| BANK-Python | Servidor bancario Python | TCP 5002 |
| BANK-DB | MySQL | TCP 3306 |

### Configuración de red

La comunicación interna se realiza mediante las direcciones IP privadas de las instancias.

El cliente se conecta al orquestador mediante su IP pública o una dirección accesible desde el entorno de ejecución.

Los Security Groups deben permitir:

- SSH desde orígenes autorizados.
- Cliente hacia orquestador por TCP 5000.
- Orquestador hacia BANK-Java por TCP 5001.
- Orquestador hacia BANK-Python por TCP 5002.
- Servidores de aplicación hacia MySQL por TCP 3306.

El puerto de MySQL debe permanecer restringido a los componentes que requieren acceso a la base de datos.

**Importante:** la IP pública de una instancia EC2 puede cambiar al detenerla e iniciarla nuevamente si no se utiliza una Elastic IP. Antes de ejecutar el cliente, comprobar la IP pública actual de BANK-Orquestador y actualizar la configuración del cliente si es necesario.

No publicar contraseñas, claves privadas ni archivos `.env` con credenciales reales.

---

## 14. Configuración del entorno

### Requisitos previos

Para ejecutar el proyecto se requiere:

- Java JDK 21.
- Apache Maven.
- Python 3.
- MySQL 8.
- Git.

### Configuración del orquestador

Desde la carpeta `bank-orquestador`, crear un archivo `.env` a partir de `.env.example`.

Configurar las direcciones privadas y los puertos de los servidores de aplicación.

Ejemplo:

```env
BANK_JAVA_HOST=172.31.87.228
BANK_JAVA_PORT=5001

BANK_PYTHON_HOST=172.31.92.228
BANK_PYTHON_PORT=5002

ORCHESTRATOR_HOST=0.0.0.0
ORCHESTRATOR_PORT=5000
```

Las IP deben corresponder a las instancias desplegadas actualmente.

Crear el entorno virtual:

```bash
python3 -m venv venv
```

Activarlo en Linux:

```bash
source venv/bin/activate
```

En Windows PowerShell:

```powershell
.\venv\Scripts\Activate.ps1
```

Instalar las dependencias:

```bash
python -m pip install -r requirements.txt
```

### Configuración del servidor Python

Desde la carpeta `bank-python`, crear un archivo `.env` tomando como referencia `.env.example`.

Configurar la conexión a MySQL:

```env
DB_HOST=172.31.91.174
DB_PORT=3306
DB_NAME=banco_distribuido
DB_USER=bank_app
DB_PASSWORD=CAMBIAR_POR_TU_CONTRASENA
```

El host debe ser la IP privada de BANK-DB cuando el servidor Python se encuentre desplegado en AWS.

Crear el entorno virtual:

```bash
python3 -m venv venv
```

Activarlo en Linux:

```bash
source venv/bin/activate
```

Instalar las dependencias:

```bash
python -m pip install -r requirements.txt
```

### Configuración del servidor Java

Configurar las variables de conexión a MySQL según el entorno de ejecución.

Utilizar las variables de `.env.example` como referencia y establecer los valores de conexión requeridos por la configuración del servidor.

Desde la carpeta `bank-java`, compilar el proyecto:

```bash
mvn clean package
```

---

## 15. Ejecución del sistema

Los componentes deben iniciarse en el siguiente orden.

### 1. Base de datos

Verificar que MySQL esté activo y que la base de datos `banco_distribuido` tenga las tablas y registros de prueba requeridos.

### 2. Servidor Java

Desde la carpeta `bank-java`:

```bash
mvn exec:java
```

El servidor debe quedar escuchando en el puerto 5001.

### 3. Servidor Python

Desde la carpeta `bank-python`, activar el entorno virtual y ejecutar:

```bash
python main.py
```

El servidor debe quedar escuchando en el puerto 5002.

### 4. Orquestador

Desde la carpeta `bank-orquestador`, activar el entorno virtual y ejecutar:

```bash
python main.py
```

El orquestador debe quedar escuchando en el puerto 5000.

### 5. Cliente bancario

Desde la raíz del repositorio, compilar el cliente con Maven:

```bash
mvn -f bank-client/pom.xml clean compile
```

Ejecutarlo:

```bash
java -cp bank-client/target/classes bank.client.BankClient
```

El cliente debe estar configurado para conectarse a la IP pública o accesible del orquestador y al puerto TCP 5000.

---

## 16. Pruebas y validación

### Pruebas funcionales

- Autenticación de usuarios.
- Consulta de saldo.
- Consignaciones.
- Retiros.
- Validación de montos.
- Rechazo de retiros con saldo insuficiente.
- Persistencia de cambios en MySQL.

### Pruebas de comunicación TCP

- Conexión del cliente al orquestador por TCP 5000.
- Comunicación del orquestador con BANK-Java por TCP 5001.
- Comunicación del orquestador con BANK-Python por TCP 5002.
- Conexión de los servidores con MySQL por TCP 3306.
- Intercambio de solicitudes y respuestas JSON.
- Verificación de delimitación de mensajes mediante salto de línea.

### Pruebas de protocolo manual

Desde la opción 3 del cliente:

```json
{"operation":"STATUS"}
```

Verificar que el cliente envíe el mensaje al orquestador y reciba una respuesta JSON.

### Pruebas de balanceo

- Verificar el estado de los servidores.
- Comparar las conexiones activas reportadas.
- Comprobar la selección del servidor con menor carga.
- Verificar la distribución de solicitudes entre Java y Python.

### Pruebas de concurrencia

- Atención de conexiones simultáneas.
- Procesamiento concurrente de solicitudes.
- Control transaccional sobre cuentas compartidas.
- Verificación de consistencia ante modificaciones simultáneas.

### Pruebas de disponibilidad

Verificar el comportamiento del sistema ante la indisponibilidad de uno de los servidores de aplicación.

Comprobar si el orquestador continúa atendiendo solicitudes con el nodo disponible o devuelve un mensaje de error.

Los resultados de las pruebas deben documentarse mediante evidencias que permitan comprobar el funcionamiento de los mecanismos implementados.

---

## 17. Seguridad

- Las credenciales de conexión a MySQL deben almacenarse en archivos `.env` locales.
- Los archivos `.env` reales no deben publicarse en GitHub.
- Los archivos `.env.example` deben contener valores de referencia, sin contraseñas reales.
- Las contraseñas de los usuarios bancarios se verifican mediante BCrypt.
- Los grupos de seguridad de AWS deben limitar el acceso a los servicios según la función de cada componente.
- Las solicitudes de autenticación deben ocultar las contraseñas en los registros de protocolo.
- Las claves privadas, credenciales y archivos de configuración sensibles no deben incluirse en capturas ni documentación pública.

---

## 18. Autores

**Juan Montenegro**  
**Carlos Giraldo**

Proyecto académico desarrollado para la asignatura Sistemas Operativos de la Universidad Nacional de Colombia.

---

## 19. Estado del proyecto

El sistema integra un cliente Java, un orquestador Python, dos servidores bancarios independientes y una base de datos MySQL centralizada.

La arquitectura incorpora comunicación TCP, mensajes JSON, balanceo basado en conexiones activas, atención concurrente y mecanismos transaccionales para proteger la consistencia de la información bancaria.

El despliegue se realiza sobre infraestructura AWS EC2, permitiendo evaluar el comportamiento de un sistema distribuido en un entorno real.

La validación de las funcionalidades y los mecanismos de distribución debe respaldarse mediante las pruebas ejecutadas y sus respectivas evidencias.
