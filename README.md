# GimZeus

Aplicación de escritorio para administrar clientes y membresías de un gimnasio.

## Integrantes
- Joaquín Oyarzún.
- Gabriel Alexander Vargas Morales.

## Antes de ejecutar
- JDK 21.
- IntelliJ IDEA con Maven (o Maven instalado en la terminal).
- MySQL Server 8.0.16 o posterior, iniciado. MySQL Workbench es opcional.
- Acceso a Maven Central la primera vez para descargar JavaFX y Connector/J.

## 1. Crear la base de datos

Abre MySQL Workbench, conéctate a tu servidor local y abre `sql/gimzeus.sql` desde File > Open SQL Script. Ejecuta el script completo con el botón del rayo. Se crea la base `gimzeus` y sus tablas. El script no borra datos existentes. Si ya tienes una base con otra estructura, utiliza una base de prueba nueva o respáldala antes de modificarla.

Opcional: ejecuta `sql/datos_demo.sql` **solo en una base vacía**, para tener dos clientes ficticios y dos membresías de ejemplo. Si no lo ejecutas, registra un cliente antes de crear la primera membresía.

## 2. Abrir el proyecto

1. Descomprime el ZIP. En IntelliJ, File > Open, selecciona la carpeta `GimZeus` que contiene `pom.xml`.
2. Selecciona JDK 21 en Project Structure > Project SDK. Importa el proyecto Maven y recarga sus dependencias.
3. La conexión está en `src/main/java/cl/gimnasio/database/DatabaseConnection.java`.

Configuración predeterminada:
- URL: `jdbc:mysql://localhost:3306/gimzeus`
- Usuario: `root`
- Contraseña: vacía (debes configurar la contraseña real si tu MySQL la requiere).

En IntelliJ: Run > Edit Configurations > + > Maven. Selecciona la carpeta del proyecto como directorio de trabajo, escribe `clean javafx:run` en Run/Command line y agrega las variables de entorno `GIMZEUS_DB_USER` y `GIMZEUS_DB_PASSWORD`. Si tu servidor tiene otro puerto o nombre de base, agrega `GIMZEUS_DB_URL`. No publiques credenciales ni compartas esa configuración con claves.

## 3. Ejecutar

Pulsa Run en la configuración Maven. También puedes ejecutar desde PowerShell, en la carpeta del proyecto:

```powershell
$env:GIMZEUS_DB_USER = 'root'
$env:GIMZEUS_DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Clave de MySQL' -AsSecureString)).Password
mvn clean javafx:run
Remove-Item Env:GIMZEUS_DB_PASSWORD
```

Si la contraseña es vacía, pulsa Enter cuando se solicite. Para cambiar servidor/puerto puedes configurar `GIMZEUS_DB_URL` antes de ejecutar. Si no tienes `mvn` en PATH, usa la configuración Maven de IntelliJ.

Para comprobar solo MySQL, abre `PruebaConexion.java` y ejecútala desde IntelliJ con las mismas variables de entorno en su configuración Run. Imprime el número de clientes, membresías y último código; si falta alguna tabla o el servidor no responde, muestra el error.

## 4. Usar la aplicación

- Registrar cliente: RUT válido, nombre, correo y teléfono de 9 dígitos.
- Nueva membresía: seleccionar cliente, tipo, fechas y precio base. Completar los datos propios de cada tipo. Se calcula el precio final y el código se genera al guardar.
- Buscar: escribir nombre, código o RUT y combinar con el selector Mensual/Anual (I3).
- Editar, eliminar o avanzar estado: seleccionar una fila y pulsar el botón. El estado sigue ACTIVA > SUSPENDIDA > VENCIDA (R1). Una membresía vencida no se puede editar ni eliminar.
- Si aparece un error de MySQL, revisa servidor, credenciales y script de creación; luego pulsa Actualizar.

