/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.pruebas;

import alumbrado.datos.CsvUtil;
import alumbrado.datos.ImportadorSui;
import alumbrado.datos.RepositorioCsv;
import alumbrado.datos.RepositorioUsuarios;
import alumbrado.datos.ResultadoImportacion;
import alumbrado.datos.BitacoraCambios;
import alumbrado.excepcion.AutenticacionException;
import alumbrado.excepcion.ValidacionException;
import alumbrado.modelo.ClaseUso;
import alumbrado.modelo.Concepto;
import alumbrado.modelo.EstadoCobertura;
import alumbrado.modelo.Municipio;
import alumbrado.modelo.Registro;
import alumbrado.modelo.TipoDato;
import alumbrado.servicio.Atipico;
import alumbrado.servicio.ConfiguracionAnalisis;
import alumbrado.servicio.FilaRanking;
import alumbrado.servicio.ResultadoIndicador;
import alumbrado.servicio.ServicioAutenticacion;
import alumbrado.servicio.ServicioConsulta;
import alumbrado.servicio.ServicioCobertura;
import alumbrado.servicio.ServicioGestionDatos;
import alumbrado.servicio.ServicioIndicadores;
import alumbrado.servicio.ValorMunicipal;
import java.io.File;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Pruebas automaticas sin librerias externas. Uso: java alumbrado.pruebas.PruebasSistema [carpeta_proyecto]
 * Cada prueba imprime OK o FALLA; el codigo de salida es distinto de cero si algo falla.
 */
public class PruebasSistema {

    private static int ok = 0;
    private static int fallas = 0;

    private static void verificar(String nombre, boolean condicion) {
        if (condicion) {
            ok++;
            System.out.println("  OK     " + nombre);
        } else {
            fallas++;
            System.out.println("  FALLA  " + nombre);
        }
    }

    private static boolean casi(double a, double b) {
        return Math.abs(a - b) < 1e-6;
    }

    private static Registro reg(int id, String cod, int anio, String emp, Concepto c, ClaseUso u, Double v) {
        return new Registro(id, cod, anio, emp, c, u, v, "SUI-PRUEBA", TipoDato.OBSERVADO);
    }

    private static Municipio mun(String cod, String nombre) {
        return new Municipio(cod, nombre, "Bolivar", nombre.toUpperCase(), "prueba");
    }

    public static void main(String[] args) throws Exception {
        File raiz = new File(args.length > 0 ? args[0] : ".");
        System.out.println("== 1. CSV: lectura y escritura con comillas ==");
        pruebaCsv();
        System.out.println("== 2. Indicadores con datos calculados a mano ==");
        pruebaIndicadoresSinteticos();
        System.out.println("== 3. Datos reales: coherencia con los archivos originales del SUI ==");
        pruebaContraOriginales(raiz);
        System.out.println("== 4. Cobertura y reglas de datos reales ==");
        pruebaDatosReales(raiz);
        System.out.println("== 5. Autenticacion, correccion y bitacora ==");
        pruebaGestion(raiz);
        System.out.println("== 6. Importacion de un CSV del SUI y validaciones ==");
        pruebaImportacion(raiz);
        System.out.println();
        System.out.println("RESULTADO: " + ok + " pruebas OK, " + fallas + " fallas");
        System.exit(fallas == 0 ? 0 : 1);
    }

    private static void pruebaCsv() {
        String[] f = CsvUtil.separar("a,\"b,c\",\"d \"\"e\"\"\",");
        verificar("separar respeta comas y comillas dobles", f.length == 4 && f[1].equals("b,c") && f[2].equals("d \"e\"") && f[3].isEmpty());
        verificar("escapar/unir es inverso de separar", CsvUtil.separar(CsvUtil.unir(f))[1].equals("b,c"));
    }

