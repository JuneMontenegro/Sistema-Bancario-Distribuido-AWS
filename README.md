# Sistema Bancario Distribuido y Orquestado en AWS

**Universidad Nacional de Colombia**
**Asignatura:** Sistemas Operativos
**Proyecto:** Sistema Bancario Distribuido y Orquestado en AWS
**Autores:** Juan Montenegro y Carlos Giraldo

---

## 1. Introducción

El presente proyecto consiste en el desarrollo de un sistema bancario distribuido que permite realizar operaciones financieras básicas mediante una arquitectura cliente-servidor.

El sistema está compuesto por un cliente desarrollado en Java, un nodo orquestador implementado en Python, dos servidores de aplicación desarrollados en Java y Python, y una base de datos centralizada en MySQL.

La comunicación entre los componentes se realiza mediante sockets TCP y mensajes estructurados en formato JSON. El orquestador recibe las solicitudes del cliente y las distribuye entre los servidores de aplicación mediante un mecanismo de balanceo basado en la cantidad de conexiones activas.

La infraestructura se encuentra desplegada en Amazon Web Services (AWS), utilizando instancias EC2 independientes para los componentes principales.

El propósito del proyecto es aplicar conceptos de sistemas operativos, comunicación entre procesos, concurrencia, distribución de carga, gestión de servicios y consistencia de datos en una arquitectura distribuida.

## 2. Objetivos

### Objetivo general

Desarrollar e implementar un sistema bancario distribuido mediante una arquitectura cliente-servidor, incorporando mecanismos de orquestación, balanceo de carga, concurrencia y control transaccional sobre una base de datos centralizada.

### Objetivos específicos

- Implementar la comunicación entre componentes mediante sockets TCP.
- Desarrollar un cliente bancario en Java que permita realizar operaciones financieras.
- Implementar un orquestador en Python encargado de recibir y distribuir las solicitudes.
- Desarrollar servidores de aplicación independientes en Java y Python.
- Centralizar la información bancaria en una base de datos MySQL.
- Implementar mecanismos de concurrencia y control transaccional para proteger la integridad de los saldos.
- Desplegar los componentes del sistema en instancias EC2 de AWS.
- Verificar el funcionamiento de las operaciones bancarias, el balanceo y la atención de solicitudes simultáneas.

## 3. Arquitectura del sistema

La arquitectura se encuentra distribuida en diferentes nodos que cumplen funciones específicas y se comunican entre sí para procesar las operaciones bancarias.

### Cliente bancario

Desarrollado en Java 21.

Es el componente mediante el cual el usuario interactúa con el sistema. Permite autenticarse, consultar saldos y realizar operaciones bancarias.

El cliente se comunica únicamente con el orquestador, sin conocer directamente las direcciones de los servidores de aplicación ni de la base de datos.

### Orquestador

Desarrollado en Python.

Es el punto de entrada de las solicitudes del cliente. Se encarga de recibir los mensajes, verificar la disponibilidad de los servidores y seleccionar el nodo al que se enviará cada petición.

También transmite las solicitudes y devuelve las respuestas al cliente.

### Servidor bancario Java

Desarrollado en Java 21 y administrado mediante Maven.

Procesa las solicitudes recibidas desde el orquestador y ejecuta las operaciones bancarias mediante sus servicios de autenticación, gestión de cuentas y conexión a la base de datos.

### Servidor bancario Python

Desarrollado en Python.

Es un segundo nodo de procesamiento que permite atender solicitudes bancarias de forma independiente al servidor Java.

Implementa servicios de autenticación y gestión de cuentas, utilizando MySQL como fuente centralizada de información.

### Base de datos

Desarrollada en MySQL 8.

Almacena la información de los usuarios y las cuentas bancarias. Es compartida por los servidores de aplicación, permitiendo que las operaciones se realicen sobre una misma fuente de datos.

### Infraestructura AWS

El sistema utiliza instancias EC2 independientes para alojar el orquestador, los servidores de aplicación y la base de datos.

La comunicación interna se realiza mediante direcciones IP privadas y puertos TCP definidos para cada servicio.

## 4. Diagrama de arquitectura y flujo de comunicación

La arquitectura general del sistema sigue el siguiente flujo:

**Cliente Java → Orquestador Python → Servidor Java o Servidor Python → Base de datos MySQL**

El cliente envía una solicitud al orquestador, quien verifica el estado de los servidores de aplicación y selecciona el nodo encargado de procesarla.

El servidor seleccionado ejecuta la operación y accede a la base de datos cuando es necesario. Posteriormente, devuelve una respuesta al orquestador, quien la transmite al cliente.

Los servidores de aplicación no reciben solicitudes directamente desde el cliente bancario.

## 5. Estructura del repositorio

