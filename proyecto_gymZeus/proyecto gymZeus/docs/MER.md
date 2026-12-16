# Modelo entidad-relación (MySQL)

```mermaid
erDiagram
    CLIENTE ||--o{ MEMBRESIA : tiene
    CLIENTE {
        varchar rut PK
        varchar nombre
        varchar correo
        char telefono
    }
    MEMBRESIA {
        char codigo PK
        varchar rut_cliente FK
        enum tipo
        date fecha_inicio
        date fecha_termino
        enum estado
        int precio_base
        int meses
        int clases
        int dias_congelacion
        int descuento
        int sesiones
    }
    SECUENCIA_MEMBRESIA {
        int id PK
        int ultimo
    }
```

Relación cliente 1:N membresía. Tabla única para la jerarquía (discriminador tipo y campos específicos nulos cuando no aplican). Los CHECK controlan los atributos por subtipo. Cada atributo no clave depende de su clave primaria; los datos de contacto se almacenan una sola vez y no se guarda el precio calculado. La secuencia independiente es infraestructura para generar códigos sin reutilización, no una entidad del negocio. El diagrama coincide con `sql/gimzeus.sql`.