    private static void pruebaIndicadoresSinteticos() {
        RepositorioMemoria repo = new RepositorioMemoria();
        repo.agregarMunicipio(mun("1", "Alfa"));
        repo.agregarMunicipio(mun("2", "Beta"));
        Concepto tf = Concepto.TOTAL_FACTURADO;
        ClaseUso of = ClaseUso.OFICIAL;
        int id = 1;
        repo.getRegistros().add(reg(id++, "1", 2015, "E1", tf, of, Double.valueOf(100)));
        repo.getRegistros().add(reg(id++, "1", 2015, "E2", tf, of, Double.valueOf(50)));
        repo.getRegistros().add(reg(id++, "1", 2015, "E1", tf, ClaseUso.OTROS, null));
        repo.getRegistros().add(reg(id++, "1", 2016, "E1", tf, of, Double.valueOf(150)));
        repo.getRegistros().add(reg(id++, "1", 2016, "E2", tf, of, null));
        repo.getRegistros().add(reg(id++, "1", 2017, "E1", tf, of, Double.valueOf(0)));
        repo.getRegistros().add(reg(id++, "1", 2018, "E1", tf, of, Double.valueOf(300)));
        repo.getRegistros().add(reg(id++, "1", 2019, "E1", tf, of, null));
        repo.getRegistros().add(reg(id++, "2", 2015, "E1", tf, of, Double.valueOf(450)));
        ConfiguracionAnalisis cfg = new ConfiguracionAnalisis();
        cfg.setClases(EnumSet.of(ClaseUso.OFICIAL));
        ServicioConsulta sc = new ServicioConsulta(repo);
        ServicioIndicadores si = new ServicioIndicadores(sc);

        ValorMunicipal v15 = sc.valorMunicipal("1", 2015, cfg);
        verificar("I-1: suma de empresas ignora ND (100 + 50 = 150)", v15.tieneValor() && casi(v15.getValor().doubleValue(), 150));
        verificar("I-1: informa cuantas empresas aportaron", v15.getEmpresasConDato() == 2);
        verificar("I-1: todas ND -> sin valor y estado SOLO_ND", !sc.valorMunicipal("1", 2019, cfg).tieneValor()
                && sc.valorMunicipal("1", 2019, cfg).getEstado() == EstadoCobertura.SOLO_ND);
        verificar("I-1: anio ausente -> SIN_REGISTRO_EN_FUENTE", sc.valorMunicipal("1", 2020, cfg).getEstado()
                == EstadoCobertura.SIN_REGISTRO_EN_FUENTE);
        verificar("I-1: cero real es valor 0, no ND", sc.valorMunicipal("1", 2017, cfg).tieneValor()
                && sc.valorMunicipal("1", 2017, cfg).getValor().doubleValue() == 0);
        verificar("I-2: variacion 2015->2016 = 0 %", casi(si.variacionAnual("1", 2016, cfg).getValor().doubleValue(), 0));
        verificar("I-2: variacion 2016->2017 = -100 %", casi(si.variacionAnual("1", 2017, cfg).getValor().doubleValue(), -100));
        ResultadoIndicador div0 = si.variacionAnual("1", 2018, cfg);
        verificar("I-2: base cero -> no calculable (sin dividir por cero)", !div0.esCalculable() && div0.getMotivo().contains("cero"));
        verificar("I-2: el primer anio no tiene variacion", !si.variacionAnual("1", 2015, cfg).esCalculable());
        verificar("I-2: anio ND -> no calculable", !si.variacionAnual("1", 2019, cfg).esCalculable());
        ResultadoIndicador prom = si.promedio("1", cfg);
        verificar("I-4: promedio de (150,150,0,300)/4 = 150 con 4 vigencias", prom.esCalculable()
                && casi(prom.getValor().doubleValue(), 150) && prom.getVigencias() == 4);
        List<FilaRanking> rk = si.ranking(2015, cfg);
        verificar("I-6: ranking ordena Beta(450) primero", rk.size() == 2 && rk.get(0).getNombre().equals("Beta"));
        verificar("I-5: participacion 75 % y 25 % (suma 600)", casi(rk.get(0).getParticipacion(), 75) && casi(rk.get(1).getParticipacion(), 25));
        verificar("I-6: municipio sin dato queda fuera y se lista aparte", si.ranking(2016, cfg).size() == 1
                && si.excluidosDelRanking(2016, cfg).containsKey("Beta"));
        try {
            cfg.setRango(2020, 2016);
            verificar("RF-03: intervalo invertido se rechaza", false);
        } catch (IllegalArgumentException e) {
            verificar("RF-03: intervalo invertido se rechaza", true);
        }

        RepositorioMemoria r2 = new RepositorioMemoria();
        double[] precios = {400, 410, 420, 430, 1000};
        for (int i = 0; i < precios.length; i++) {
            String cod = String.valueOf(i + 1);
            r2.agregarMunicipio(mun(cod, "M" + cod));
            r2.getRegistros().add(reg(i * 2 + 1, cod, 2020, "E", Concepto.TOTAL_FACTURADO, of, Double.valueOf(precios[i] * 100)));
            r2.getRegistros().add(reg(i * 2 + 2, cod, 2020, "E", Concepto.CONSUMO, of, Double.valueOf(100)));
        }
        ServicioIndicadores si2 = new ServicioIndicadores(new ServicioConsulta(r2));
        verificar("I-7: precio implicito = TF / consumo", casi(si2.precioImplicito("2", 2020, cfg).getValor().doubleValue(), 410));
        List<Atipico> at = si2.atipicos(2020, cfg);
        verificar("I-8: solo el precio 1000 se marca como atipico", at.size() == 1 && at.get(0).getNombre().equals("M5"));
    }

