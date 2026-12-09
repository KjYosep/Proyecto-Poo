# Inventario de fuentes y diccionario de datos

**Proyecto final POO – Sistema de información del alumbrado público, Bolívar 2015–2025**
Autores: Karol Josep Garcia Martinez – 6902510012 · Jose Monterrosa – 6902510006
Grupo 5 · Municipios: Magdalena Medio y Circundantes (Córdoba, Zambrano, Arenal, Cantagallo, Morales, San Pablo, Santa Rosa del Sur, Simití, Norosí)

---

## 1. Inventario de fuentes

| Campo | Valor |
|---|---|
| Fuente | Sistema Único de Información (SUI) – portal de reportes del sector Energía |
| Dirección | https://sui.superservicios.gov.co/Reportes-del-Sector/Energia |
| Reporte usado | *Energía / Comercial / Consolidado Energía por Empresa, Departamento y Municipio* (Reportes comerciales) |
| Entidad responsable | Superintendencia de Servicios Públicos Domiciliarios (Superservicios) |
| Período disponible en el portal | Desde 2003 hasta 2026 (el menú de año). **Usamos 2015–2025**; 2026 se excluye por estar incompleto |
| Cobertura geográfica | Todos los departamentos; filtrado a **Bolívar** y luego a los 9 municipios del grupo |
| Filtros aplicados | Año = cada año 2015–2025 · Período = Anual (código 25) · Ubicación = Total · Departamento = Bolívar · Municipio y Empresa = sin escogencia |
| Variables consultadas | **Total Facturado** y **Consumo** (opción "Reporte a Consultar") |
| Fecha de consulta | Total Facturado: 26-nov-2026 · Consumo: 28-nov-2026 |
| Procedimiento | Descarga manual con el botón **CSV** del portal, un archivo por año y variable (22 archivos). No hay automatización |
| Copia de los datos | `datos/crudo/` – copia byte a byte de los 22 archivos. En `datos/depurado/fuente.csv` va el SHA-256 de cada uno |

**Reportes del SUI revisados y descartados**

| Reporte | Motivo |
|---|---|
| Consolidado Energía | Solo filtra por empresa, no tiene departamento ni municipio |
| Facturación y Recaudo | Solo año (hasta 2008), semestre y empresa; sin municipio |
| Botón BASE del reporte de municipio | Devolvió un XML que el navegador no pudo leer (carácter `&` sin escapar); no se usó |

Ningún reporte de la lista de Reportes comerciales de Energía trae una columna llamada "alumbrado público" (ver limitación 1).

---

## 2. Variables del archivo original (SUI)

Cada archivo crudo tiene una fila por **municipio + empresa comercializadora**, con estas columnas:

| Columna | Descripción |
|---|---|
| Departamento, Municipio, Empresa | Nombres tal como los publica el SUI (en mayúsculas, sin tildes en municipio) |
| Variable Calculada | Texto fijo del reporte ("Total Facturado Empresa Departamento y Municipio" o "Consumos Empresa Departamento y Municipio") |
| Estrato 1 … Estrato 6 | Valor por estrato residencial |
| Total Residencial | Total de usuarios residenciales |
| Industrial, Comercial, Oficial, Otros | Valor por clase de uso no residencial |
| Total No Residencial | Total de usuarios no residenciales |

Al final de cada archivo hay líneas de metadatos (Año, Período, Ubicación, Departamento, Reporte a Consultar) que el lector del CSV debe saltar. Codificación del archivo: **Windows-1252**.

**Valores:** `ND` = no disponible en la fuente. Un `0` es un cero reportado.
**Unidades (inferidas, ver limitación 5):** Total Facturado en pesos colombianos (COP); Consumo en kWh.

---

## 3. Base de datos en CSV (carpeta `datos/depurado/`, UTF-8)

### 3.1 `municipio.csv`
| Campo | Tipo | Descripción |
|---|---|---|
| codigo_dane | texto (5) | Código DIVIPOLA del municipio (13xxx) |
| nombre | texto | Nombre oficial con tildes |
| departamento | texto | Bolívar |
| nombre_en_sui | texto | Nombre como aparece en los archivos del SUI (llave para leer los crudos) |
| origen_codigo | texto | Los códigos DANE los agregamos nosotros; **verificar en DIVIPOLA** |

### 3.2 `fuente.csv` (una fila por archivo, 22 filas)
id_fuente (`SUI-TF-2015`, `SUI-CO-2015`…), reporte_sui, url_reporte, entidad, anio, periodo_codigo, periodo, ubicacion, departamento_filtro, reporte_consultado, variable_sui, fecha_consulta, fecha_confirmada (SI cuando el equipo confirmó la fecha), procedimiento, archivo_original (nombre con que se recibió), archivo_crudo (nombre corregido), sha256, filas_bolivar.

### 3.3 `registro.csv` (una fila por municipio + año + empresa + concepto + categoría; 4.128 filas)
| Campo | Descripción |
|---|---|
| id_registro | Número consecutivo |
| codigo_dane | Llave hacia `municipio.csv` |
| anio | 2015–2025 |
| empresa | Comercializador, tal como lo publica el SUI |
| concepto | `Total Facturado` o `Consumo` |
| categoria | Estrato 1–6, Total Residencial, Industrial, Comercial, Oficial, Otros, Total No Residencial |
| valor | Número tal cual lo reporta el SUI. **Vacío si es ND** |
| estado | `VALOR`, `CERO` o `ND` |
| unidad | `COP` o `kWh` |
| id_fuente | Llave hacia `fuente.csv` |
| tipo_dato | `OBSERVADO` (viene de la fuente). Los valores calculados por el sistema se marcarían `CALCULADO` y los que corrige el administrador pasan a `CORREGIDO` (con registro en la bitácora) |

