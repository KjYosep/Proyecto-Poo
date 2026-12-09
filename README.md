# Proyecto final POO – Sistema de información del alumbrado público, Bolívar 2015–2025

**Autores:** Karol Josep Garcia Martinez – 6902510012 · Jose Monterrosa – 6902510006 (Grupo 5)
**Docente:** Juan C. García-Ojeda · Universidad de Cartagena · Ingeniería de Sistemas
**Municipios (Magdalena Medio y Circundantes):** Córdoba, Zambrano, Arenal, Cantagallo, Morales, San Pablo, Santa Rosa del Sur, Simití y Norosí

Aplicación de escritorio en **Java 8+ (Swing + JFreeChart)** que analiza la energía facturada (COP) y el consumo (kWh) de estos municipios, tomados del SUI (Superservicios), con una base de datos en archivos **CSV**. El SUI usado no trae una columna de alumbrado público, así que el sistema trabaja sobre la clase de uso elegida (por defecto Oficial + Otros) y lo declara en pantalla y en cada reporte: **es una aproximación, no el gasto total del alumbrado**.

## Cómo ejecutarlo

**Opción A – sin compilar:** desde la carpeta del proyecto, `java -jar Alumbrado.jar .` (Windows: doble clic en `ejecutar_jar.bat`). El `.jar` necesita la carpeta `lib/` a su lado.

**Opción B – compilar:** `compilar.bat` (Windows) o `./compilar.sh`; luego `ejecutar.bat` / `./ejecutar.sh`.

**Pruebas automáticas (50):** `pruebas.bat` / `./pruebas.sh`.

**Opción C – NetBeans** (el profe lo pidió en NetBeans):
1. *File → New Project → Java with Ant → Java Application*. Nombre: `Proyecto_Final_POO`. Desmarca *Create Main Class*.
2. Cierra NetBeans un momento o usa el explorador: copia la carpeta `src/alumbrado` dentro de la carpeta `src` del proyecto nuevo, y copia también las carpetas `datos` y `lib` a la raíz del proyecto.
3. Clic derecho en *Libraries → Add JAR/Folder* y agrega `lib/jfreechart-1.0.19.jar` y `lib/jcommon-1.0.23.jar`.
4. *Properties → Run → Main Class:* `alumbrado.app.Principal`. En *Working Directory* pon la carpeta raíz del proyecto (la que contiene `datos`).
5. *Run (F6)*. Si no encuentra `datos/depurado`, la aplicación abre un selector para que indiques la carpeta.

## Usuarios
- **Consultor:** no necesita contraseña. Consulta, filtra, grafica y genera reportes.
- **Administrador:** usuario `admin`, contraseña inicial `admin123` (se guarda solo el hash). Puede importar CSV del SUI, corregir valores y ver la bitácora.

## Estructura
```
src/alumbrado/
  app/        Principal (clase principal, main)
  modelo/     Municipio, Fuente, Registro, Cobertura, Usuario, CambioBitacora + enums
  datos/      RepositorioDatos (interfaz), RepositorioCsv, ImportadorSui, ValidadorDatos, Bitacora, Usuarios, CsvUtil
  servicio/   ServicioConsulta, ServicioIndicadores (I-1…I-8), ServicioCobertura, Autenticacion, GestionDatos, ContextoAplicacion
  grafico/    GeneradorGrafico (interfaz) y GeneradorGraficoJFreeChart
  reporte/    GeneradorReporte (interfaz), ReporteBase, ReporteHtml, ReporteCsv
  vista/      VentanaPrincipal, paneles (Inicio, Municipios, Indicadores, Gráficos, Reportes, Configuración), diálogos
  excepcion/  ArchivoDatosException, AutenticacionException, ValidacionException
  pruebas/    PruebasSistema (sin librerías externas)
datos/crudo/       22 CSV originales del SUI (copia exacta) · datos/depurado/  CSV del sistema (UTF-8)
docs/              Requerimientos, diccionario de datos, informe, guía de sustentación, capturas, ejemplo de reporte
UML/               .mdj de StarUML (6 diagramas) y PNG de cada diagrama + diagrama de paquetes
lib/               JFreeChart 1.0.19 y JCommon 1.0.23
```
