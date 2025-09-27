package ngandco.turbo.nr.only.service;

import static ngandco.turbo.nr.only.service.SingletonSpeedMonitor.mobileUsage;
import static ngandco.turbo.nr.only.service.SingletonSpeedMonitor.wifiUsage;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.ConnectivityManager;
import android.os.Build;
import android.os.IBinder;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.graphics.drawable.IconCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

import ngandco.turbo.nr.only.App;
import ngandco.turbo.nr.only.MainActivity;
import ngandco.turbo.nr.only.R;
import ngandco.turbo.nr.only.tools.netwokscanner.measure.DataUsageDao;
import ngandco.turbo.nr.only.tools.netwokscanner.measure.DataUsageItem;
import ngandco.turbo.nr.only.tools.netwokscanner.measure.SpeedMonitor;
import ngandco.turbo.nr.only.tools.netwokscanner.measure.SpeedUtils;


public class SpeedMonitorService extends Service {
    // Notification ID for showing speed, device count
    private static final int NOTIFICATION_ID = 20510;

    private SpeedUtils speedUtils;

    private String currentDate;

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    /**
     * Create common notification functions
     */

    private NotificationCompat.Builder buildNotification() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent turnOffIntent = new Intent(this, MainActivity.class);
        turnOffIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        turnOffIntent.putExtra("turn_off", true);
        PendingIntent turnOffPendingIntent = PendingIntent.getActivity(this, 1, turnOffIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(getApplicationContext(),
                getString(R.string.app_name));
        builder.setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE);
        builder.setSmallIcon(R.drawable.speed);
        builder.setOnlyAlertOnce(true);
        builder.setPriority(NotificationCompat.PRIORITY_MAX);
        builder.setContentIntent(pendingIntent);

        builder.addAction(R.mipmap.ic_launcher, "Turn Off", turnOffPendingIntent);
        return builder;
    }

    /**
     * Creates notification title using uploadSpeed and downloadSpeed value.
     *
     * @param uploadSpeed   - Current upload speed
     * @param downloadSpeed - Current download speed
     * @return Well formatted notification title
     */
    private String createNotificationTitle(long uploadSpeed, long downloadSpeed) {
        speedUtils.setData(uploadSpeed);
        String notificationTitle = "Upload: " + speedUtils.getSpeedFormatted() + " "
                + speedUtils.getUnitFormatted() + "     ";

        speedUtils.setData(downloadSpeed);
        notificationTitle += "Download: " + speedUtils.getSpeedFormatted() + " "
                + speedUtils.getUnitFormatted();

        return notificationTitle;
    }


    /**
     * Creates a data usage information for showing in notification description.
     *
     * @return DataUsage information
     */
    private String createNotificationDescription() {
        speedUtils.setData(wifiUsage);
        String notificationDescription = "WiFi: " + speedUtils.getSpeedFormatted()
                + " " + speedUtils.getUnit() + "     ";

        speedUtils.setData(mobileUsage);
        notificationDescription += "Mobile: " + speedUtils.getSpeedFormatted()
                + " " + speedUtils.getUnit();

        return notificationDescription;
    }

    /**
     * Converts network speed to bitmap for notification
     *
     * @param speed - Current speed string.
     * @param unit  - Internet speed unit. For example: KB/s MB/s
     * @return Bitmap image
     */
    public Bitmap networkSpeedToBitmap(String speed, String unit) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(42);
        paint.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        paint.setTextAlign(Paint.Align.CENTER);
        Bitmap image = Bitmap.createBitmap(60, 80, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(image);
        canvas.drawText(speed, 50 - (float) 40 / 2, 40, paint);
        paint.setTextSize(28);
        canvas.drawText(unit, 50 - (float) 40 / 2, 70, paint);
        return image;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // Stop notification if user requests
        if (intent != null && intent.getBooleanExtra("stop", false)) {
            SpeedMonitor speedMonitor = SingletonSpeedMonitor.getInstance();

            if (speedMonitor != null && speedMonitor.isRunning()) {
                speedMonitor.stop();
            }

            stopForeground(true);
            stopSelf();
            return START_STICKY;
        }

        // Create new notification
        createNotificationChannel();
        NotificationCompat.Builder builder = buildNotification();
        startForeground(NOTIFICATION_ID, builder.build());

        NotificationManager notificationManager = (NotificationManager) getApplicationContext()
                .getSystemService(NOTIFICATION_SERVICE);

        speedUtils = new SpeedUtils();
        speedMonitorAndNotify(builder, notificationManager);
        syncDataUsageToDatabase();
        return START_STICKY;
    }

    private void speedMonitorAndNotify(NotificationCompat.Builder builder, NotificationManager notificationManager) {
        SingletonSpeedMonitor.on((uploadSpeed, downloadSpeed) -> {
            builder.setContentTitle(createNotificationTitle(uploadSpeed, downloadSpeed));
            speedUtils.setData(uploadSpeed + downloadSpeed);

            // Custom notification icon can only be shown above Marshmallow
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                IconCompat notificationIcon = IconCompat.createWithBitmap(networkSpeedToBitmap(
                        speedUtils.getSpeedFormatted(),
                        speedUtils.getUnitFormatted()
                ));
                builder.setSmallIcon(notificationIcon);
            }

            /*
             * Internet usage should only be monitored while the device is connected to network.
             * Thus excluding, small internet consumption from other sources like hotspot, bluetooth.
             */
            if (App.isNetworkConnected(getApplicationContext())) {
                int networkType = App.getNetworkType(getApplicationContext());

                // Only measure WIFI and MOBILE data usages.
                if (networkType == ConnectivityManager.TYPE_WIFI) {
                    wifiUsage += uploadSpeed + downloadSpeed;
                } else if (networkType == ConnectivityManager.TYPE_MOBILE) {
                    mobileUsage += uploadSpeed + downloadSpeed;
                }
            }

            builder.setContentText(createNotificationDescription());
            notificationManager.notify(NOTIFICATION_ID, builder.build());
        });

        // Start listening network speed
        SingletonSpeedMonitor.getInstance().measure();
    }

    /**
     * This updates periodically last saved data usages and current one and saves to database.
     */
    private void syncDataUsageToDatabase() {
        DataUsageDao dataUsageDao = App.getDatabase(getApplicationContext()).dataUsageDao();

        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

                DataUsageItem dataUsageItem = dataUsageDao.get(currentDate);

                if (dataUsageItem == null) {
                    dataUsageItem = new DataUsageItem();
                    dataUsageItem.date = currentDate;
                    dataUsageItem.wifiBytesUsage = 0;
                    dataUsageItem.mobileBytesUsage = 0;
                    dataUsageDao.insert(dataUsageItem);

                    wifiUsage = 0;
                    mobileUsage = 0;
                } else {
                    dataUsageItem.wifiBytesUsage += (wifiUsage - dataUsageItem.wifiBytesUsage);
                    dataUsageItem.mobileBytesUsage += (mobileUsage - dataUsageItem.mobileBytesUsage);
                    dataUsageDao.update(dataUsageItem);
                }

            }
        }, 1, 60 * 1000);
    }

    /**
     * Creates notification channel for this application.
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = getString(R.string.app_name);
            String description = "Display live internet speed in notification";
            int importance = NotificationManager.IMPORTANCE_LOW;
            NotificationChannel channel = new NotificationChannel(getString(R.string.app_name), name, importance);
            channel.setDescription(description);
            channel.setSound(null, null);
            channel.setShowBadge(false);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }
}