El código fuente se encuentra organizado en directorios independientes para facilitar el desarrollo y mantenimiento de cada componente.

- **bank-client:** contiene el cliente bancario desarrollado en Java.
- **bank-orquestador:** contiene el nodo encargado de recibir y distribuir las solicitudes.
- **bank-java:** contiene el servidor bancario Java, sus servicios, configuración y archivo Maven.
- **bank-python:** contiene el servidor bancario Python, sus servicios y configuración de acceso a MySQL.
- **database:** contiene el script SQL para crear la estructura de la base de datos.
- **docs:** directorio destinado a documentación complementaria del proyecto.

En el orquestador, los archivos principales son `main.py`, `config/servers.py`, `services/load_balancer.py` y `services/router.py`.

En el servidor Python, los archivos principales son `main.py`, `config/database.py`, `services/account_service.py` y `services/auth_service.py`.

En el servidor Java, la lógica se encuentra distribuida entre los paquetes de configuración, servidor y servicios, mientras que `pom.xml` administra las dependencias y la compilación.

## 6. Tecnologías utilizadas

### Java

Se utiliza Java 21 para el desarrollo del cliente y del servidor bancario Java.

El servidor utiliza Maven para administrar sus dependencias.

Las principales bibliotecas empleadas son:

- MySQL Connector/J para la conexión con MySQL.
- Jackson Databind para el manejo de mensajes JSON.
- BCrypt para la verificación de contraseñas.

### Python

Se utiliza Python para desarrollar el orquestador y uno de los servidores bancarios.

Las dependencias del servidor bancario Python son:

- mysql-connector-python
- python-dotenv
- bcrypt

El orquestador utiliza python-dotenv para la lectura de su configuración de entorno.

### MySQL

Se utiliza MySQL 8 como sistema de gestión de bases de datos relacional.

El motor InnoDB permite trabajar con transacciones, bloqueos y restricciones de integridad.

### AWS EC2

Se utiliza Amazon Web Services para desplegar los componentes en instancias virtuales independientes.

## 7. Diseño de la base de datos

La base de datos del proyecto se denomina `banco_distribuido`.

Su estructura principal está conformada por las tablas `usuarios` y `cuentas`.

### Tabla usuarios

Almacena la información de las personas que pueden acceder al sistema.

Incluye identificador, nombre de usuario, hash de contraseña, nombre completo, estado y fecha de creación.

El nombre de usuario cuenta con una restricción de unicidad.

### Tabla cuentas

Almacena la información financiera de las cuentas bancarias.

Incluye identificador, número de cuenta, saldo, estado, fecha de creación e identificador del usuario propietario.

La relación entre usuarios y cuentas se establece mediante una clave foránea.

### Integridad de los datos

La estructura incorpora:

- Claves primarias.
- Restricciones de unicidad.
- Claves foráneas.
- Restricciones para impedir saldos negativos.
- Estados definidos para usuarios y cuentas.
- Motor InnoDB para el control transaccional.

El script de creación se encuentra en `database/schema.sql`.

Este archivo define la estructura de la base de datos. Para realizar operaciones bancarias también se requiere contar con usuarios y cuentas de prueba válidos.

## 8. Protocolo de comunicación

Los componentes utilizan sockets TCP para establecer conexiones y transmitir solicitudes.

Los mensajes se estructuran en formato JSON y se delimitan mediante un salto de línea, permitiendo que el receptor identifique el final de cada mensaje.

El protocolo contempla operaciones bancarias y mensajes de consulta del estado de los servidores.

Una solicitud de estado puede representarse mediante el siguiente JSON:

`"{\"operation\":\"STATUS\"}"`

Una respuesta exitosa puede tener la siguiente estructura:

`"{\"success\":true,\"status\":\"ONLINE\"}"`

Las respuestas permiten identificar el resultado de una operación y transmitir información adicional cuando es necesario.

El orquestador actúa como intermediario entre el cliente y los servidores de aplicación.

## 9. Balanceo de carga

El orquestador implementa un mecanismo de selección basado en el menor número de conexiones activas, conocido como Least Connections.

El objetivo es distribuir las solicitudes entre los servidores disponibles, teniendo en cuenta la cantidad de conexiones que cada uno reporta al momento de la selección.

El proceso consiste en:

1. Consultar el estado de los servidores de aplicación.
2. Identificar los servidores disponibles.
3. Obtener el número de conexiones activas reportadas.
4. Seleccionar el servidor con menor número de conexiones.
5. Alternar la selección cuando existe un empate.
6. Enviar la solicitud al servidor seleccionado.

La implementación se encuentra en `bank-orquestador/services/load_balancer.py`.

El componente encargado de transmitir las solicitudes se encuentra en `bank-orquestador/services/router.py`.

