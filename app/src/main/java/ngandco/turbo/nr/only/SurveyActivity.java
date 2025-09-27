package ngandco.turbo.nr.only;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.PreferenceManager;

public class SurveyActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_survey);

        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        Button eventSwitch4gBtn = findViewById(R.id.event_switch_4g_btn);
        eventSwitch4gBtn.setOnClickListener(view -> {
            editor.putString("preferred_network_type", "4G").apply();

            Bundle bundle = new Bundle();
            bundle.putString("type", "4G");
            finish();
        });

        Button eventSwitch5gBtn = findViewById(R.id.event_switch_5g_btn);
        eventSwitch5gBtn.setOnClickListener(view -> {
            editor.putString("preferred_network_type", "5G").apply();

            Bundle bundle = new Bundle();
            bundle.putString("type", "4G");
            finish();
        });
    }
}