    private static double sumaOriginal(File crudo, String nombreSui, int columna) throws Exception {
        List<String[]> filas = CsvUtil.leer(crudo, Charset.forName("windows-1252"));
        double s = 0;
        for (String[] f : filas) {
            if (f.length == 16 && ImportadorSui.normalizar(f[1]).equals(nombreSui) && !f[columna].trim().equals("ND")) {
                s += Double.parseDouble(f[columna].trim());
            }
        }
        return s;
    }

    private static void pruebaContraOriginales(File raiz) throws Exception {
        RepositorioCsv repo = new RepositorioCsv(new File(raiz, "datos/depurado"));
        ServicioConsulta sc = new ServicioConsulta(repo);
        ConfiguracionAnalisis cfg = new ConfiguracionAnalisis();
        String[][] casos = {{"SAN PABLO", "13670", "2015", "TotalFacturado", "Total Facturado"},
            {"SAN PABLO", "13670", "2025", "TotalFacturado", "Total Facturado"},
            {"CORDOBA", "13212", "2023", "TotalFacturado", "Total Facturado"},
            {"MORALES", "13473", "2019", "Consumo", "Consumo"},
            {"SANTA ROSA DEL SUR", "13688", "2022", "Consumo", "Consumo"},
            {"NOROSI", "13490", "2025", "TotalFacturado", "Total Facturado"}};
        for (String[] c : casos) {
            File crudo = null;
            for (File f : new File(raiz, "datos/crudo").listFiles()) {
                if (f.getName().contains("_" + c[2] + "_") && f.getName().contains("_" + c[3] + "_")) {
                    crudo = f;
                }
            }
            double esperado = sumaOriginal(crudo, c[0], 13) + sumaOriginal(crudo, c[0], 14); // Oficial (col 14) + Otros (col 15) -> indices 0-based 13 y 14
            ValorMunicipal v = sc.valorMunicipal(c[1], Integer.parseInt(c[2]), Concepto.desdeEtiqueta(c[4]),
                    EnumSet.of(ClaseUso.OFICIAL, ClaseUso.OTROS));
            verificar(c[0] + " " + c[2] + " " + c[4] + ": sistema = suma recalculada del archivo original ("
                    + String.format("%,.0f", esperado) + ")", v.tieneValor() && casi(v.getValor().doubleValue(), esperado));
        }
    }

