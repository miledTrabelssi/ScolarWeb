package com.ecole.ScolarWeb.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class PasswordUtil {

    private PasswordUtil() { }

    public static String hasher(String motDePasse) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(motDePasse.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);       // lowercase hex, 64 chars
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }

    public static boolean verifier(String motDePasse, String hashStocke) {
        byte[] a = hasher(motDePasse).getBytes(StandardCharsets.UTF_8);
        byte[] b = hashStocke.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(a, b);              // constant-time comparison
    }
}