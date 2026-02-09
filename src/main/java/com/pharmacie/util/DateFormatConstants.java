package com.pharmacie.util;

/**
 * Constantes de formats de date utilisées dans l'application.
 * Les patterns sont utilisés avec des instances locales de SimpleDateFormat
 * pour garantir la thread-safety.
 */
public class DateFormatConstants {

    /** Format date pour la base de données (ex: 2026-01-15) */
    public static final String FORMAT_DATE_BD = "yyyy-MM-dd";

    /** Format date-heure pour la base de données (ex: 2026-01-15 14:30:00) */
    public static final String FORMAT_DATE_HEURE_BD = "yyyy-MM-dd HH:mm:ss";

    /** Format date pour l'interface utilisateur (ex: 15/01/2026) */
    public static final String FORMAT_DATE_IU = "dd/MM/yyyy";

    /** Format date-heure pour l'interface utilisateur (ex: 15/01/2026 14:30) */
    public static final String FORMAT_DATE_HEURE_IU = "dd/MM/yyyy HH:mm";

    /** Seuil de péremption proche : 90 jours en millisecondes (environ 3 mois) */
    public static final long SEUIL_PEREMPTION_MILLIS = 90L * 24L * 60L * 60L * 1000L;

    /** Seuil d'alerte péremption critique dans l'UI : 30 jours */
    public static final int SEUIL_PEREMPTION_CRITIQUE_JOURS = 30;

    /**
     * Convertit un java.util.Date en LocalDate (fuseau horaire système).
     *
     * @param date la date à convertir
     * @return la LocalDate correspondante
     */
    public static java.time.LocalDate versLocalDate(java.util.Date date) {
        return date.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
    }

    /**
     * Convertit un LocalDate en java.util.Date (début de journée, fuseau horaire système).
     *
     * @param localDate la date locale à convertir
     * @return le java.util.Date correspondant
     */
    public static java.util.Date versDate(java.time.LocalDate localDate) {
        return java.util.Date.from(localDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
    }

    /**
     * Calcule le nombre de jours restants avant la date donnée.
     * Retourne un nombre négatif si la date est dépassée.
     *
     * @param date la date cible
     * @return le nombre de jours restants
     */
    public static long joursAvantDate(java.util.Date date) {
        long diffInMillis = date.getTime() - System.currentTimeMillis();
        return java.util.concurrent.TimeUnit.DAYS.convert(diffInMillis, java.util.concurrent.TimeUnit.MILLISECONDS);
    }

    /**
     * Statut de péremption d'un produit.
     */
    public enum StatutPeremption {
        /** Produit périmé (date dépassée) */
        PERIME,
        /** Péremption proche (moins de SEUIL_PEREMPTION_CRITIQUE_JOURS jours) */
        CRITIQUE,
        /** Péremption dans les limites normales */
        OK
    }

    /**
     * Détermine le statut de péremption d'une date.
     *
     * @param datePeremption la date de péremption à évaluer
     * @return le statut de péremption
     */
    public static StatutPeremption evaluerPeremption(java.util.Date datePeremption) {
        long jours = joursAvantDate(datePeremption);
        if (jours < 0) {
            return StatutPeremption.PERIME;
        } else if (jours < SEUIL_PEREMPTION_CRITIQUE_JOURS) {
            return StatutPeremption.CRITIQUE;
        }
        return StatutPeremption.OK;
    }
}
