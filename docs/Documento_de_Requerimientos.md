# Documento de requerimientos del sistema

**Proyecto final POO – Sistema de información para el análisis del alumbrado público, Bolívar 2015–2025**
Autores: Karol Josep Garcia Martinez – 6902510012 · Jose Monterrosa – 6902510006 · Grupo 5
Docente: Juan C. García-Ojeda · Universidad de Cartagena · Ingeniería de Sistemas
Municipios asignados (Magdalena Medio y Circundantes): Córdoba, Zambrano, Arenal, Cantagallo, Morales, San Pablo, Santa Rosa del Sur, Simití y Norosí

---

## 1. Propósito y alcance

Aplicación de escritorio en **Java (Swing)** que permite consultar, comparar y analizar la evolución 2015–2025 de la energía facturada a los municipios del grupo, a partir de los reportes del SUI, con datos guardados en archivos **CSV**.

**Qué mide realmente el sistema.** El reporte del SUI usado (*Consolidado Energía por Empresa, Departamento y Municipio*) trae **valor facturado (COP)** y **consumo (kWh)** de energía eléctrica por clase de uso (estratos 1–6, industrial, comercial, oficial, otros). **No trae una columna de alumbrado público.** Por eso, según la sección 7 del enunciado, los resultados se presentan como *valor facturado y consumo de energía de la clase de uso seleccionada*, y **no como gasto total del alumbrado público**. La clase usada como aproximación (Oficial, Otros o ambas) se declara en pantalla y en cada reporte. Por defecto el sistema usa **Oficial + Otros**; se puede cambiar a solo Oficial o solo Otros desde la barra superior. *(Pendiente: confirmar con el docente cuál clase usar como aproximación.)*

**Fuera de alcance:** mapa temático (opcional, no hay cartografía en la fuente), recaudo, inversión y mantenimiento (no vienen en la fuente), ajuste por inflación (se documenta como mejora futura).

## 2. Usuarios

| Actor | Descripción | Permisos |
|---|---|---|
| Consultor | Cualquier persona que abre la aplicación | Consultar, filtrar, comparar, ver gráficos e indicadores, generar reportes |
| Administrador | Usuario autenticado (usuario y contraseña) | Todo lo del consultor + importar, corregir y ver el historial de cambios |

## 3. Requerimientos funcionales

| Id | Requerimiento | Criterio de aceptación | Pantalla |
|---|---|---|---|
| RF-01 | Consultar registros históricos | La tabla muestra municipio, año, empresa, concepto, clase de uso, valor, estado y fuente; se puede ordenar por cualquier columna y buscar por texto | Municipios |
| RF-02 | Búsqueda por municipio | Lista desplegable con los 9 municipios; al elegir uno se muestra solo su información | Municipios / Detalle |
| RF-03 | Filtro por vigencia | Año único o intervalo dentro de 2015–2025; no acepta intervalos invertidos | Todas |
| RF-04 | Indicadores | Se calculan los indicadores de la sección 5 y se muestran en tarjetas | Inicio |
| RF-05 | Tendencias | Gráfico de líneas con la evolución anual del municipio (o municipios) elegido | Gráficos |
| RF-06 | Comparación territorial | Selección de varios municipios; gráfico de barras y tabla comparativa para uno o varios años | Gráficos |
| RF-07 | Consulta de detalle | Desde un indicador o barra se abre la lista de registros que lo componen (empresa, valor, estado, fuente) | Detalle |
| RF-08 | Gestión de datos | El Administrador importa un CSV del SUI y corrige un valor; cada cambio queda en una bitácora (quién, cuándo, valor anterior y nuevo, motivo) | Configuración |
| RF-09 | Validación | Se rechazan o marcan: año fuera de rango, valor no numérico, valor negativo, municipio inexistente, registro duplicado, archivo con columnas distintas a las esperadas | Importación |
| RF-10 | Reportes | Reporte con municipios, período, indicadores, tablas, gráfico, fecha de generación, fuente y advertencias; exporta a **CSV** y a **HTML imprimible a PDF** | Reportes |
| RF-11 | Faltantes | Panel que lista municipio–año–concepto con estado `SIN_REGISTRO_EN_FUENTE`, `SOLO_ND` o `CON_DATOS` | Inicio / Reportes |
| RF-12 | Documentación de fuentes | Cada registro enlaza a su fuente (reporte, fecha de consulta, archivo); se puede ver desde el detalle | Detalle |

