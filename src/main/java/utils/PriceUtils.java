package utils;

import java.math.BigDecimal;

public class PriceUtils {

    /** "₺124,50" -> 124.50 */
    public static BigDecimal parse(String text) {
        String clean = text.replaceAll("[^0-9,\\.]", "")
                .replace(".", "")
                .replace(",", ".");
        return new BigDecimal(clean);
    }
}