### 3.4 `cobertura.csv` (municipio × año × concepto; 198 filas)
codigo_dane, anio, concepto, filas_empresa, valores_disponibles, estado_cobertura:
`CON_DATOS` · `SOLO_ND` (hay fila pero todo es ND) · `SIN_REGISTRO_EN_FUENTE` (el municipio no aparece en el archivo de ese año).

---

## 4. Reglas de datos

1. **Cero ≠ ND ≠ sin registro.** Un cero reportado es `CERO`; una celda ND es `ND`; un municipio ausente del archivo es `SIN_REGISTRO_EN_FUENTE`. Nunca se interpreta la ausencia como ausencia de gasto.
2. **No se inventan ni se rellenan valores.** Los datos se guardan como los publica el SUI.
3. **Varias empresas por municipio:** un municipio puede tener varias filas por año. Para el total municipal se suman solo los valores disponibles y se informa cuántas empresas aportaron.
4. **Trazabilidad:** todo registro apunta a su archivo (`id_fuente`) y cada archivo tiene su huella SHA-256.
5. **Reversiones:** el SUI advierte que la información puede modificarse por reversiones autorizadas; por eso se guarda la fecha de consulta y copia de los datos.

---

## 5. Resultado de la carga y validación

- 22 archivos (11 años × 2 variables), todos con metadatos coherentes: Anual, Total, Bolívar.
- 4.128 registros: 2.267 `VALOR`, 11 `CERO`, 1.850 `ND`. Cero duplicados, cero valores no numéricos.
- Cobertura: 196 de 198 combinaciones municipio-año-variable con datos. Las 2 faltantes son **Norosí 2015** (Total Facturado y Consumo).
- **Validación independiente:** se releyeron los 22 archivos crudos con otro procedimiento y se compararon suma de valores, número de valores, número de ND y número de filas contra `registro.csv`: coinciden en los 22.

---

## 6. Limitaciones identificadas

1. **El reporte no separa el alumbrado público.** Las clases de uso son Estratos 1–6, Industrial, Comercial, Oficial y Otros. El alumbrado público podría estar dentro de **Oficial** u **Otros**, pero no lo sabemos. Los resultados deben presentarse como *valor facturado y consumo de energía* por clase de uso, no como gasto total del alumbrado público. **Decisión pendiente del equipo** sobre cuál clase usar como aproximación y cómo declararlo.
2. **Total Facturado vs. sus partes.** En las 138 filas con residencial, el *Total Residencial* facturado **nunca** coincide con la suma de los estratos, y en 139 de 165 filas el *Total No Residencial* tampoco coincide con la suma de sus clases. En **Consumo** sí coinciden en todas las filas. Es sistemático, así que parece una diferencia de definición (por ejemplo, subsidios o contribuciones), pero es solo una hipótesis. Por eso no se calculan totales mezclando columnas "Total": se usan las columnas por clase.
3. **Norosí 2015** no aparece en la fuente. Se documenta como sin registro; no se completa.
4. **Códigos DANE** agregados por el equipo; verificar en DIVIPOLA.
5. **Unidades inferidas.** El archivo no trae la unidad. Se asumió COP y kWh por la definición del reporte. Apoyo: el precio implícito de la clase Oficial (facturado / consumo) está casi siempre entre 360 y 1.130 COP/kWh y sube con los años, lo que es coherente con tarifas de energía. Falta confirmarlo en la ficha técnica del SUI.
6. **Valores atípicos.** Córdoba en la clase Oficial tiene precio implícito de 2.744 COP/kWh (2017), 2.084 (2020) y 1.322 (2016), muy por encima del resto de municipios. Se conservan y se marcan como atípicos en el análisis.
7. **Cambios de comercializador.** Los municipios cambian de empresa entre años (por ejemplo, Electricaribe, ESSA, CENS), lo que puede mover valores sin que cambie el consumo real.
8. **Dos fechas de consulta.** Total Facturado se descargó el 26-nov-2026 y Consumo el 28-nov-2026. Como el SUI puede modificar la información por reversiones, ambas fechas se registran por separado. Los archivos de Consumo se descargaron con un nombre que decía 26-nov por error; el nombre se corrigió a 28-nov en `datos/crudo/` (el nombre original queda en `fuente.csv`, columna `archivo_original`).

## 7. Archivos que crea la aplicación

| Archivo | Contenido |
|---|---|
| `datos/depurado/usuario.csv` | usuario, nombre_completo, rol, sal, hash (SHA-256 de sal + contraseña). Se crea la primera vez con el administrador `admin`; la contraseña inicial está en el README y debe cambiarse editando el archivo con un nuevo hash |
| `datos/depurado/bitacora_cambios.csv` | fecha_hora, usuario, id_registro, valor_anterior, valor_nuevo, motivo (importaciones y correcciones) |
