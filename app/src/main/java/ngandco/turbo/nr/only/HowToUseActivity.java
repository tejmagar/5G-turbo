package ngandco.turbo.nr.only;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class HowToUseActivity extends AppCompatActivity {
    ImageView back_btn;
    Button force_5g;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Hide getSupportActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        int statusBarColor = ContextCompat.getColor(this, R.color.dark_grey);
        // Set status bar color
        getWindow().setStatusBarColor(statusBarColor);

        //set content view
        setContentView(R.layout.activity_how_to_use);

//        main code
        back_btn = findViewById(R.id.back_btn);
        force_5g = findViewById(R.id.force_5g);

        back_btn.setOnClickListener(v -> {
            Intent intent = new Intent(HowToUseActivity.this, MainActivity.class);
            startActivity(intent);
        });

        force_5g.setOnClickListener(v -> showForceNetworkPopup());
    }

    private void showForceNetworkPopup() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
        builder.setTitle("WARNING")
                .setMessage("Please remember to revert your network mode back to normal mode (GSM/WCDMA/LTE) after use. " +
                        "As it may prevent you from receiving calls and sms.");

        builder.setPositiveButton("OK", (dialogInterface, i) -> {
            dialogInterface.cancel();
            Toast.makeText(this, "Proceeding to Force 4G/5G", Toast.LENGTH_SHORT).show();
            openPhoneInfoSettings();
        });

        builder.setNegativeButton("Close", (dialogInterface, i) -> dialogInterface.cancel());
        builder.show();
    }

    private void openPhoneInfoSettings() {
        try {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                intent.setClassName("com.android.phone", "com.android.phone.settings.RadioInfo");
            } else {
                intent.setClassName("com.android.settings", "com.android.settings.RadioInfo");
            }
            startActivity(intent);

        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), "This device is not supported", Toast.LENGTH_LONG).show();
        }
    }
}
