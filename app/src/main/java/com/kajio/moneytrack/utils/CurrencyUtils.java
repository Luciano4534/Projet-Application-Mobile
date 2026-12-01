package com.kajio.moneytrack.utils;

import java.text.NumberFormat;
import java.util.Locale;

public final class CurrencyUtils {
    public static final String SYMBOL = "Ar";

    private static final NumberFormat FORMAT = buildFormat();

    private static NumberFormat buildFormat() {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRENCH);
        format.setMinimumFractionDigits(0);
        format.setMaximumFractionDigits(2);
        return format;
    }

    public static String format(double amount) {
        return FORMAT.format(amount) + " " + SYMBOL;
    }

    private CurrencyUtils() {
    }
}
