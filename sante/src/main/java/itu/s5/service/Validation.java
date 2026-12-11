package itu.s5.service;

import java.math.BigDecimal;

final class Validation {

    private Validation() {
    }

    static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    static int requireId(Object entityId, String libelle) {
        if (!(entityId instanceof Number n) || n.intValue() <= 0) {
            throw new IllegalArgumentException(libelle + " est obligatoire");
        }
        return n.intValue();
    }

    static void checkRange(Integer value, int min, int max, String libelle) {
        if (value != null && (value < min || value > max)) {
            throw new IllegalArgumentException(libelle + " doit être compris(e) entre " + min + " et " + max);
        }
    }

    static void checkRange(BigDecimal value, String min, String max, String libelle) {
        if (value != null && (value.compareTo(new BigDecimal(min)) < 0 || value.compareTo(new BigDecimal(max)) > 0)) {
            throw new IllegalArgumentException(libelle + " doit être compris(e) entre " + min + " et " + max);
        }
    }

    static void checkPositive(Integer value, String libelle) {
        if (value != null && value <= 0) {
            throw new IllegalArgumentException(libelle + " doit être supérieur(e) à 0");
        }
    }
}
