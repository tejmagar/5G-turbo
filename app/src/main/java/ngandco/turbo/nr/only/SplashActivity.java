package ngandco.turbo.nr.only;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.app.ActivityManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.WindowManager;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.Nullable;

public class SplashActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Check if this is a fresh launch or app resuming
        if (savedInstanceState != null) {
            // App is resuming, go directly to MainActivity
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            finish();
            return;
        }
        
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_splash);

        ProgressBar progressBar = findViewById(R.id.progressBar);
        TextView progressText = findViewById(R.id.progressText);
        Handler handler = new Handler(Looper.getMainLooper());
        final int[] progress = {0};
        final int delay = 15; // ms per increment
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                if (progress[0] <= 100) {
                    progressBar.setProgress(progress[0]);
                    progressText.setText(progress[0] + "%");
                    
                    // Change progress bar color based on progress level
                    if (progress[0] < 30) {
                        // Red for low progress (0-29%)
                        progressBar.setProgressDrawable(getResources().getDrawable(R.drawable.red_progress_bar));
                    } else if (progress[0] < 70) {
                        // Yellow for middle progress (30-69%)
                        progressBar.setProgressDrawable(getResources().getDrawable(R.drawable.yellow_progress_bar));
                    } else {
                        // Green for high progress (70-100%)
                        progressBar.setProgressDrawable(getResources().getDrawable(R.drawable.green_progress_bar));
                    }
                    
                    progress[0]++;
                    handler.postDelayed(this, delay);
                } else {
                    startActivity(new Intent(SplashActivity.this, MainActivity.class));
                    finish();
                }
            }
        };
        handler.post(runnable);
    }
    

}
