package ngandco.turbo.nr.only.tools.speedtest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Utility class for formating speed values.
 */
public class Units {

    private static float decimalFormat(BigDecimal speed) {
        try {
            return Float.parseFloat(String.format(Locale.getDefault(), "%.2f", speed));
        } catch (Exception e) {
            return 0;
        }
    }

    public static Float getParsedSpeed(BigDecimal bytes) {
        BigDecimal divideValue = new BigDecimal("1e6");

        try {
            return decimalFormat(bytes.divide(divideValue, RoundingMode.CEILING));
        } catch (Exception e) {
            return (float)0;
        }
    }

    public static int roundNearestHundred(Float speed) {
        return (int) ((speed + 99)/100) * 100;
    }
}

