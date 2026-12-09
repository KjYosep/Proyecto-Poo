/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.datos;

import alumbrado.excepcion.ArchivoDatosException;
import alumbrado.modelo.ClaseUso;
import alumbrado.modelo.Concepto;
import alumbrado.modelo.Constantes;
import alumbrado.modelo.Fuente;
import alumbrado.modelo.Municipio;
import alumbrado.modelo.Registro;
import alumbrado.modelo.TipoDato;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Lee un CSV crudo del reporte "Consolidado Energía por Empresa, Departamento y Municipio" del SUI. */
public class ImportadorSui {

    private static final String URL_REPORTE = "http://sui.superservicios.gov.co/Reportes-del-sector/Energia/"
            + "Reportes-comerciales/Consolidado-Energia-por-Empresa-Departamento-y-Municipio";
    private static final String[] CATEGORIAS = {"Estrato 1", "Estrato 2", "Estrato 3", "Estrato 4", "Estrato 5",
        "Estrato 6", "Total Residencial", "Industrial", "Comercial", "Oficial", "Otros", "Total No Residencial"};

    private final RepositorioDatos repositorio;
    private final ValidadorDatos validador = new ValidadorDatos();

    public ImportadorSui(RepositorioDatos repositorio) {
        this.repositorio = repositorio;
    }

    public static String normalizar(String texto) {
        String t = java.text.Normalizer.normalize(texto.trim(), java.text.Normalizer.Form.NFD);
        return t.replaceAll("\\p{InCombiningDiacriticalMarks}+", "").toUpperCase();
    }

