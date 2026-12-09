# Guía de sustentación – Proyecto final POO
Karol Josep Garcia Martinez – 6902510012 · Jose Monterrosa – 6902510006 · Grupo 5

> Regla de oro: **todo lo que digas debe poder señalarse en pantalla, en el código o en un CSV.** Si no lo puedes mostrar, no lo afirmes.

## 0. Antes de entrar (5 minutos)
- Abre la app (`java -jar Alumbrado.jar .` o F6 en NetBeans) y ten abiertos: `registro.csv`, `fuente.csv`, la carpeta UML y `Principal.java`.
- Ten a la mano el informe (Word) y el PNG del diagrama 01 (arquitectura) y del diagrama de paquetes.
- Verifica que entras como Consultor y que puedes iniciar sesión con `admin / admin123`.
- Cierra todo lo demás. Una demo que falla por una ventana mal puesta cuesta más que un error de código.

## 1. Discurso de 2 minutos (apréndelo con tus palabras)
"Hicimos una aplicación de escritorio en Java con Swing y JFreeChart que analiza la energía facturada y consumida en nueve municipios de Bolívar entre 2015 y 2025, con datos del SUI guardados en CSV. **El SUI no trae alumbrado público**, así que trabajamos con la clase de uso Oficial más Otros como aproximación y lo decimos en pantalla y en cada reporte. El diseño está por capas: modelo, datos, servicios, reportes, gráficos y vista, y la clase principal es `Principal`. Calculamos ocho indicadores y distinguimos tres casos que casi nunca se distinguen: **cero real, dato no disponible y municipio sin registro**. Cada cifra se puede rastrear hasta el archivo original con su SHA-256. Tiene 50 pruebas automáticas que comparan el sistema contra los archivos originales."

## 2. Demo guiada (6–7 minutos)
1. **Inicio**: señala las tarjetas y el panel de datos faltantes (Norosí 2015 sin registro). *"Esto es lo que no inventamos."*
2. **Municipios**: elige Norosí, muestra que 2016–2018 dice ND y no 0. Doble clic en un registro → detalle con la fuente (archivo, fecha de consulta, SHA-256).
3. **Indicadores**: Córdoba → variación acumulada, precio implícito, alertas de atípicos. Cambia a Norosí → acumulada "no calculable" con el motivo y la variante "desde el primer año con dato".
4. **Gráficos**: tendencia de varios municipios, cambia a la pestaña de barras. Muestra el hueco de Norosí. Cambia la clase de uso a "Solo Oficial" y mira cómo cambian las curvas (*esto prueba por qué hay que declarar la aproximación*).
5. **Reportes**: genera el HTML, ábrelo, muestra advertencias y fuentes; menciona que se imprime a PDF desde el navegador.
6. **Configuración**: inicia sesión como admin, corrige un valor con motivo (usa uno de prueba y luego dilo: "solo de demostración"), muestra la bitácora. *Ojo:* esto modifica `registro.csv`; antes de la sustentación guarda una copia de `datos/depurado` para restaurar.
7. **Cierra con el código**: abre `Principal.java` (main) y el diagrama de paquetes.

**Reparto sugerido:** quien presente el modelo de datos (CSV, fuentes, reglas) habla de la primera mitad; el otro, de diseño POO, indicadores y pruebas. Los dos deben poder contestar cualquier cosa de la sección 3.

## 3. Preguntas probables y cómo responderlas

### Sobre el problema y los datos
**¿Esto es el gasto en alumbrado público?** No. El reporte del SUI trae valor facturado y consumo por clase de uso, no alumbrado. Lo tratamos como aproximación (Oficial + Otros por defecto, configurable) y lo declaramos en pantalla y reportes, como pide la sección 7 del enunciado. Lo mostramos en la sección 8.4 del informe: la conclusión cambia según la clase.

**¿Por qué Oficial y Otros?** Porque el alumbrado lo paga la administración municipal, que en el reporte cae en clases no residenciales como Oficial u Otros. Es una hipótesis, no una verificación; por eso es configurable y está pendiente de confirmar con el docente. *(No digas que "Otros es alumbrado": no lo sabemos.)*

**¿Por qué CSV y no una base de datos?** Lo pide el enunciado. Además es portable y el repositorio está detrás de una interfaz (`RepositorioDatos`), así que cambiar a una base de datos solo implica una clase nueva.