## 4. Reglas de datos (obligatorias)

1. **Cero reportado, dato no disponible y municipio sin registro son tres estados distintos** (`CERO`, `ND`, `SIN_REGISTRO_EN_FUENTE`) y se muestran distinto en tablas, gráficos y reportes. La ausencia nunca se interpreta como gasto cero.
2. **No se completan ni se inventan valores.**
3. Los registros **observados** (de la fuente) se distinguen de los **calculados** por el sistema y de los **corregidos** por el administrador (`tipo_dato` = `OBSERVADO`, `CALCULADO`, `CORREGIDO`). Toda corrección queda en la bitácora con valor anterior, valor nuevo, usuario, fecha y motivo.
4. Un municipio puede tener varias empresas en un año. El valor municipal es la **suma de los valores disponibles** de todas las empresas; si todas son ND, el valor municipal es *no disponible*. Siempre se informa cuántas empresas aportaron.
5. Los totales de la fuente ("Total Residencial", "Total No Residencial") **no se usan para sumar** porque en Total Facturado no coinciden con sus partes (ver diccionario de datos, limitación 2).

## 5. Indicadores

Sea *G(m, t)* el valor facturado de la clase de uso seleccionada para el municipio *m* en el año *t* (suma de empresas, regla 4).

| Id | Indicador | Fórmula | Condición cuando no se puede calcular |
|---|---|---|---|
| I-1 | Valor registrado por municipio y año | G(m, t) | Se muestra `ND` o "sin registro" |
| I-2 | Variación porcentual anual | V(t) = (G(t) − G(t−1)) / G(t−1) × 100 | Si G(t−1) es cero o no disponible, o G(t) no está disponible: "no calculable" con el motivo; nunca se divide por cero |
| I-3 | Variación acumulada 2015–2025 | (G(2025) − G(2015)) / G(2015) × 100 | Solo si ambos años están disponibles. **Norosí no tiene 2015**, así que su acumulada se indica como "no calculable" y se ofrece la acumulada desde su primer año disponible, rotulada como tal |
| I-4 | Promedio anual del período | Promedio de los G(t) válidos | Se informa con cuántas vigencias se calculó |
| I-5 | Participación municipal | P(m) = G(m) / Σ G(i) × 100 | El total es **la suma de los 9 municipios del grupo con dato**, no del departamento; así se declara |
| I-6 | Máximo, mínimo y ranking | Orden por valor para un año | Los municipios sin dato quedan fuera del ranking y se listan aparte |
| I-7 | Precio implícito (complementario) | Valor facturado / consumo (COP/kWh) | Solo si ambos existen y el consumo es mayor que cero |
| I-8 | Registros atípicos | Se calcula el precio implícito (I-7) de los municipios con dato en ese año; se marca el que se aleja más de 3 desviaciones robustas de la mediana: |P − mediana| / (1,4826 · MAD) > 3, donde MAD es la mediana de las desviaciones absolutas | Solo con 4 o más municipios con dato y MAD > 0. Es una **alerta**, no se corrige ni se elimina |

## 6. Requerimientos no funcionales

