package ngandco.turbo.nr.only;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.preference.PreferenceManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class Ratings {
    private static final String TAG = "Ratings";
    private static final String LAUNCH_COUNT = "launch_count";
    private static final String DISABLE_REQUEST_RATINGS = "disable_request_ratings";

    public static void requestDialog(Context context) {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(context);
        builder.setTitle("Please rate us");
        builder.setView(R.layout.dialog_request_ratings);
        AlertDialog alertDialog = builder.show();
        RatingBar ratingBar = alertDialog.findViewById(R.id.dialog_app_ratings);
        TextView dialogMessage = alertDialog.findViewById(R.id.dialog_message);
        CheckBox dialogDisableCheckBox = alertDialog.findViewById(R.id.dialog_disable_checkbox);
        Button cancelDialogBtn = alertDialog.findViewById(R.id.dialog_cancel_btn);
        Button rateBtn = alertDialog.findViewById(R.id.dialog_rate_btn);

        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
        SharedPreferences.Editor prefsEditor = sharedPreferences.edit();

        if (cancelDialogBtn != null && dialogDisableCheckBox != null) {
            cancelDialogBtn.setOnClickListener(view -> {
                prefsEditor.putBoolean(DISABLE_REQUEST_RATINGS, dialogDisableCheckBox.isChecked());
                prefsEditor.apply();
                alertDialog.cancel();
            });
        }

        if (rateBtn != null && dialogDisableCheckBox != null && ratingBar != null) {
            rateBtn.setOnClickListener(view -> {
                prefsEditor.putBoolean(DISABLE_REQUEST_RATINGS, dialogDisableCheckBox.isChecked());
                prefsEditor.apply();

                alertDialog.cancel();

                if (ratingBar.getRating() > 1) {
                    openPlayStore((Activity) context, context.getPackageName());
                } else {
                    mailUserFeedback((Activity) context);
                }
            });

            ratingBar.setOnRatingBarChangeListener((ratingBar1, v, b) -> {
                if (dialogMessage == null) {
                    return;
                }
                dialogMessage.setVisibility(View.VISIBLE);

                if (ratingBar.getRating() < 3) {
                    String message = "Not liking our app? \uD83E\uDD72";
                    dialogMessage.setText(message);
                } else if (ratingBar.getRating() < 4) {
                    String message = "Not satisfied with our app? \uD83E\uDD72";
                    dialogMessage.setText(message);
                } else {
                    String message = "We are happy you liked our app \uD83D\uDE03";
                    dialogMessage.setText(message);
                }
            });
        }
    }

    public static void initialize(Context context) {
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
        int launchCount = sharedPreferences.getInt(LAUNCH_COUNT, 1);
        boolean disableRequestRatings = sharedPreferences.getBoolean(DISABLE_REQUEST_RATINGS, false);

        if (launchCount > 1 && !disableRequestRatings) {
            Ratings.requestDialog(context);
        }

        SharedPreferences.Editor prefsEditor = sharedPreferences.edit();
        prefsEditor.putInt(LAUNCH_COUNT, launchCount + 1);
        prefsEditor.apply();
    }

    public static void openPlayStore(Activity activity, String packageName) {
        Uri uri = Uri.parse("http://play.google.com/store/apps/details?id=" + packageName);
        Intent openStore = new Intent(Intent.ACTION_VIEW, uri);

        openStore.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY |
                Intent.FLAG_ACTIVITY_MULTIPLE_TASK);

        try {
            activity.startActivity(openStore);
        } catch (ActivityNotFoundException ignored) {
            Log.d(TAG, "PlayStore not found.");
        }
    }

    public static void mailUserFeedback(Activity activity) {
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse("mailto:ngandcoofc@gmail.com"));
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Feedback about " + activity.getString(R.string.app_name));

        try {
            activity.startActivity(Intent.createChooser(emailIntent, "Send feedback"));
        } catch (Exception e) {
            Log.e(TAG, "No app found to handle email intent");
            Toast.makeText(activity, "No application found to send mail", Toast.LENGTH_LONG)
                    .show();
        }
    }
}