**¿Cómo manejan los datos faltantes?** Tres estados: `CERO` (valor 0 reportado), `ND` (el SUI dice no disponible) y `SIN_REGISTRO_EN_FUENTE` (el municipio no aparece en el archivo). Se ven distinto en tablas, gráficos y reportes. Nunca se rellena ni se interpola.

**¿Qué pasa con Norosí?** No tiene 2015 (sin registro), 2016–2018 son ND y 2019–2020 valen cientos de miles de pesos. Su acumulada 2015–2025 es no calculable; la variante desde el primer dato (+4.676 %) sale de una base mínima y está rotulada. No es crecimiento real.

**¿Cómo suman varias empresas?** Un municipio puede tener varias empresas el mismo año. Se suman solo los valores disponibles; si todas son ND, el valor municipal es ND. Se muestra cuántas empresas aportaron. No sumamos "Total Residencial" porque no coincide con sus partes en Total Facturado.

**¿Cómo saben que los datos están bien?** Los crudos se guardan intactos con SHA-256 en `fuente.csv`. Las pruebas recalculan la suma directamente del archivo original y la comparan con la del sistema (6 casos reales). Cuenta que se detectaron y documentaron cosas raras en lugar de corregirlas.

**¿Las unidades?** El archivo no las declara. Asumimos COP y kWh porque el precio implícito (360–1.130 COP/kWh en Oficial) es coherente. Está dicho como supuesto.

**¿Por qué se cayó 2025 en cinco municipios?** No lo sabemos con estos datos: puede ser reducción real, cambio de clasificación de usuarios o reporte incompleto. Lo dejamos como limitación y como primera verificación pendiente con el SUI.

### Sobre indicadores
**¿Cómo calculan la variación?** (G(t) − G(t−1)) / G(t−1) × 100. Si el año anterior es cero, ND o sin registro, devuelve "no calculable" con el motivo; nunca divide por cero (`ServicioIndicadores.variacion`).

**¿La participación sobre qué total?** Sobre la suma de los **9 municipios del grupo con dato**, no sobre el departamento. Está dicho en pantalla.

**¿Cómo detectan atípicos?** Calculan el precio implícito (facturado / consumo) por municipio y año, y marcan los que se alejan más de 3 desviaciones robustas de la mediana: |P − mediana| / (1,4826 · MAD). Mediana y MAD porque con 9 datos la media y la desviación se contaminan con los mismos atípicos. Solo es una alerta: no cambia el dato.

**¿Por qué no ajustaron por inflación?** Quedó como mejora futura; por eso todas las variaciones dicen "nominal, sin inflación". Y por eso afirmamos que gran parte del aumento es precio (Morales: consumo +61 % vs facturado +230 %).

### Sobre POO (aquí se gana la nota)
**¿Dónde hay encapsulamiento?** Atributos privados con getters en todo el modelo. `Registro` solo cambia su valor con `corregir()`, que también cambia el estado y marca el registro como `CORREGIDO`.

**¿Dónde hay herencia?** `ReporteBase` (abstracta) tiene lo común de los reportes; `ReporteHtml` y `ReporteCsv` la extienden. También los paneles extienden `JPanel` y las excepciones extienden `Exception`.

**¿Dónde hay polimorfismo?** `PanelReportes` recibe una `List<GeneradorReporte>` y llama a `generar()`; no sabe si es HTML o CSV. Igual con `GeneradorGrafico` (la vista no sabe que es JFreeChart) y `RepositorioDatos`.

**¿Para qué sirven las interfaces?** Para separar *qué* de *cómo*: `RepositorioDatos` (CSV hoy), `GeneradorGrafico` (JFreeChart hoy), `GeneradorReporte` (formato), `Actualizable` (paneles que se refrescan).

**¿Qué es la clase `ReporteBase` y por qué es abstracta?** No tiene sentido crear un "reporte genérico"; define cómo se recolectan advertencias e indicadores y deja el formato a las subclases. Es abstracta porque no implementa `generar()`.

**¿Dónde usan excepciones?** Tres verificadas: `ArchivoDatosException` (leer/escribir CSV), `AutenticacionException` (login o permisos) y `ValidacionException` (lista de errores al importar o corregir). Son verificadas para que el compilador obligue a manejarlas, y la interfaz muestra el mensaje en lugar de romperse.

