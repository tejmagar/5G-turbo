package ngandco.turbo.nr.only;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.content.PermissionChecker;
import androidx.preference.PreferenceManager;

import java.util.Locale;

import ngandco.turbo.nr.only.service.SpeedMonitorService;
import ngandco.turbo.nr.only.tools.netwokscanner.measure.SpeedMonitor;
import ngandco.turbo.nr.only.tools.netwokscanner.measure.SpeedUtils;


public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";

    private static final String ACTION_NOTIFICATION_HISTORY = "android.settings.NOTIFICATION_HISTORY";
    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_HAS_RATED = "hasRated";

    private ActivityResultLauncher<String> intentActivityResultLauncher;

    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor prefsEditor;

    private ImageView notificationToggleBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        super.onCreate(savedInstanceState);

        // Hide the support action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Set the status bar color
        int statusBarColor = ContextCompat.getColor(this, R.color.grey);
        getWindow().setStatusBarColor(statusBarColor);

        // Set the content view
        setContentView(R.layout.activity_main);

        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        prefsEditor = sharedPreferences.edit();
        String preferredNetworkType = sharedPreferences.getString("preferred_network_type", "not_set");

        Bundle bundle = new Bundle();
        bundle.putString("type", preferredNetworkType);

//        boolean surveyConducted = sharedPreferences.getBoolean("survey_conducted", false);
//        if (!surveyConducted) {
//            startActivity(new Intent(this, SurveyActivity.class));
//            prefsEditor.putBoolean("survey_conducted", true).apply();
//        }

        // Initialize views
        CardView phoneInfo = findViewById(R.id.phone_info_card);
      //  CardView notificationLog = findViewById(R.id.notification_log);

        phoneInfo.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HowToUseActivity.class);
            startActivity(intent);
        });

        //notificationLog.setOnClickListener(v -> openNotificationLog());

        Button dataUsageBtn = findViewById(R.id.datausage_btn);
        dataUsageBtn.setOnClickListener(view -> {
            startActivity(new Intent(this, DataUsageActivity.class));
        });

        Button speedTestBtn = findViewById(R.id.speed_test_btn);
        speedTestBtn.setOnClickListener(view -> {
            startActivity(new Intent(this, SpeedTestActivity.class));
        });

        Button tracerouteBtn = findViewById(R.id.traceroute_btn);
        tracerouteBtn.setOnClickListener(view -> {
            startActivity(new Intent(this, TracerouteActivity.class));
        });

        Button deviceInfoBtn = findViewById(R.id.device_info_btn);
        deviceInfoBtn.setOnClickListener(view -> {
            startActivity(new Intent(this, DeviceDetailsActivity.class));
        });

        displayNetworkSpeed();

        notificationToggleBtn = findViewById(R.id.notification_toggle_btn);
        togglePlayPauseIcon(notificationToggleBtn, App.isNotificationRunning(this));

        // Handles permission result. Only notification permission is requested by the app.
        intentActivityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(), isGranted -> {
                    if (!isGranted) {
                        Toast.makeText(getApplicationContext(), "Notification permission is required",
                                Toast.LENGTH_LONG).show();
                    } else {
                        // Run notification for user bu default
                        if (sharedPreferences.getBoolean("monitor_speed", true)) {
                            handleNotificationSwitch(notificationToggleBtn);
                        }
                    }
                });

        notificationToggleBtn.setOnClickListener(view -> {
            handleNotificationSwitch(notificationToggleBtn);
        });

        if (getIntent().getBooleanExtra("turn_off", false)) {
            togglePlayPauseIcon(notificationToggleBtn, false);
            Intent intent = new Intent(this, SpeedMonitorService.class);
            intent.putExtra("stop", true);

            // Probably desired actions are opposite of the current state
            prefsEditor.putBoolean("monitor_speed", false);
            prefsEditor.apply();

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent);
            } else {
                startService(intent);
            }
        }


        requestNotificationPermission(this);
       Ratings.initialize(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (App.isNotificationRunning(this)) {
            togglePlayPauseIcon(notificationToggleBtn, true);
        } else {
            Intent intent = new Intent(this, SpeedMonitorService.class);
            intent.putExtra("stop", true);
            togglePlayPauseIcon(notificationToggleBtn, false);
        }
    }


    private void handleNotificationSwitch(ImageView notificationToggleBtn) {
        if (ContextCompat.checkSelfPermission(this,
                "android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Notification permission is required.", Toast.LENGTH_LONG).show();
            requestNotificationPermission(this);
            return;
        }

        Intent intent = new Intent(this, SpeedMonitorService.class);
        if (App.isNotificationRunning(this)) {
            intent.putExtra("stop", true);
            togglePlayPauseIcon(notificationToggleBtn, false);
        } else {
            togglePlayPauseIcon(notificationToggleBtn, true);
        }

        // Probably desired actions are opposite of the current state
        prefsEditor.putBoolean("monitor_speed", !App.isNotificationRunning(this));
        prefsEditor.apply();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
    }

    /**
     * Requests notification permission. Triggered by notificationToggle() method.
     *
     * @param context - Context
     */
    private void requestNotificationPermission(Context context) {
        String permission = "android.permission.POST_NOTIFICATIONS";
        int permissionCode = PermissionChecker.checkSelfPermission(context, permission);

        if (intentActivityResultLauncher != null && permissionCode != PermissionChecker.PERMISSION_GRANTED) {
            intentActivityResultLauncher.launch(permission);
        }
    }

    /**
     * Boolean flag because service might start slower
     *
     * @param notificationToggleBtn ImageView
     * @param running               boolean
     */

    private void togglePlayPauseIcon(ImageView notificationToggleBtn, boolean running) {
        if (running) {
            notificationToggleBtn.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.pause));
        } else {
            notificationToggleBtn.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.play));
        }
    }

    /**
     * Displays current network speed in UI just below the toolbar.
     * This will continuously run in background thread until this Activity is not destroyed.
     */
    private void displayNetworkSpeed() {
        TextView speedText = findViewById(R.id.live_speed);
        SpeedUtils speedUtils = new SpeedUtils();
        SpeedMonitor speedMonitor = new SpeedMonitor((uploadSpeed, downloadSpeed) -> {
            // Format upload speed with unit.
            speedUtils.setData(uploadSpeed);
            String uploadSpeedStr = speedUtils.getSpeedFormatted() + " " + speedUtils.getUnitFormatted();

            // Format download speed with unit.
            speedUtils.setData(downloadSpeed);
            String downloadSpeedStr = speedUtils.getSpeedFormatted() + " " + speedUtils.getUnitFormatted();
            speedText.setText(String.format(Locale.getDefault(),
                    "Upload: %s     Download: %s", uploadSpeedStr, downloadSpeedStr));
        });

        // Starts measuring speed in background thread.
        speedMonitor.measure();
    }

    private void openNotificationLog() {
        try {
            Intent intent;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) { // Android 8.0 (Oreo) and above
                intent = new Intent(ACTION_NOTIFICATION_HISTORY);
            } else {
                // For older versions, open the notification settings
                intent = new Intent(Settings.ACTION_SETTINGS);
            }
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), "This device is not supported", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

}