# MotorFix – Taller mecánico y tienda de repuestos

Aplicación de escritorio **Java 17+ / JavaFX / Maven / MySQL**, arquitectura **MVC** + patrón **DAO/Repository**.
Asignatura DSY1102 – Evaluación Final Transversal (Encargo con Defensa).

## Creado en
JDK 17 o superior · IntelliJ IDEA · MySQL 8 + MySQL Workbench · Maven (incluido en IntelliJ)

## Arquitectura
```
cl.motorfix
├── App.java                 Clase de inicio JavaFX
├── model/                   MODELO  Facturable (interfaz), VehiculoEnServicio (abstracta), VehiculoReparacion,
│                            VehiculoConRepuestos, Repuesto
├── controller/              CONTROLADOR  PrincipalController, SegundaVentanaController
├── repository/              REPOSITORY  VehiculoRepository, RepuestoRepository (único acceso del controlador)
├── dao/                     Interfaces VehiculoDAO / RepuestoDAO + implementaciones *DAOMySQL + ConexionBD
├── exception/               ValidacionException, AccesoDatosException
└── util/                    Validador, Formato, Alertas
resources/cl/motorfix/view/  VISTA  principal.fxml, segunda_ventana.fxml, estilos.css
