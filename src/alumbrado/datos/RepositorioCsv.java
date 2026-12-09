/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.datos;

import alumbrado.excepcion.ArchivoDatosException;
import alumbrado.modelo.ClaseUso;
import alumbrado.modelo.Cobertura;
import alumbrado.modelo.Concepto;
import alumbrado.modelo.Constantes;
import alumbrado.modelo.Fuente;
import alumbrado.modelo.Municipio;
import alumbrado.modelo.Registro;
import alumbrado.modelo.TipoDato;
import java.io.File;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RepositorioCsv implements RepositorioDatos {

    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final String[] CABECERA_MUNICIPIO = {"codigo_dane", "nombre", "departamento", "nombre_en_sui", "origen_codigo"};
    private static final String[] CABECERA_REGISTRO = {"id_registro", "codigo_dane", "anio", "empresa", "concepto",
        "categoria", "valor", "estado", "unidad", "id_fuente", "tipo_dato"};
    private static final String[] CABECERA_COBERTURA = {"codigo_dane", "anio", "concepto", "filas_empresa",
        "valores_disponibles", "estado_cobertura"};

    private final File carpeta;
    private final List<Municipio> municipios = new ArrayList<Municipio>();
    private final List<Registro> registros = new ArrayList<Registro>();
    private final Map<String, Fuente> fuentes = new LinkedHashMap<String, Fuente>();
    private final Map<Integer, Registro> porId = new HashMap<Integer, Registro>();
    private int maxId = 0;

    public RepositorioCsv(File carpeta) throws ArchivoDatosException {
        this.carpeta = carpeta;
        cargarMunicipios();
        cargarFuentes();
        cargarRegistros();
    }

    private void cargarMunicipios() throws ArchivoDatosException {
        List<String[]> filas = CsvUtil.leer(new File(carpeta, "municipio.csv"), UTF8);
        for (int i = 1; i < filas.size(); i++) {
            String[] f = filas.get(i);
            municipios.add(new Municipio(f[0], f[1], f[2], f[3], f.length > 4 ? f[4] : ""));
        }
    }

    private void cargarFuentes() throws ArchivoDatosException {
        List<String[]> filas = CsvUtil.leer(new File(carpeta, "fuente.csv"), UTF8);
        for (int i = 1; i < filas.size(); i++) {
            try {
                Fuente f = new Fuente(filas.get(i));
                fuentes.put(f.getIdFuente(), f);
            } catch (IllegalArgumentException e) {
                throw new ArchivoDatosException("fuente.csv, linea " + (i + 1) + ": " + e.getMessage(), e);
            }
        }
    }

    private void cargarRegistros() throws ArchivoDatosException {
        List<String[]> filas = CsvUtil.leer(new File(carpeta, "registro.csv"), UTF8);
        for (int i = 1; i < filas.size(); i++) {
            String[] f = filas.get(i);
            try {
                Double valor = f[6].trim().isEmpty() ? null : Double.valueOf(f[6]);
                Registro r = new Registro(Integer.parseInt(f[0]), f[1], Integer.parseInt(f[2]), f[3],
                        Concepto.desdeEtiqueta(f[4]), ClaseUso.desdeEtiqueta(f[5]), valor, f[9], TipoDato.valueOf(f[10]));
                registros.add(r);
                porId.put(r.getIdRegistro(), r);
                maxId = Math.max(maxId, r.getIdRegistro());
            } catch (RuntimeException e) {
                throw new ArchivoDatosException("registro.csv, linea " + (i + 1) + ": " + e.getMessage(), e);
            }
        }
    }

    @Override
    public List<Municipio> getMunicipios() {
        return municipios;
    }

    @Override
    public List<Registro> getRegistros() {
        return registros;
    }

    @Override
    public Map<String, Fuente> getFuentes() {
        return fuentes;
    }

    @Override
    public Registro buscarRegistro(int idRegistro) {
        return porId.get(Integer.valueOf(idRegistro));
    }

    @Override
    public int siguienteIdRegistro() {
        return maxId + 1;
    }

    @Override
    public void agregarFuente(Fuente fuente) {
        fuentes.put(fuente.getIdFuente(), fuente);
    }

    @Override
    public void agregarRegistros(List<Registro> nuevos) {
        for (Registro r : nuevos) {
            registros.add(r);
            porId.put(r.getIdRegistro(), r);
            maxId = Math.max(maxId, r.getIdRegistro());
        }
    }

    @Override
    public List<Cobertura> getCobertura() {
        Map<String, Set<String>> empresas = new HashMap<String, Set<String>>();
        Map<String, Integer> valores = new HashMap<String, Integer>();
        for (Registro r : registros) {
            String k = r.getCodigoDane() + "|" + r.getAnio() + "|" + r.getConcepto();
            if (!empresas.containsKey(k)) {
                empresas.put(k, new HashSet<String>());
                valores.put(k, Integer.valueOf(0));
            }
            empresas.get(k).add(r.getEmpresa());
            if (r.tieneValor()) {
                valores.put(k, Integer.valueOf(valores.get(k).intValue() + 1));
            }
        }
        List<Cobertura> lista = new ArrayList<Cobertura>();
        for (Municipio m : municipios) {
            for (int anio = Constantes.ANIO_MIN; anio <= Constantes.ANIO_MAX; anio++) {
                for (Concepto c : Concepto.values()) {
                    String k = m.getCodigoDane() + "|" + anio + "|" + c;
                    int filas = empresas.containsKey(k) ? empresas.get(k).size() : 0;
                    int vals = valores.containsKey(k) ? valores.get(k).intValue() : 0;
                    lista.add(new Cobertura(m.getCodigoDane(), anio, c, filas, vals));
                }
            }
        }
        return lista;
    }

    @Override
    public void guardar() throws ArchivoDatosException {
        List<String[]> filasReg = new ArrayList<String[]>();
        for (Registro r : registros) {
            filasReg.add(new String[] {String.valueOf(r.getIdRegistro()), r.getCodigoDane(), String.valueOf(r.getAnio()),
                r.getEmpresa(), r.getConcepto().getEtiqueta(), r.getClaseUso().getEtiqueta(), r.getValorTexto(),
                r.getEstado().name(), r.getUnidad(), r.getIdFuente(), r.getTipoDato().name()});
        }
        CsvUtil.escribir(new File(carpeta, "registro.csv"), CABECERA_REGISTRO, filasReg, false);

        List<String[]> filasFuente = new ArrayList<String[]>();
        for (Fuente f : fuentes.values()) {
            filasFuente.add(f.aFila());
        }
        CsvUtil.escribir(new File(carpeta, "fuente.csv"), Fuente.CABECERA, filasFuente, false);

        List<String[]> filasCob = new ArrayList<String[]>();
        for (Cobertura c : getCobertura()) {
            filasCob.add(new String[] {c.getCodigoDane(), String.valueOf(c.getAnio()), c.getConcepto().getEtiqueta(),
                String.valueOf(c.getFilasEmpresa()), String.valueOf(c.getValoresDisponibles()), c.getEstado().name()});
        }
        CsvUtil.escribir(new File(carpeta, "cobertura.csv"), CABECERA_COBERTURA, filasCob, false);
    }
}
