package ngandco.turbo.nr.only;

import android.annotation.SuppressLint;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.widget.FrameLayout;
import android.widget.TextView;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import ngandco.turbo.nr.only.adapters.DeviceDetailsAdapter;
import ngandco.turbo.nr.only.tools.devicedetails.DeviceDetail;
import ngandco.turbo.nr.only.tools.ipinfo.IPInfo;
import ngandco.turbo.nr.only.tools.ipinfo.OnIPInfoListener;

public class DeviceDetailsActivity extends AppCompatActivity {
    private static final String TAG = "DeviceDetailsActivity";
    private final List<DeviceDetail> deviceDetailArrayList = new ArrayList<>();

    private DeviceDetailsAdapter deviceDetailsAdapter;
    private LinearLayout loadingArea;
    private LinearLayout contentArea;

    private String localIp;
    private String gatewayIp;

    private boolean isExternal;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_device_details);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setElevation(0);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            App.setTransparentToolbar(this, getSupportActionBar());
        }

        if (!App.isNetworkConnected(this)) {
            finish();
            return;
        }

        localIp = getIntent().getStringExtra("ip_address");

        // isExternal means user is not trying to see his own ip address, instead IP address of
        // connected device.
        isExternal = getIntent().getBooleanExtra("external", false);

        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);

        if (localIp == null) {
            if (App.getNetworkType(this) == ConnectivityManager.TYPE_WIFI) {
                long ip = wifiManager.getDhcpInfo().ipAddress;
                localIp = Utils.parseIpAddress(ip);
            } else {
                // Fallback ip address value for other type of network.
                localIp = "-";
            }
        }

        long gateway = wifiManager.getDhcpInfo().gateway;

        // Gateway is 0 if no value.
        gatewayIp = (gateway == 0) ? "-" : Utils.parseIpAddress(gateway);
        loadingArea = findViewById(R.id.loading_area);
        contentArea = findViewById(R.id.content_area);
        contentArea.setVisibility(View.GONE);

        RecyclerView deviceDetails = findViewById(R.id.device_details);
        deviceDetailsAdapter = new DeviceDetailsAdapter(this, deviceDetailArrayList, () -> {
            // Handle click item here, like copying to clipboard.
        });

        deviceDetails.setLayoutManager(new LinearLayoutManager(this));
        deviceDetails.setAdapter(deviceDetailsAdapter);

        // Display user IP address details.
        displayIPDetails();
    }


    /**
     * Displays user's IPAddress information.
     */
    private void displayIPDetails() {
        IPInfo ipInfo = new IPInfo(new OnIPInfoListener() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onSuccess(HashMap<String, String> details) {
                loadingArea.setVisibility(View.GONE);
                contentArea.setVisibility(View.VISIBLE);

                for (String key : details.keySet()) {
                    String value = details.get(key);

                    if (key.equals("readme")) {
                        continue;
                    }

                    String begin = key.substring(0, 1).toUpperCase();
                    String last = key.substring(1);
                    String firstUppercase = begin + last;

                    deviceDetailArrayList.add(new DeviceDetail(firstUppercase, value));
                }

                if (!isExternal) {
                    deviceDetailArrayList.add(new DeviceDetail("Local Ip", localIp));
                    deviceDetailArrayList.add(new DeviceDetail("Gateway", gatewayIp));
                }

                deviceDetailsAdapter.notifyDataSetChanged();
            }

            @Override
            public void onFailed() {
                loadingArea.setVisibility(View.GONE);
                contentArea.setVisibility(View.VISIBLE);
                Toast.makeText(getApplicationContext(), "Failed to fetch", Toast.LENGTH_SHORT).show();
            }
        });

        if (isExternal) {
            ipInfo.get(localIp);
        } else {
            ipInfo.get();
        }
    }

    /**
     * Get the native ad unit ID for device details
     */
    private String getNativeAdUnitId() {
        String adUnitId = getString(R.string.device_details_banner);
        Log.d(TAG, "Using ad unit ID: " + adUnitId);
        return adUnitId;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
        }
        return super.onOptionsItemSelected(item);
    }
}
