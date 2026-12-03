package com.tournaments.chachhaesports.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TimeUtils {

    private static final String[] DATE_FORMATS = {
            "dd/MM/yyyy hh:mm a",
            "dd/MM/yyyy HH:mm",
            "dd-MM-yyyy hh:mm a",
            "dd-MM-yyyy HH:mm",
            "dd MMM, hh:mm a",
            "dd MMM yyyy, hh:mm a",
            "yyyy-MM-dd HH:mm:ss"
    };

    public static long parseMatchTime(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) return -1;

        String cleaned = dateStr.replace("Time:", "")
                .replace("at", "")
                .replaceAll("\\s+", " ")
                .trim();

        for (String format : DATE_FORMATS) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(format, Locale.getDefault());
                sdf.setLenient(false);
                Date date = sdf.parse(cleaned);
                if (date != null) {
                    return date.getTime();
                }
            } catch (Exception ignored) {}
        }
        return -1;
    }

    public static String getRemainingTimeString(long matchTimeMs) {
        if (matchTimeMs <= 0) {
            return "Time not set";
        }

        long diff = matchTimeMs - System.currentTimeMillis();
        if (diff <= 0) {
            return "Match Started";
        }

        long seconds = (diff / 1000) % 60;
        long minutes = (diff / (1000 * 60)) % 60;
        long hours = (diff / (1000 * 60 * 60)) % 24;
        long days = diff / (1000 * 60 * 60 * 24);

        if (days > 0) {
            return String.format(Locale.getDefault(), "Starts in: %dd %02dh %02dm", days, hours, minutes);
        } else {
            return String.format(Locale.getDefault(), "Starts in: %02dh %02dm %02ds", hours, minutes, seconds);
        }
    }

    public static String formatEntryFee(String feeStr) {
        if (feeStr == null || feeStr.trim().isEmpty() || feeStr.equalsIgnoreCase("0") || feeStr.equalsIgnoreCase("0.0") || feeStr.equalsIgnoreCase("free")) {
            return "Free";
        }
        try {
            double fee = Double.parseDouble(feeStr.trim());
            if (fee == 0) {
                return "Free";
            }
            if (fee == (long) fee) {
                return String.valueOf((long) fee);
            }
            return String.valueOf(fee);
        } catch (Exception e) {
            return feeStr;
        }
    }
}
