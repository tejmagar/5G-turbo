package ngandco.turbo.nr.only.tools.speedtest;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import fr.bmartel.speedtest.SpeedTestReport;
import fr.bmartel.speedtest.SpeedTestSocket;
import fr.bmartel.speedtest.inter.ISpeedTestListener;
import fr.bmartel.speedtest.model.SpeedTestError;

public class SpeedTestTask {
    public static final String TAG = "SpeedTestTask";
    private static SpeedTestSocket speedTestSocket;

    private static final Handler handler = new Handler(Looper.getMainLooper());

    private static void measureSpeed(String url, boolean isUpload, OnSpeedTestListener onSpeedTestListener) {
        speedTestSocket = new SpeedTestSocket();
        speedTestSocket.addSpeedTestListener(new ISpeedTestListener() {

            @Override
            public void onCompletion(SpeedTestReport report) {
                if (isUpload) {
                    handler.post(() -> onSpeedTestListener.onFinished(report, true));
                } else {
                    handler.post(() -> onSpeedTestListener.onFinished(report, false));
                    measureSpeed(url, true, onSpeedTestListener);
                }
            }

            @Override
            public void onError(SpeedTestError speedTestError, String errorMessage) {
                handler.post(onSpeedTestListener::onSpeedTestFailed);
            }

            @Override
            public void onProgress(float percent, SpeedTestReport report) {
                handler.post(() -> onSpeedTestListener.onSpeedUpdate(report.getTransferRateBit()));
            }
        });

        if (isUpload) {
            speedTestSocket.startFixedUpload(url, (int) 1e7, 10000,
                    1500);
        } else {
            speedTestSocket.startFixedDownload(url, 10000, 1500);
        }
    }

    public static void startMeasuring(Target target, OnSpeedTestListener onSpeedTestListener) {
        new Thread(() -> measureSpeed(target.getUrl(), false, onSpeedTestListener)).start();
    }

    public static void stop() {
        try {
            speedTestSocket.closeSocket();
            speedTestSocket.clearListeners();
        } catch (Exception e) {
            Log.e(TAG, "failed to stop speed test");
            e.printStackTrace();
        }
    }
}
