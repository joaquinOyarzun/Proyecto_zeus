# Pruebas de integración a realizar en IntelliJ + MySQL

| Caso | Resultado esperado | Situación |
|---|---|---|
| `mvn clean compile` y `mvn javafx:run` | Compila y abre la tabla | Pendiente |
| Registrar cliente válido | Se guarda y aparece al crear membresía | Pendiente |
| RUT duplicado | Mensaje de error; no se duplica | Pendiente |
| Crear mensual de $20.000 por 3 meses | MEM-XXXX, ACTIVA, $60.000 | Pendiente |
| Crear anual de $240.000 con 15% | $204.000 | Pendiente |
| Buscar por nombre + elegir Anual | Solo coincidencias anuales | Pendiente |
| Editar precio | Mismo código y estado; nuevo precio | Pendiente |
| Avanzar ACTIVA | SUSPENDIDA, nunca VENCIDA directamente | Pendiente |
| Intentar vencer antes del día siguiente al término | Mensaje, conserva SUSPENDIDA | Pendiente |
| Avanzar suspendida con término pasado | VENCIDA | Pendiente |
| Editar/eliminar VENCIDA | Rechazado y motivo visible | Pendiente |
| Eliminar ACTIVA o SUSPENDIDA | Confirmación y desaparición de fila | Pendiente |
| Reiniciar aplicación | Se conservan datos MySQL | Pendiente |
| Desconectar MySQL | Mensaje y posibilidad de reintentar | Pendiente |

Las pruebas de modelo ejecutadas se registran por separado en RESULTADOS_PRUEBAS.txt. No equivalen a pruebas gráficas o de base de datos.
