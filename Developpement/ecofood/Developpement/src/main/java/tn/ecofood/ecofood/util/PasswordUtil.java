package tn.ecofood.ecofood.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/** Hachage SHA-256 avec sel des mots de passe (NF3). Le format stocké est « sel:empreinte ». */
public final class PasswordUtil {
    /** RG02 : au moins 4 caractères. */
    public static final int LONGUEUR_MIN = 4;

    private PasswordUtil() { }

    public static boolean estValide(String motDePasse) {
        return motDePasse != null && motDePasse.length() >= LONGUEUR_MIN;
    }

    public static String hacher(String motDePasse) {
        if (!estValide(motDePasse)) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins " + LONGUEUR_MIN + " caractères");
        }
        byte[] octets = new byte[16];
        new SecureRandom().nextBytes(octets);
        String sel = Base64.getEncoder().encodeToString(octets);
        return sel + ":" + empreinte(sel, motDePasse);
    }

    public static boolean verifier(String motDePasse, String stocke) {
        if (motDePasse == null || stocke == null) {
            return false;
        }
        int i = stocke.indexOf(':');
        if (i < 0) {
            return false;
        }
        String sel = stocke.substring(0, i);
        String attendu = stocke.substring(i + 1);
        return MessageDigest.isEqual(attendu.getBytes(StandardCharsets.UTF_8),
                empreinte(sel, motDePasse).getBytes(StandardCharsets.UTF_8));
    }

    private static String empreinte(String sel, String motDePasse) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(md.digest((sel + motDePasse).getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }
}
