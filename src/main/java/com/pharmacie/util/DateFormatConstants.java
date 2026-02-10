package com.pharmacie.util;

/** Patterns de date pour SimpleDateFormat (instances locales pour la thread-safety). */
public class DateFormatConstants {

    /** 2026-01-15 */
    public static final String FORMAT_DATE_BD = "yyyy-MM-dd";

    /** 2026-01-15 14:30:00 */
    public static final String FORMAT_DATE_HEURE_BD = "yyyy-MM-dd HH:mm:ss";

    /** 15/01/2026 */
    public static final String FORMAT_DATE_IU = "dd/MM/yyyy";

    /** 15/01/2026 14:30 */
    public static final String FORMAT_DATE_HEURE_IU = "dd/MM/yyyy HH:mm";

    /** 90 jours en millisecondes */
    public static final long SEUIL_PEREMPTION_MILLIS = 90L * 24L * 60L * 60L * 1000L;

    public static final int SEUIL_PEREMPTION_CRITIQUE_JOURS = 30;

    public static java.time.LocalDate versLocalDate(java.util.Date date) {
        return date.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
    }

    public static java.util.Date versDate(java.time.LocalDate localDate) {
        return java.util.Date.from(localDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
    }

    /** Retourne un nombre négatif si la date est dépassée. */
    public static long joursAvantDate(java.util.Date date) {
        long diffInMillis = date.getTime() - System.currentTimeMillis();
        return java.util.concurrent.TimeUnit.DAYS.convert(diffInMillis, java.util.concurrent.TimeUnit.MILLISECONDS);
    }

    public enum StatutPeremption {
        PERIME,
        CRITIQUE,
        OK
    }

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
