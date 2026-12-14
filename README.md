# MotorFix – Taller mecánico y tienda de repuestos

Aplicación de escritorio **Java 17+ / JavaFX / Maven / MySQL**, arquitectura **MVC** + patrón **DAO/Repository**.
Asignatura DSY1102 – Evaluación Final Transversal (Encargo con Defensa).

## Requisitos
JDK 17 o superior · IntelliJ IDEA · MySQL 8 + MySQL Workbench · Maven (incluido en IntelliJ)

## Puesta en marcha
1. En MySQL Workbench ejecutar **`sql/schema.sql`** completo (crea la BD `motorfix` con datos de ejemplo).
2. Abrir `src/main/java/cl/motorfix/dao/ConexionBD.java` y ajustar **solo** las constantes `URL`, `USUARIO` y `CLAVE` si tu MySQL es distinto.
3. IntelliJ: *File > Open* → seleccionar `pom.xml` → *Open as Project*. Esperar que Maven descargue dependencias.
4. Ejecutar la clase `cl.motorfix.App` (o en terminal: `mvn javafx:run`).
5. Pruebas unitarias: `mvn test`.

## Arquitectura
```
cl.motorfix
├── App.java                 Clase de inicio JavaFX + raíz de composición (elige el DAO concreto)
├── model/                   MODELO  Facturable (interfaz), VehiculoEnServicio (abstracta), VehiculoReparacion,
│                            VehiculoConRepuestos, Repuesto
├── controller/              CONTROLADOR  PrincipalController, SegundaVentanaController
├── repository/              REPOSITORY  VehiculoRepository, RepuestoRepository (único acceso del controlador)
├── dao/                     Interfaces VehiculoDAO / RepuestoDAO + implementaciones *DAOMySQL + ConexionBD
├── exception/               ValidacionException, AccesoDatosException
└── util/                    Validador, Formato, Alertas
resources/cl/motorfix/view/  VISTA  principal.fxml, segunda_ventana.fxml, estilos.css
```
Flujo: **Vista (FXML) → Controlador → Repository → interfaz DAO → DAO MySQL → BD**, y de vuelta hasta la `ObservableList` de la tabla.

## Funcionalidades
- Tabla principal (Patente, Marca, Modelo, Dueño, Problema, Tipo de Servicio, Repuesto / Stock, Disponible en Tienda, Costo, Fecha Límite).
- Filtrado **en tiempo real** (sin botón) por patente, marca, modelo, dueño, problema, tipo de servicio y repuesto.
- **CRUD de vehículos** (crear, listar, editar, eliminar) con sentencias parametrizadas y transacciones.
- Segunda ventana: buscar repuestos por modelo (con opción "solo disponibles"), registrar/editar vehículos, registrar repuestos.
- Validaciones: campos obligatorios, costos/precios > 0, stock ≥ 0, fecha `dd/MM/yyyy` real, patente duplicada.

## Entrega (AVA)
ZIP del proyecto **con la carpeta `.git`**, sin `target/` ni `.idea/`, incluyendo `sql/schema.sql` y `docs/MER_normalizado.*`; más la URL del repositorio público.
