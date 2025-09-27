package ngandco.turbo.nr.only;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

import ngandco.turbo.nr.only.adapters.DataUsageAdapter;
import ngandco.turbo.nr.only.service.SpeedMonitorService;
import ngandco.turbo.nr.only.tools.netwokscanner.measure.DataUsageItem;
import ngandco.turbo.nr.only.tools.netwokscanner.measure.SpeedUtils;

import android.widget.FrameLayout;
import android.widget.TextView;
import android.util.Log;
import android.view.View;

public class DataUsageActivity extends AppCompatActivity {
    private static final String TAG = "DataUsageActivity";
    private final List<DataUsageItem> dataUsageItems = new ArrayList<>();


    @SuppressLint("NotifyDataSetChanged")
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data_usage);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setElevation(0);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            App.setTransparentToolbar(this, getSupportActionBar());
        }

        RecyclerView dataUsageList = findViewById(R.id.data_usage_list);
        DataUsageAdapter dataUsageAdapter = new DataUsageAdapter(this, dataUsageItems);
        dataUsageList.setLayoutManager(new LinearLayoutManager(this));
        dataUsageList.setAdapter(dataUsageAdapter);

        // Data unit conversion class.
        SpeedUtils speedUtils = new SpeedUtils();

        App.getDatabase(this).dataUsageDao().getAll().observe(this, dataUsageItems -> {
            this.dataUsageItems.clear();

            for (DataUsageItem dataUsageItem : dataUsageItems) {
                // Doing unit conversions.
                speedUtils.setData(dataUsageItem.wifiBytesUsage);
                dataUsageItem.wifiUsageFormatted = speedUtils.getSpeedFormatted() + " " +
                        speedUtils.getUnit();

                speedUtils.setData(dataUsageItem.mobileBytesUsage);
                dataUsageItem.mobileUsageFormatted = speedUtils.getSpeedFormatted() + " " +
                        speedUtils.getUnit();

                // Doing unit conversions.
                speedUtils.setData(dataUsageItem.wifiBytesUsage + dataUsageItem.mobileBytesUsage);
                dataUsageItem.totalUsageFormatted = speedUtils.getSpeedFormatted() + " " +
                        speedUtils.getUnit();
                this.dataUsageItems.add(dataUsageItem);
            }
            dataUsageAdapter.notifyDataSetChanged();
        });

        if (!App.isNotificationRunning(this)) {
            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);

            builder.setTitle("NOTICE")
                    .setMessage("Please turn on notifications for the speed indicator to track your data usage details.")
                    .setNegativeButton("Continue", (dialogInterface, i) -> dialogInterface.cancel())
                    .setPositiveButton("Turn On", (dialogInterface, i) -> {
                        Intent intent = new Intent(this, SpeedMonitorService.class);
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            startForegroundService(intent);
                        } else {
                            startService(intent);
                        }
                    });

            androidx.appcompat.app.AlertDialog dialog = builder.create();
            dialog.show();

            Button positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            positiveButton.setTextColor(Color.GREEN);

            Button negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            negativeButton.setTextColor(Color.parseColor("#9E9E9E"));
        }
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.data_usage, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
        } else if (item.getItemId() == R.id.reset_data_usage) {

            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);

            builder.setTitle("Alert")
                    .setMessage("Are you sure you want to reset your data usage?")
                    .setNegativeButton("Cancel", (dialogInterface, i) -> dialogInterface.cancel())
                    .setPositiveButton("Reset", (dialogInterface, i) -> {
                        // Delete data usage information.
                        new Thread(() -> {
                            for (DataUsageItem dataUsageItem : dataUsageItems) {
                                App.getDatabase(getApplicationContext()).dataUsageDao().delete(dataUsageItem);
                            }

                            runOnUiThread(() -> Toast.makeText(getApplicationContext(), "Data Usage reset successful", Toast.LENGTH_SHORT).show());
                        }).start();
                    });

            androidx.appcompat.app.AlertDialog dialog = builder.create();
            dialog.show();

            Button positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            positiveButton.setTextColor(Color.RED);

            Button negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            negativeButton.setTextColor(Color.GRAY);
        }
        return super.onOptionsItemSelected(item);
    }
}