**¿Por qué agregación y no composición?** Composición solo cuando la parte no puede existir sin el todo: `VentanaPrincipal` con sus paneles. `ContextoAplicacion` y `RepositorioCsv` agregan objetos que existen aparte (los datos viven en los CSV). En el dominio no usamos composición. *(Es el error que nos marcaron en el Taller 4.1; este punto lo van a mirar.)*

**¿Cuál es la clase principal?** `alumbrado.app.Principal`, con `main`. Busca la carpeta de datos, crea `ContextoAplicacion`, el generador de gráficos y los de reportes, y abre `VentanaPrincipal`. Aparece resaltada en el diagrama 01.

**¿Qué patrón de diseño usaron?** Repositorio (`RepositorioDatos`), estrategia (los generadores intercambiables) y un contexto compartido (`ContextoAplicacion`). Si te preguntan por observer: los paneles implementan `Actualizable` y la ventana los refresca al cambiar la configuración. No lo llames "patrón perfecto"; es una versión sencilla.

**¿Por qué `Registro` guarda `idFuente` y no un objeto `Fuente`?** Porque así es el modelo de datos (clave foránea en `registro.csv`) y permite filtrar sin cargar la fuente. La fuente se busca por id cuando hace falta (`ServicioConsulta.fuenteDe`).

**¿Dónde están los enums y para qué?** `Concepto`, `ClaseUso`, `EstadoDato`, `TipoDato`, `EstadoCobertura`, `Rol`. Evitan cadenas mal escritas y valores inválidos y hacen explícitos los tres estados del dato.

### Sobre JFreeChart y la interfaz
**¿Por qué JFreeChart?** El profe confirmó que se puede usar. Resuelve líneas y barras con ejes, leyenda y exportación a PNG. Está aislado en `GeneradorGraficoJFreeChart`; si se prohibiera, solo se reescribe esa clase.

**¿Cómo se actualiza la interfaz al cambiar el año o la clase?** La barra superior cambia `ConfiguracionAnalisis` (compartida en `ContextoAplicacion`) y llama a `refrescarTodo()`, que ejecuta `actualizar()` en cada panel (interfaz `Actualizable`).

### Sobre seguridad y pruebas
**¿Cómo guardan las contraseñas?** SHA-256 de sal + contraseña, en `usuario.csv`. No hay texto plano. (Sé honesto: SHA-256 con sal es adecuado para un curso; en producción se usa bcrypt o argon2.)

**¿Cómo prueban el sistema?** `PruebasSistema` (50 pruebas, sin librerías) con ejemplos calculados a mano (150 = 100 + 50, base cero, ranking, participación 75/25…), datos reales contra originales, autenticación, corrección con bitácora e importación. Corren con `pruebas.bat`. Las que modifican datos usan una copia, no los CSV reales.

**¿Qué mejorarían?** Ajuste por inflación, cada una de las 12 clases de uso por separado (hoy hay 7 combinaciones predefinidas), mapa temático, JUnit, más reportes del SUI (recaudo, usuarios).

## 4. Trampas y cómo no caer
- No digas "gasto en alumbrado público". Di "valor facturado de la clase de uso seleccionada".
- No digas que "Otros es alumbrado". Di "es la hipótesis que dejamos configurable".
- No expliques la caída de 2025: di que los datos no lo permiten.
- Si te piden algo que no hicimos (por ejemplo mapa o inflación): "no entró en el alcance; está como mejora futura porque requiere X". Mejor un "no lo hicimos y sé cómo se haría" que inventar.
- Si te señalan una línea de código que no recuerdas: lee el nombre del método y el comentario, explica qué entra y qué sale. No improvises el porqué.
- Si falla algo en vivo: tienes capturas en `docs/capturas`, el reporte de ejemplo en `docs/ejemplo_reporte` y el informe.

## 5. Mini-glosario de 30 segundos
- **ND**: el SUI dice "no disponible". **Cero real**: reportaron 0. **Sin registro**: el municipio no aparece en el archivo.
- **Precio implícito**: facturado ÷ consumo, COP por kWh.
- **MAD**: mediana de las desviaciones absolutas respecto a la mediana; medida de dispersión robusta.
- **SHA-256**: huella del archivo; si cambia un byte, cambia la huella.
- **Agregación vs composición**: la parte puede vivir sin el todo / no puede.
