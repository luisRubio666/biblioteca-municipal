# Sistema de Biblioteca Municipal

Aplicación de escritorio en Java (JavaFX y MySQL) para gestionar los préstamos de una biblioteca municipal. Proyecto de la Evaluación Final Transversal de **DSY1102 Programación Orientada a Objetos** (Duoc UC).

## Integrantes

- Luis Rubio
- Alexa Espinoza
- Fernanda Valenzuela

---

## Descripción

Sistema de gestión bibliotecaria desarrollado con arquitectura en capas (**MVC + DAO/Repository**) y persistencia en MySQL (3FN). Permite registrar, editar, renovar, avanzar de estado y eliminar préstamos de **Libros**, **Revistas** y **Tesis** asociados a socios, calculando costos, descuentos por volumen y multas por atraso.

### Funcionalidades principales
- **Gestión de préstamos y socios:** Registro, edición, eliminación y búsqueda en tiempo real por código de préstamo o nombre del socio y tipo de material.
- **Ciclo de estados y atrasos:** Control de flujo `Solicitado` → `Prestado` → `Atrasado` → `Devuelto`, con validación de vencimientos, bloqueo de acciones en préstamos devueltos y cálculo automático de multas por días de atraso.
- **Renovaciones:** Extensión de plazo para libros (hasta 2 renovaciones) y revistas (1 renovación) mediante la interfaz `Renovable`.
- **Interfaz estilizada:** Hoja de estilos unificada (`estilos.css`) con indicadores totales en tiempo real y codificación visual por estado en la tabla.

---

## Tecnologías

- **Java 21**
- **JavaFX** (Controls, FXML, Scene Builder)
- **Maven**
- **MySQL 8+**

---

## Estructura del proyecto

```text
biblioteca-municipal/
├── db/
│   ├── 01_biblioteca_municipal.sql
│   ├── 02_datos_prueba.sql
│   └── mer_biblioteca.png
├── src/main/java/
│   └── cl/duoc/bibliotecamunicipal/
│       ├── App.java
│       ├── Launcher.java
│       ├── model/
│       ├── persistence/
│       ├── repository/
│       └── controller/
├── src/main/resources/cl/duoc/bibliotecamunicipal/view/
│   ├── principal-view.fxml
│   ├── formulario-prestamo-view.fxml
│   ├── formulario-socio-view.fxml
│   └── estilos.css
├── pom.xml
└── README.md
```

---

## Ejecución

1. **Base de datos:** Ejecuta `db/01_esquema.sql` y `db/02_datos_prueba.sql` en MySQL para crear la base `biblioteca_municipal` y cargar los datos iniciales.
2. **Aplicación:** Ejecuta desde la raíz del proyecto:
   ```bash
   mvn clean javafx:run
   ```
   O inicia la clase `cl.duoc.bibliotecamunicipal.Launcher` desde tu IDE.