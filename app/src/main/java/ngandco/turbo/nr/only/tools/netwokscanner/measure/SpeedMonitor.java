package ngandco.turbo.nr.only.tools.netwokscanner.measure;

import android.net.TrafficStats;
import android.os.SystemClock;
import android.util.Log;

import java.util.Timer;
import java.util.TimerTask;

public class SpeedMonitor {
    public static final String TAG = "SpeedMonitor";

    private long newTotalUploadBytes, newTotalDownloadBytes, previousTotalUploadBytes,
            previousTotalDownloadBytes, currentTime;
    private long uploadDifference, downloadDifference;
    private long speedUpload, speedDownload;
    private long lastReadTime = 0;

    private final OnSpeedMonitor speedMonitor;
    private Timer timer;
    private boolean isRunning = false;

    public SpeedMonitor(OnSpeedMonitor onSpeedMonitor) {
        this.speedMonitor = onSpeedMonitor;
    }

    public void measure() {
        isRunning = true;
        timer = new Timer();

        // Method body will be called in every seconds.
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                newTotalUploadBytes = TrafficStats.getTotalTxBytes() * 1024;
                newTotalDownloadBytes = TrafficStats.getTotalRxBytes() * 1024;

                currentTime = SystemClock.elapsedRealtime();

                if (lastReadTime == 0) {
                    lastReadTime = currentTime;
                    previousTotalUploadBytes = newTotalUploadBytes;
                    previousTotalDownloadBytes = newTotalDownloadBytes;

                } else {
                    try {
                        uploadDifference = newTotalUploadBytes - previousTotalUploadBytes;
                        downloadDifference = newTotalDownloadBytes - previousTotalDownloadBytes;

                        long timeDiff = (currentTime - lastReadTime);
                        if (timeDiff == 0) {
                            timeDiff = 1;
                        }

                        speedUpload = uploadDifference / timeDiff;
                        speedDownload = downloadDifference / timeDiff;

                        lastReadTime = currentTime;

                        previousTotalUploadBytes = newTotalUploadBytes;
                        previousTotalDownloadBytes = newTotalDownloadBytes;

                        // Triggers interface callbacks.
                        speedMonitor.onMeasure(speedUpload, speedDownload);
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to measure network speed.");
                    }
                }
            }
        }, 0, 1000);
    }

    public void stop() {
        timer.cancel();
        isRunning = false;
    }

    public boolean isRunning() {
        return isRunning;
    }
}
