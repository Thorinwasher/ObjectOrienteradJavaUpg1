package hjagun5;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Data class to store formatting
 *
 * @param currencyFormat How to format currencies
 * @param percentFormat  How to format percent
 * @param delimiter      Separator when formatting
 * @author Hjalmar Gunnarsson (hjagun-5)
 */
public record DisplayFormat(NumberFormat currencyFormat, NumberFormat percentFormat, String delimiter) {


    /**
     * Initialize a new instance of DisplayFormat with the given locale, and ' ' delimiter
     *
     * @param locale The locale to use when formatting
     */
    public DisplayFormat(Locale locale) {
        this(NumberFormat.getCurrencyInstance(locale), createPercentFormat(locale), " ");
    }

    /**
     * Utility method to create percent format for given locale
     *
     * @param locale The locale to use when formatting
     * @return A percent number format for the given locale, with one allowed fraction digit
     */
    private static NumberFormat createPercentFormat(Locale locale) {
        NumberFormat output = NumberFormat.getPercentInstance(locale);
        output.setMaximumFractionDigits(1);
        return output;
    }
}
