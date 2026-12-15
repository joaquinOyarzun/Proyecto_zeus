# GimZeus - Sistema de gestión de gimnasio

## Integrantes
- Joaquín Oyarzún.
- Gabriel Alexander Vargas Morales.

## Descripción del proyecto

GimZeus es una aplicación de escritorio que permite administrar los clientes y las membresías de un gimnasio.

## Funcionalidades

- Registrar clientes.
- Registrar, listar, buscar, editar y eliminar membresías.
- Calcular el precio final de cada membresía.
- Validar los datos ingresados.
- Administrar los estados de las membresías.
- Filtrar membresías por tipo.
- Almacenar información en MySQL.

## Tipos de membresías

### Mensual
- Cantidad de meses contratados.
- Clases incluidas.
- Días de congelación permitidos.
- Precio final: precio base multiplicado por los meses.

### Anual
- Descuento de renovación.
- Sesiones con entrenador.
- Precio final: precio base menos el descuento correspondiente.

Los precios se redondean al peso chileno más cercano.

## Variantes asignadas

### R1 - Avance de estado

ACTIVA → SUSPENDIDA → VENCIDA

Las membresías solo pueden avanzar al estado siguiente.
Una membresía vencida no puede editarse ni eliminarse.

### I3 - Filtro por tipo

Permite filtrar las membresías mensuales y anuales,
combinando el filtro con la búsqueda en tiempo real.

## Validaciones

- RUT con dígito verificador válido.
- Teléfono de nueve dígitos.
- Correo electrónico válido.
- Precios y cantidades positivas.
- Fechas correctas.
- Código único con formato MEM-XXXX.
- Identificador no modificable.

## Tecnologías utilizadas

- Java 21.
- JavaFX.
- MySQL.
- JDBC.
- Maven.
- FXML y CSS.
- Git y GitHub.

## Arquitectura

El proyecto utiliza MVC y el patrón DAO/Repository
para separar la interfaz, la lógica del programa
y el acceso a la base de datos.

## Distribución del trabajo

- Joaquín: programación y lógica de negocio.
- Gabriel: interfaz gráfica y base de datos.
- Ambos: integración y pruebas finales.

## Ejecución

1. Configurar MySQL.
2. Ejecutar el script sql/gimzeus.sql.
3. Configurar las credenciales de conexión.
4. Ejecutar mvn clean javafx:run.

## Estado del proyecto

En desarrollo e integración de sus componentes.

## Referencias

- Pauta de evaluación DSY1102, Duoc UC, 2025.
- Ayudantía EP3 OndaAustral.
- Correcciones entregadas por el profesor.