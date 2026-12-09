package com.ecole.ScolarWeb.util;

import java.io.PrintWriter;

public final class CsvUtil {
    private CsvUtil() { }

    public static void ligne(PrintWriter writer, Object... valeurs) {
        for (int i = 0; i < valeurs.length; i++) {
            if (i > 0) writer.print(',');
            writer.print(cellule(valeurs[i] == null ? "" : valeurs[i].toString()));
        }
        writer.print("\r\n");
    }

    private static String cellule(String valeur) {
        // Prevent spreadsheet software from interpreting untrusted text as a formula.
        if (!valeur.isEmpty() && "=+-@\t\r".indexOf(valeur.charAt(0)) >= 0) {
            valeur = "'" + valeur;
        }
        return "\"" + valeur.replace("\"", "\"\"") + "\"";
    }
}