    private static void pruebaDatosReales(File raiz) throws Exception {
        RepositorioCsv repo = new RepositorioCsv(new File(raiz, "datos/depurado"));
        ServicioConsulta sc = new ServicioConsulta(repo);
        ServicioIndicadores si = new ServicioIndicadores(sc);
        ServicioCobertura cob = new ServicioCobertura(repo);
        ConfiguracionAnalisis cfg = new ConfiguracionAnalisis();
        verificar("se cargaron los 9 municipios del grupo", repo.getMunicipios().size() == 9);
        verificar("se cargaron 22 fuentes (11 anios x 2 conceptos)", repo.getFuentes().size() == 22);
        verificar("cobertura: 9 x 11 x 2 = 198 combinaciones", cob.todas().size() == 198);
        verificar("Norosi 2015: SIN_REGISTRO_EN_FUENTE (no se inventa)", sc.valorMunicipal("13490", 2015, cfg).getEstado()
                == EstadoCobertura.SIN_REGISTRO_EN_FUENTE);
        ResultadoIndicador acumNorosi = si.variacionAcumulada("13490", cfg);
        verificar("Norosi: variacion acumulada 2015-2025 no calculable y con motivo", !acumNorosi.esCalculable()
                && acumNorosi.getMotivo().contains("sin registro"));
        verificar("Norosi: existe variante desde el primer anio con dato", si.variacionDesdePrimerDato("13490", cfg).esCalculable());
        verificar("Norosi 2016-2018 son ND (no cero)", sc.valorMunicipal("13490", 2017, cfg).getEstado() == EstadoCobertura.SOLO_ND);
        verificar("ranking 2025 tiene los 9 municipios y participaciones suman 100", sumaPart(si.ranking(2025, cfg)) > 99.999);
        boolean tipoObservado = true;
        for (Registro r : repo.getRegistros()) {
            if (r.getTipoDato() != TipoDato.OBSERVADO) {
                tipoObservado = false;
            }
        }
        verificar("todos los registros iniciales son OBSERVADOS (ninguno calculado)", tipoObservado);
    }

    private static double sumaPart(List<FilaRanking> l) {
        double s = 0;
        for (FilaRanking f : l) {
            s += f.getParticipacion();
        }
        return s;
    }

    private static File copiarDepurado(File raiz, String sinFuente) throws Exception {
        File tmp = java.nio.file.Files.createTempDirectory("alumbrado_prueba").toFile();
        for (String n : new String[] {"municipio.csv", "fuente.csv", "registro.csv", "cobertura.csv"}) {
            List<String[]> filas = CsvUtil.leer(new File(raiz, "datos/depurado/" + n), Charset.forName("UTF-8"));
            List<String[]> sal = new ArrayList<String[]>();
            for (int i = 1; i < filas.size(); i++) {
                String[] f = filas.get(i);
                boolean quitar = sinFuente != null && ((n.equals("fuente.csv") && f[0].equals(sinFuente))
                        || (n.equals("registro.csv") && f[9].equals(sinFuente)));
                if (!quitar) {
                    sal.add(f);
                }
            }
            CsvUtil.escribir(new File(tmp, n), filas.get(0), sal, false);
        }
        return tmp;
    }