    /** Analiza el archivo SIN modificar el repositorio. El resultado dice si es valido. */
    public ResultadoImportacion analizar(File archivo, String fechaConsulta) {
        ResultadoImportacion res = new ResultadoImportacion();
        res.setArchivoOrigen(archivo);
        List<String[]> filas;
        try {
            filas = CsvUtil.leer(archivo, Charset.forName("windows-1252"));
        } catch (ArchivoDatosException e) {
            res.getErrores().add(e.getMessage());
            return res;
        }
        if (filas.isEmpty() || filas.get(0).length != 4 + CATEGORIAS.length || !"Departamento".equals(filas.get(0)[0].trim())
                || !"Empresa".equals(filas.get(0)[2].trim())) {
            res.getErrores().add("La cabecera no corresponde al reporte esperado (Departamento, Municipio, Empresa, "
                    + "Variable Calculada y 12 categorías de uso).");
            return res;
        }
        for (int i = 0; i < CATEGORIAS.length; i++) {
            if (!CATEGORIAS[i].equals(filas.get(0)[4 + i].trim())) {
                res.getErrores().add("Columna " + (5 + i) + " inesperada: '" + filas.get(0)[4 + i] + "' (se esperaba '"
                        + CATEGORIAS[i] + "')");
            }
        }
        if (!res.getErrores().isEmpty()) {
            return res;
        }

        List<String[]> datos = new java.util.ArrayList<String[]>();
        Map<String, String> meta = new HashMap<String, String>();
        for (int i = 1; i < filas.size(); i++) {
            String[] f = filas.get(i);
            if (f.length == 2 && !f[0].trim().isEmpty()) {
                meta.put(normalizar(f[0]), f[1].trim());
            } else if (f.length == 4 + CATEGORIAS.length && !f[0].trim().isEmpty()) {
                datos.add(f);
            }
        }
        res.setFilasLeidas(datos.size());

        int anio;
        try {
            anio = Integer.parseInt(meta.get("ANO"));
        } catch (RuntimeException e) {
            res.getErrores().add("No se encontro el año del reporte (linea 'Año') al final del archivo.");
            return res;
        }
        if (anio < Constantes.ANIO_MIN || anio > Constantes.ANIO_MAX) {
            res.getErrores().add("Año fuera del rango " + Constantes.ANIO_MIN + "-" + Constantes.ANIO_MAX + ": " + anio);
        }
        if (!"25".equals(meta.get("PERIODO")) || !"TOTAL".equals(normalizar(String.valueOf(meta.get("UBICACION"))))) {
            res.getErrores().add("El reporte debe ser Anual (período 25) y Ubicación Total.");
        }
        String reporte = String.valueOf(meta.get("REPORTE A CONSULTAR")).replace(" ", "");
        Concepto concepto;
        String prefijo;
        if ("TotalFacturado".equalsIgnoreCase(reporte)) {
            concepto = Concepto.TOTAL_FACTURADO;
            prefijo = "SUI-TF-";
        } else if ("Consumo".equalsIgnoreCase(reporte)) {
            concepto = Concepto.CONSUMO;
            prefijo = "SUI-CO-";
        } else {
            res.getErrores().add("Reporte a consultar no soportado: " + meta.get("REPORTE A CONSULTAR"));
            return res;
        }
        String idFuente = prefijo + anio;
        if (repositorio.getFuentes().containsKey(idFuente)) {
            res.getErrores().add("La fuente " + idFuente + " ya está cargada (duplicado). Para reemplazarla, "
                    + "corrija registros individuales desde Configuración.");
        }
        if (fechaConsulta == null || !fechaConsulta.matches("\\d{4}-\\d{2}-\\d{2}")) {
            res.getErrores().add("La fecha de consulta debe tener formato AAAA-MM-DD.");
        }
        if (!res.getErrores().isEmpty()) {
            return res;
        }

        Map<String, Municipio> porNombre = new HashMap<String, Municipio>();
        Set<String> codigos = new HashSet<String>();
        for (Municipio m : repositorio.getMunicipios()) {
            porNombre.put(normalizar(m.getNombreEnSui()), m);
            codigos.add(m.getCodigoDane());
        }
        Set<String> vistos = new HashSet<String>();
        int id = repositorio.siguienteIdRegistro();
        for (String[] f : datos) {
            Municipio m = porNombre.get(normalizar(f[1]));
            if (m == null) {
                continue;
            }
            res.setFilasDelGrupo(res.getFilasDelGrupo() + 1);
            for (int c = 0; c < CATEGORIAS.length; c++) {
                String v = f[4 + c].trim();
                Double valor = null;
                if (!"ND".equals(v)) {
                    try {
                        valor = Double.valueOf(v);
                    } catch (NumberFormatException e) {
                        res.getErrores().add("Valor no numérico '" + v + "' (" + m.getNombre() + ", " + f[2].trim()
                                + ", " + CATEGORIAS[c] + ")");
                        continue;
                    }
                }
                Registro r = new Registro(id, m.getCodigoDane(), anio, f[2].trim(), concepto,
                        ClaseUso.desdeEtiqueta(CATEGORIAS[c]), valor, idFuente, TipoDato.OBSERVADO);
                if (!vistos.add(r.clave())) {
                    res.getAdvertencias().add("Fila duplicada descartada: " + r.clave());
                    continue;
                }
                List<String> errs = validador.validar(r, codigos);
                if (!errs.isEmpty()) {
                    res.getErrores().addAll(errs);
                    continue;
                }
                res.getRegistros().add(r);
                id++;
            }
        }
        for (Municipio m : repositorio.getMunicipios()) {
            boolean esta = false;
            for (Registro r : res.getRegistros()) {
                if (r.getCodigoDane().equals(m.getCodigoDane())) {
                    esta = true;
                    break;
                }
            }
            if (!esta) {
                res.getAdvertencias().add(m.getNombre() + " no aparece en este archivo (SIN_REGISTRO_EN_FUENTE).");
            }
        }
        String sha;
        try {
            sha = sha256(archivo);
        } catch (Exception e) {
            res.getErrores().add("No se pudo calcular el SHA-256: " + e.getMessage());
            return res;
        }
        String[] fila = {idFuente, "Consolidado Energía por Empresa, Departamento y Municipio", URL_REPORTE,
            "Superintendencia de Servicios Publicos Domiciliarios (SUI)", String.valueOf(anio), "25", "Anual", "Total",
            "BOLIVAR", concepto.getEtiqueta(), "", fechaConsulta, "SI", "Importación desde la aplicacion",
            archivo.getName(), archivo.getName(), sha, String.valueOf(datos.size())};
        res.setFuente(new Fuente(fila));
        return res;
    }

    public static String sha256(File archivo) throws IOException, NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        try (FileInputStream in = new FileInputStream(archivo)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                md.update(buf, 0, n);
            }
        }
        StringBuilder sb = new StringBuilder();
        for (byte b : md.digest()) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