El mecanismo permite distribuir solicitudes entre los servidores disponibles. La recuperación automática ante fallos de un servidor debe verificarse mediante pruebas específicas de indisponibilidad.

## 10. Concurrencia y consistencia

El sistema contempla la atención de múltiples conexiones y el control de operaciones simultáneas sobre la información bancaria.

Los servidores utilizan mecanismos de atención concurrente para procesar conexiones TCP.

En el servidor Python se implementan transacciones sobre las operaciones de modificación de saldo, junto con bloqueo de registros mediante `SELECT ... FOR UPDATE`.

También se utilizan `COMMIT` para confirmar las operaciones y `ROLLBACK` para revertir cambios cuando ocurre un error.

Estas medidas permiten proteger la integridad de los saldos cuando varias solicitudes intentan modificar una misma cuenta.

La base de datos centralizada constituye el punto común de almacenamiento para ambos servidores de aplicación.

La atención concurrente de conexiones y la consistencia transaccional son aspectos relacionados, pero diferentes. Las pruebas de conexiones simultáneas permiten verificar la concurrencia de los servidores, mientras que las pruebas de operaciones bancarias simultáneas permiten evaluar la integridad de los saldos.

## 11. Operaciones bancarias

El sistema contempla las siguientes operaciones.

### Autenticación

Permite verificar las credenciales del usuario y comprobar su estado antes de autorizar el acceso.

Las contraseñas se verifican mediante BCrypt.

### Consulta de saldo

Permite consultar el saldo disponible de una cuenta bancaria.

### Consignación

Permite incrementar el saldo de una cuenta mediante un monto positivo.

### Retiro

Permite disminuir el saldo de una cuenta mediante un monto válido, verificando que exista disponibilidad suficiente.

Las operaciones de modificación de saldo utilizan mecanismos de validación y control transaccional para proteger la información almacenada.

## 12. Despliegue en AWS

El despliegue utiliza cuatro instancias EC2 independientes.

### BANK-Orquestador

Aloja el orquestador Python.

Puerto TCP: 5000.

### BANK-Java

Aloja el servidor bancario Java.

Puerto TCP: 5001.

### BANK-Python

Aloja el servidor bancario Python.

Puerto TCP: 5002.

### BANK-DB

Aloja MySQL y la base de datos centralizada.

Puerto TCP: 3306.

### Configuración de red

La comunicación entre los servidores se realiza mediante direcciones IP privadas dentro de AWS.

El cliente se conecta al orquestador utilizando su dirección pública o una dirección accesible desde su entorno.

Los grupos de seguridad deben permitir el tráfico requerido para la comunicación entre los componentes, restringiendo el acceso a los servicios según su función.

Las reglas contemplan:

- Acceso administrativo mediante SSH desde los orígenes autorizados.
- Conexiones del cliente hacia el orquestador.
- Comunicación del orquestador hacia los servidores de aplicación.
- Conexiones de los servidores de aplicación hacia MySQL.

El puerto de MySQL debe permanecer restringido a los componentes que requieren acceso a la base de datos.

## 13. Configuración del entorno

### Requisitos previos

Para ejecutar el proyecto se requiere:

- Java JDK 21.
- Apache Maven.
- Python 3.
- MySQL 8.
- Git.

### Preparación de la base de datos

La estructura de la base de datos debe crearse mediante el script `database/schema.sql`.

MySQL debe estar activo y accesible desde los servidores de aplicación antes de iniciar los servicios.

Para las pruebas funcionales se deben preparar usuarios y cuentas válidas en la base de datos.

### Configuración del servidor Python

Dentro de `bank-python`, crear un archivo `.env` tomando como referencia `.env.example`.

Configurar las variables de conexión:

- `"DB_HOST=127.0.0.1"`
- `"DB_PORT=3306"`
- `"DB_NAME=banco_distribuido"`
- `"DB_USER=bank_app"`
- `"DB_PASSWORD=TU_CONTRASENA"`

Desde la carpeta `bank-python`, crear el entorno virtual mediante `"python -m venv venv"`.

En Windows, activarlo mediante `".\venv\Scripts\Activate.ps1"`.

Instalar las dependencias mediante `"python -m pip install -r requirements.txt"`.

### Configuración del servidor Java

Dentro de `bank-java`, crear un archivo `.env` tomando como referencia `.env.example`.

Configurar las variables de conexión a MySQL con los valores correspondientes al entorno de ejecución.

Desde la carpeta `bank-java`, compilar el proyecto mediante `"mvn clean package"`.

### Configuración del orquestador

Dentro de `bank-orquestador`, crear un archivo `.env` tomando como referencia `.env.example`.

Configurar las direcciones IP privadas y los puertos de los servidores de aplicación.

Los valores de referencia son:

