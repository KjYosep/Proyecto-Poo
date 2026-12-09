/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.datos;

import alumbrado.excepcion.ArchivoDatosException;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

public final class CsvUtil {

    private CsvUtil() {
    }

    public static List<String[]> leer(File archivo, Charset charset) throws ArchivoDatosException {
        List<String[]> filas = new ArrayList<String[]>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(archivo), charset))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }
                filas.add(separar(linea));
            }
        } catch (IOException e) {
            throw new ArchivoDatosException("No se pudo leer el archivo " + archivo.getName() + ": " + e.getMessage(), e);
        }
        return filas;
    }

    public static String[] separar(String linea) {
        List<String> campos = new ArrayList<String>();
        StringBuilder actual = new StringBuilder();
        boolean entreComillas = false;
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (entreComillas) {
                if (c == '"') {
                    if (i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                        actual.append('"');
                        i++;
                    } else {
                        entreComillas = false;
                    }
                } else {
                    actual.append(c);
                }
            } else if (c == '"') {
                entreComillas = true;
            } else if (c == ',') {
                campos.add(actual.toString());
                actual.setLength(0);
            } else {
                actual.append(c);
            }
        }
        campos.add(actual.toString());
        return campos.toArray(new String[0]);
    }

    public static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        if (texto.indexOf(',') >= 0 || texto.indexOf('"') >= 0 || texto.indexOf('\n') >= 0) {
            return "\"" + texto.replace("\"", "\"\"") + "\"";
        }
        return texto;
    }

    public static String unir(String[] campos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escapar(campos[i]));
        }
        return sb.toString();
    }

    public static void escribir(File archivo, String[] cabecera, List<String[]> filas, boolean anexar)
            throws ArchivoDatosException {
        boolean existia = archivo.exists() && archivo.length() > 0;
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(archivo, anexar), Charset.forName("UTF-8")))) {
            if (!anexar || !existia) {
                pw.print(unir(cabecera));
                pw.print("\n");
            }
            for (String[] fila : filas) {
                pw.print(unir(fila));
                pw.print("\n");
            }
        } catch (IOException e) {
            throw new ArchivoDatosException("No se pudo escribir el archivo " + archivo.getName() + ": " + e.getMessage(), e);
        }
    }
}
