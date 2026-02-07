package com.pharmacie.util;

/**
 * Constantes de formats de date utilisées dans l'application.
 * Les patterns sont utilisés avec des instances locales de SimpleDateFormat
 * pour garantir la thread-safety.
 */
public class DateFormatConstants {

    /** Format date pour la base de données (ex: 2026-01-15) */
    public static final String DB_DATE = "yyyy-MM-dd";

    /** Format date-heure pour la base de données (ex: 2026-01-15 14:30:00) */
    public static final String DB_DATE_HEURE = "yyyy-MM-dd HH:mm:ss";

    /** Format date pour l'interface utilisateur (ex: 15/01/2026) */
    public static final String UI_DATE = "dd/MM/yyyy";

    /** Format date-heure pour l'interface utilisateur (ex: 15/01/2026 14:30) */
    public static final String UI_DATE_HEURE = "dd/MM/yyyy HH:mm";

    /** Seuil de péremption proche : 90 jours en millisecondes (environ 3 mois) */
    public static final long SEUIL_PEREMPTION_MILLIS = 90L * 24L * 60L * 60L * 1000L;

    /** Seuil d'alerte péremption critique dans l'UI : 30 jours */
    public static final int SEUIL_PEREMPTION_CRITIQUE_JOURS = 30;
}
