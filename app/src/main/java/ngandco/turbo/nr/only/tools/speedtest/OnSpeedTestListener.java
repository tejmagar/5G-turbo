package ngandco.turbo.nr.only.tools.speedtest;

import java.math.BigDecimal;

import fr.bmartel.speedtest.SpeedTestReport;

public interface OnSpeedTestListener {
    void onSpeedTestFailed();
    void onSpeedUpdate(BigDecimal bits);
    void onFinished(SpeedTestReport speedTestReport, boolean isUpload);
}
