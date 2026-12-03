package com.ecole.ScolarWeb.util;

import jakarta.servlet.http.HttpServletRequest;
import java.io.Serializable;

public final class Flash {

    public static class Message implements Serializable {
        private final String type;    // "succes" or "erreur"
        private final String texte;

        public Message(String type, String texte) {
            this.type = type;
            this.texte = texte;
        }
        public String getType() { return type; }
        public String getTexte() { return texte; }
    }

    private Flash() { }

    public static void succes(HttpServletRequest request, String texte) {
        request.getSession().setAttribute("flash", new Message("succes", texte));
    }

    public static void erreur(HttpServletRequest request, String texte) {
        request.getSession().setAttribute("flash", new Message("erreur", texte));
    }
}