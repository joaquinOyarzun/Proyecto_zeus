# Ficha de propuesta — gymZeus

Documento de referencia para revisar los ajustes. No sustituye la redacción propia ni la autorización docente.

**Integrantes:** Joaquín Oyarzún y Gabriel Alexander Vargas Morales. Trabajo en pareja.

## C1. Negocio, elemento principal y tipos
Aplicación de escritorio JavaFX para un gimnasio, que permite registrar, listar, buscar, editar y eliminar membresías. `Membresia` es una clase abstracta con código, cliente, fecha de inicio, fecha de término, estado y precio base. `MembresiaMensual` agrega meses contratados (entero positivo), clases incluidas y días de congelación permitidos. `MembresiaAnual` agrega descuento de renovación (%) y sesiones con entrenador incluidas.

## C2. Precio calculado
- Mensual: precio base mensual × cantidad de meses contratados. Los meses se ingresan explícitamente y se sugiere una fecha de término en función de ese dato. La fecha de término puede ajustarse, sin modificar automáticamente el número de meses facturados.
- Anual: precio base anual × (1 − descuento de renovación / 100). El descuento se ingresa como entero de 1 a 99; 10 % es un valor sugerido, no fijo.
- `calcularPrecioFinal()` es un método abstracto de `Membresia`, con retorno `double`; cada clase lo redefine. El cálculo se redondea al peso chileno más cercano con `Math.round`; la tabla muestra pesos sin decimales y el formulario ofrece una vista previa al completar datos válidos. No se guarda el precio final redundante en MySQL.

## C3. Comportamiento común
Interfaz `Beneficiable` con método `String mostrarBeneficios()`. La mensual describe clases y congelación; la anual describe sesiones de entrenador y descuento de renovación. El controlador la usa en el detalle de la fila seleccionada. Es independiente del cálculo del precio.

## C4. Cliente y validaciones
Cliente tiene RUT, nombre, correo y teléfono. Un cliente puede tener cero o varias membresías, cada membresía tiene un cliente. RUT con 7 u 8 dígitos, guion y dígito verificador válido (módulo 11, acepta K); admite puntos de miles opcionales y guarda sin puntos. Teléfono: se guarda con 9 dígitos; admite espacios, guiones, paréntesis y prefijo +56 al ingresar. Correo: formato local@dominio.extensión, sin espacios internos ni puntos consecutivos, iniciales o antes del arroba; el dominio no admite signos distintos de letras, números, puntos y guiones, y cada segmento empieza y termina con letra o número; validación sintáctica, no comprueba existencia del buzón. Nombre obligatorio.

## C5. Identificador
`MEM-XXXX` con cuatro dígitos del 0001 al 9999. Generación automática al guardar, mediante secuencia en MySQL. No se modifica una vez registrado y no se reutiliza al eliminar. La clave primaria y el repositorio rechazan duplicados; al agotar los códigos se informa el motivo.

## C6. Estados y R1
`ACTIVA → SUSPENDIDA → VENCIDA`. Alta siempre ACTIVA. El botón Avanzar estado realiza solo una transición al siguiente. La fecha de término es inclusiva; SUSPENDIDA puede avanzar a VENCIDA únicamente después de dicha fecha. El cambio es manual; aunque se alcance la fecha estando ACTIVA, se debe pasar por SUSPENDIDA sin saltar estados. VENCIDA no admite edición, eliminación ni avance; se muestra el motivo del rechazo. Los días de congelación se muestran como beneficio disponible únicamente cuando está ACTIVA; no se utilizan para regresar de SUSPENDIDA a ACTIVA ni alteran automáticamente las fechas. Esta interpretación de congelación y vencimiento manual requiere confirmación docente.

## C7. Validaciones y mensajes
Código válido/no duplicado; precio base entero positivo; fechas obligatorias con término no anterior a inicio, años entre 1000 y 9999; RUT válido, nombre obligatorio, teléfono de nueve dígitos, correo válido; meses, clases, días y sesiones enteros positivos; descuento entero 1–99. Los errores de negocio se informan mediante excepciones y mensajes descriptivos visibles en el formulario o tabla. Los ejemplos son ficticios.

## C8. Persistencia y estructura
Java 21, Maven, JavaFX con FXML y MVC. MySQL con JDBC, DAO de contrato e implementación concreta, Repository, `PreparedStatement` y cierre de recursos. Esquema con clave primaria, clave foránea y secuencia de códigos. Git debe reflejar el trabajo auténtico de ambos integrantes; no se ha creado historial de ejemplo.

## Variantes sorteadas (solo estas dos)
**R1 — Avance de estado:** una etapa a la vez, sin retroceso ni saltos, estado final ineditable e ineliminable con mensaje.

**I3 — Filtro por tipo:** selector Todos/Mensual/Anual combinado mediante AND con búsqueda en tiempo real por código, nombre o RUT. Los resultados se muestran en una TableView respaldada por ObservableList y FilteredList.
