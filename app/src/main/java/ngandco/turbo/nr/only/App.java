package ngandco.turbo.nr.only;

import static android.content.Intent.FLAG_ACTIVITY_NEW_TASK;

import android.app.ActivityManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.util.Log;

import androidx.appcompat.app.ActionBar;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.core.content.ContextCompat;
import androidx.room.Room;

import ngandco.turbo.nr.only.service.SpeedMonitorService;

import android.app.Application;

public class App extends Application {
    public static final String TAG = "App";
    private static Db db = null;

    public static void setTransparentToolbar(Context context, ActionBar actionBar) {
        actionBar.setBackgroundDrawable(ContextCompat.getDrawable(context, android.R.color.transparent));
    }

    public static Db getDatabase(Context context) {
        if (db == null) {
            db = Room.databaseBuilder(context, Db.class, "database-name").build();
        }

        return db;
    }

    public static void openCustomTab(Context context, String url, boolean targeted) {
        CustomTabsIntent.Builder builder = new CustomTabsIntent.Builder();
        CustomTabsIntent customTabsIntent = builder.build();

        if (targeted) {
            customTabsIntent.intent.setPackage("com.android.chrome");
        }

        try {
            customTabsIntent.intent.setFlags(FLAG_ACTIVITY_NEW_TASK);
            customTabsIntent.launchUrl(context, Uri.parse(url));
        } catch (ActivityNotFoundException exception) {
            Log.e(TAG, "Activity not found to open url.");
            // Fallback way to open url.
            openCustomTab(context, url, false);
        }
    }


    /**
     * Returns true if SpeedMonitorService is running else false,
     * @param context - Context
     * @return state - boolean
     */
    public static boolean isNotificationRunning(Context context) {
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (SpeedMonitorService.class.getName().equals(service.service.getClassName())) {
                if (service.foreground) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void onCreate() {
        super.onCreate();
    }

    public static NetworkInfo getNetworkInfo(Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        return connectivityManager.getActiveNetworkInfo();
    }

    public static boolean isNetworkConnected(Context context) {
        NetworkInfo networkInfo = getNetworkInfo(context);
        return networkInfo != null && networkInfo.isConnected();
    }

    public static int getNetworkType(Context context) {
        NetworkInfo networkInfo = getNetworkInfo(context);
        return (networkInfo != null) ? networkInfo.getType() : -1;
    }
}