- `"BANK_JAVA_HOST=172.31.87.228"`
- `"BANK_JAVA_PORT=5001"`
- `"BANK_PYTHON_HOST=172.31.92.228"`
- `"BANK_PYTHON_PORT=5002"`
- `"ORCHESTRATOR_HOST=0.0.0.0"`
- `"ORCHESTRATOR_PORT=5000"`

Desde la carpeta `bank-orquestador`, crear el entorno virtual mediante `"python -m venv venv"`.

En Windows, activarlo mediante `".\venv\Scripts\Activate.ps1"`.

Instalar las dependencias mediante `"python -m pip install -r requirements.txt"`.

Las direcciones IP deben corresponder a las instancias desplegadas en AWS.

## 14. Ejecución del sistema

El sistema debe iniciarse en el siguiente orden para garantizar que los componentes necesarios estén disponibles.

### Base de datos

Verificar que MySQL se encuentre activo y que la base de datos `banco_distribuido` esté creada y tenga registros de prueba válidos.

### Servidor Java

Desde la carpeta `bank-java`, ejecutar `"mvn exec:java"`.

El servidor debe quedar escuchando en el puerto 5001.

### Servidor Python

Desde la carpeta `bank-python`, activar el entorno virtual y ejecutar `"python main.py"`.

El servidor debe quedar escuchando en el puerto 5002.

### Orquestador

Desde la carpeta `bank-orquestador`, activar el entorno virtual y ejecutar `"python main.py"`.

El orquestador debe quedar escuchando en el puerto 5000.

### Cliente bancario

Desde la raíz del repositorio, compilar el cliente mediante:

`"javac -d .\bank-client\out .\bank-client\src\bank\client\BankClient.java"`

Ejecutarlo mediante:

`"java -cp .\bank-client\out bank.client.BankClient"`

El cliente debe estar configurado para conectarse a la dirección pública o accesible del orquestador y al puerto 5000.

## 15. Pruebas y validación

La validación del sistema contempla diferentes escenarios.

### Pruebas funcionales

- Autenticación de usuarios.
- Consulta de saldo.
- Consignaciones.
- Retiros.
- Validación de montos.
- Rechazo de retiros con saldo insuficiente.
- Persistencia de cambios en MySQL.

### Pruebas de comunicación

- Conexión TCP entre cliente y orquestador.
- Comunicación entre orquestador y servidores.
- Conexión de los servidores con MySQL.
- Intercambio de solicitudes y respuestas JSON.

### Pruebas de balanceo

- Verificación del estado de los servidores.
- Comparación de conexiones activas reportadas.
- Selección del servidor con menor carga.
- Distribución de solicitudes entre Java y Python.

### Pruebas de concurrencia

- Atención de conexiones simultáneas.
- Procesamiento concurrente de solicitudes.
- Control transaccional sobre cuentas compartidas.
- Verificación de consistencia ante modificaciones simultáneas.

### Pruebas de disponibilidad

Se debe verificar el comportamiento del sistema ante la indisponibilidad de uno de los servidores de aplicación.

Estas pruebas permiten determinar si el orquestador continúa atendiendo solicitudes con el servidor disponible o si devuelve errores ante la pérdida de comunicación.

### Demostración

La demostración del proyecto contempla:

- Funcionamiento del cliente bancario.
- Autenticación y operaciones bancarias.
- Distribución de solicitudes entre servidores.
- Atención de conexiones concurrentes.
- Comportamiento ante la indisponibilidad de un nodo.

Los resultados de las pruebas deben documentarse con evidencias que permitan comprobar el funcionamiento de los mecanismos implementados.

## 16. Seguridad

Las credenciales de conexión a MySQL se almacenan en archivos `.env` locales.

Estos archivos no deben publicarse en el repositorio.

Los archivos `.env.example` contienen las variables necesarias para configurar los componentes sin exponer contraseñas reales.

El archivo `.gitignore` excluye archivos de entorno, claves privadas, entornos virtuales y archivos generados durante la compilación.

Las contraseñas de los usuarios bancarios se verifican mediante BCrypt.

Las reglas de acceso de AWS deben limitar las conexiones a los servicios según la función de cada componente.

## 17. Autores

**Juan Montenegro**
**Carlos Giraldo**

Proyecto académico desarrollado para la asignatura Sistemas Operativos de la Universidad Nacional de Colombia.

## 18. Estado del proyecto

El sistema integra un cliente Java, un orquestador Python, dos servidores bancarios independientes y una base de datos MySQL centralizada.

La arquitectura utiliza comunicación TCP, mensajes JSON, balanceo basado en conexiones activas y mecanismos transaccionales para proteger la consistencia de la información bancaria.

El despliegue se realiza en infraestructura AWS EC2, permitiendo evaluar el comportamiento de un sistema distribuido en un entorno real.