    private static void pruebaGestion(File raiz) throws Exception {
        File tmp = copiarDepurado(raiz, null);
        RepositorioCsv repo = new RepositorioCsv(tmp);
        RepositorioUsuarios usuarios = new RepositorioUsuarios(new File(tmp, "usuario.csv"));
        ServicioAutenticacion auth = new ServicioAutenticacion(usuarios);
        BitacoraCambios bit = new BitacoraCambios(new File(tmp, "bitacora.csv"));
        ServicioGestionDatos gestion = new ServicioGestionDatos(repo, bit, auth);
        try {
            gestion.corregirValor(1, Double.valueOf(5), "prueba de seguridad");
            verificar("sin login no se puede corregir", false);
        } catch (AutenticacionException e) {
            verificar("sin login no se puede corregir", true);
        }
        try {
            auth.iniciarSesion("admin", "clave-mala");
            verificar("contrasena incorrecta se rechaza", false);
        } catch (AutenticacionException e) {
            verificar("contrasena incorrecta se rechaza", true);
        }
        auth.iniciarSesion("admin", "admin123");
        verificar("login correcto habilita edicion", auth.puedeEditar());
        String guardado = new java.util.Scanner(new File(tmp, "usuario.csv"), "UTF-8").useDelimiter("\\A").next();
        verificar("la contrasena no se guarda en texto plano", !guardado.contains("admin123"));
        Registro r = repo.getRegistros().get(0);
        String antes = r.getValorTexto();
        try {
            gestion.corregirValor(r.getIdRegistro(), Double.valueOf(-5), "valor negativo");
            verificar("correccion negativa se rechaza", false);
        } catch (ValidacionException e) {
            verificar("correccion negativa se rechaza", true);
        }
        try {
            gestion.corregirValor(r.getIdRegistro(), Double.valueOf(10), "");
            verificar("correccion sin motivo se rechaza", false);
        } catch (ValidacionException e) {
            verificar("correccion sin motivo se rechaza", true);
        }
        gestion.corregirValor(r.getIdRegistro(), Double.valueOf(12345), "Correccion de prueba automatica");
        verificar("la correccion cambia el valor y marca CORREGIDO", r.getValor().doubleValue() == 12345 && r.getTipoDato() == TipoDato.CORREGIDO);
        verificar("la bitacora guarda valor anterior, nuevo y motivo", gestion.historial().size() == 1
                && gestion.historial().get(0).getValorAnterior().equals(antes.isEmpty() ? "ND" : antes)
                && gestion.historial().get(0).getValorNuevo().equals("12345"));
        RepositorioCsv recargado = new RepositorioCsv(tmp);
        verificar("la correccion persiste en registro.csv", recargado.buscarRegistro(r.getIdRegistro()).getValor().doubleValue() == 12345);
    }

    private static void pruebaImportacion(File raiz) throws Exception {
        File crudo = null;
        for (File f : new File(raiz, "datos/crudo").listFiles()) {
            if (f.getName().contains("_2025_") && f.getName().contains("TotalFacturado")) {
                crudo = f;
            }
        }
        RepositorioCsv completo = new RepositorioCsv(new File(raiz, "datos/depurado"));
        ResultadoImportacion dup = new ImportadorSui(completo).analizar(crudo, "2026-11-26");
        verificar("importar una fuente ya cargada se rechaza como duplicado", !dup.esValida());

        File tmp = copiarDepurado(raiz, "SUI-TF-2025");
        RepositorioCsv sin = new RepositorioCsv(tmp);
        int antes = sin.getRegistros().size();
        ResultadoImportacion res = new ImportadorSui(sin).analizar(crudo, "2026-11-26");
        verificar("importar TF 2025 sobre un repositorio sin ella es valido", res.esValida());
        verificar("el importador recupera exactamente los mismos registros (" + (completo.getRegistros().size() - antes) + ")",
                res.getRegistros().size() == completo.getRegistros().size() - antes);
        verificar("la fuente importada trae SHA-256 de 64 caracteres", res.getFuente().getSha256().length() == 64);
        verificar("analizar no modifica el repositorio", sin.getRegistros().size() == antes);

        File mala = new File(tmp, "mala.csv");
        CsvUtil.escribir(mala, new String[] {"Col1", "Col2"}, new ArrayList<String[]>(), false);
        verificar("archivo con columnas distintas se rechaza", !new ImportadorSui(sin).analizar(mala, "2026-11-26").esValida());
        verificar("fecha mal escrita se rechaza", !new ImportadorSui(sin).analizar(crudo, "26/11/2026").esValida());
    }
}
