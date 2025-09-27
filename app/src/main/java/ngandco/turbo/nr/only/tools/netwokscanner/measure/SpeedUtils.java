package ngandco.turbo.nr.only.tools.netwokscanner.measure;

import java.util.Locale;


/**
 * Utility class for speed unit conversion.
 */
public class SpeedUtils {
    private float speed;
    private String unit;

    private static final int KB = 1000;
    private static final int MB = 1000 * 1000;
    private static final int GB = 1000 * 1000 * 1000;

    public void setData(long bytes) {
        if (bytes >= GB) {
            this.speed = (float) bytes / GB;
            this.unit = "GB";

        } else if (bytes >= MB) {
            this.speed = (float) bytes / MB;
            this.unit = "MB";

        } else if (bytes >= KB) {
            this.speed = (float) bytes / KB;
            this.unit = "KB";

        } else {
            this.speed = bytes;
            this.unit = "B";
        }

    }

    public float getSpeed() {
        return this.speed;
    }

    public String getUnit() {
        return this.unit;
    }

    public String getSpeedFormatted() {
        String tmpSpeed;

        if (getUnit().equals("B") || getUnit().equals("KB")) {
            tmpSpeed = String.valueOf((int)getSpeed());
        } else {
            tmpSpeed = String.format(Locale.getDefault(), "%.1f", getSpeed());
        }

        return tmpSpeed;
    }

    public String getUnitFormatted() {
        return String.format(Locale.getDefault(), "%s/s", getUnit());
    }
}