| Atributo | Requerimiento concreto |
|---|---|
| Usabilidad | Menú lateral (Inicio, Municipios, Indicadores, Gráficos, Reportes, Configuración) como el ejemplo del enunciado; mensajes claros ante datos faltantes |
| Integridad | Validación al importar (RF-09); los indicadores salen solo de `registro.csv` |
| Trazabilidad | Todo valor muestra su `id_fuente`; las correcciones quedan en bitácora; los crudos se conservan con SHA-256 |
| Rendimiento | Carga de ~4.100 registros y cualquier filtro en menos de 1 segundo; los datos se cargan en memoria al iniciar |
| Mantenibilidad | Código en paquetes por responsabilidad (modelo, datos, servicio, reporte, vista); los gráficos detrás de una interfaz para poder cambiar de librería |
| Seguridad | Edición e importación solo con login; contraseñas guardadas como hash (SHA-256 con sal) y no en texto plano |
| Portabilidad | Java 8 o superior, sin base de datos ni instalación; se ejecuta con NetBeans o con `java -jar`; guía de ejecución en el README |
| Reproducibilidad | Los indicadores se recalculan siempre desde los CSV con las fórmulas de la sección 5; hay pruebas con ejemplos calculados a mano |

## 7. Casos de uso principales

| Id | Caso de uso | Actor | Resumen |
|---|---|---|---|
| CU-01 | Consultar municipio | Consultor | Elige municipio y años; ve tabla, tarjetas y gráfico de líneas |
| CU-02 | Comparar municipios | Consultor | Marca varios municipios y un año; ve barras y tabla con ranking y participación |
| CU-03 | Ver detalle de un resultado | Consultor | Desde un indicador abre los registros y fuentes que lo sustentan |
| CU-04 | Ver datos faltantes | Consultor | Revisa el panel de cobertura |
| CU-05 | Generar reporte | Consultor | Elige alcance, genera HTML/CSV |
| CU-06 | Iniciar sesión | Administrador | Se autentica para habilitar la edición |
| CU-07 | Importar datos | Administrador | Carga un CSV del SUI; el sistema valida y muestra el resultado antes de guardar |
| CU-08 | Corregir un dato | Administrador | Edita un valor indicando el motivo; se guarda en bitácora |

## 8. Restricciones, supuestos y decisiones pendientes

- **Fuente:** solo SUI. Los datos son los descargados el 26-nov-2026 (Total Facturado) y el 28-nov-2026 (Consumo); el SUI puede modificar cifras por reversiones.
- **Pendiente 1 – clase de uso:** Oficial, Otros o ambas como aproximación al alumbrado público. Se deja configurable en pantalla y no cambia el diseño.
- **Decisión 2 – gráficos (cerrada):** el docente confirmó que se puede usar **JFreeChart**. Se usa la versión 1.0.19 (con JCommon 1.0.23, incluidas en `lib/`) y queda aislada en `GeneradorGraficoJFreeChart`; el resto del sistema depende de la interfaz `GeneradorGrafico`.
- **Supuesto:** unidades COP y kWh (inferidas; ver limitación 5 del diccionario).
- **Supuesto:** el alcance de datos son los 9 municipios del grupo; los crudos conservan todo Bolívar por si se amplía.

## 9. Trazabilidad requisito → componente (implementado)

| Requisito | Paquete / clase responsable |
|---|---|
| RF-01, 02, 03 | `servicio.ServicioConsulta`, `vista.PanelMunicipios`, `vista.ModeloTablaRegistros` |
| RF-04, I-1…I-8 | `servicio.ServicioIndicadores`, `servicio.ValorMunicipal`, `servicio.ResultadoIndicador`, `vista.PanelIndicadores`, `vista.PanelInicio` |
| RF-05, 06 | `vista.PanelGraficos`, `grafico.GeneradorGrafico` / `GeneradorGraficoJFreeChart` |
| RF-07, 12 | `vista.DialogoDetalle`, `modelo.Fuente` |
| RF-08, 09 | `datos.ImportadorSui`, `datos.ValidadorDatos`, `datos.BitacoraCambios`, `servicio.ServicioGestionDatos`, `servicio.ServicioAutenticacion`, `vista.PanelConfiguracion`, `vista.DialogoLogin` |
| RF-10 | paquete `reporte`: `GeneradorReporte`, `ReporteBase`, `ReporteHtml`, `ReporteCsv`, `SolicitudReporte` |
| RF-11 | `servicio.ServicioCobertura`, `modelo.Cobertura`, `vista.PanelInicio` |
| Arranque | `app.Principal` (clase principal con `main`) y `servicio.ContextoAplicacion` |
