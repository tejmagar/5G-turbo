package ngandco.turbo.nr.only;

import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.lifecycle.ViewModelProvider;

import com.github.anastr.speedviewlib.TubeSpeedometer;

import java.math.BigDecimal;
import java.util.ArrayList;

import fr.bmartel.speedtest.SpeedTestReport;
import ngandco.turbo.nr.only.tools.speedtest.OnAvailableServersListener;
import ngandco.turbo.nr.only.tools.speedtest.OnSpeedTestListener;
import ngandco.turbo.nr.only.tools.speedtest.Servers;
import ngandco.turbo.nr.only.tools.speedtest.ServersInfo;
import ngandco.turbo.nr.only.tools.speedtest.SpeedTestTask;
import ngandco.turbo.nr.only.tools.speedtest.SpeedTestViewModel;
import ngandco.turbo.nr.only.tools.speedtest.Target;
import ngandco.turbo.nr.only.tools.speedtest.Units;

public class SpeedTestActivity extends AppCompatActivity implements OnSpeedTestListener {
    private static final String TAG = "SpeedTestActivity";
    private OnSpeedTestListener onSpeedTestListener;

    private final ArrayList<String> targetServersStringList = new ArrayList<>();
    private final ArrayList<Target> targetsServersList = new ArrayList<>();

    private int currentServerSelectionIndex = 0;

    SpeedTestViewModel speedTestViewModel;

    private CardView resultView;
    private Button speedTestRestartButton;
    private TubeSpeedometer speedView;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_speed_test);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setElevation(0);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            App.setTransparentToolbar(this, getSupportActionBar());
        }

        speedTestViewModel = new ViewModelProvider(this).get(SpeedTestViewModel.class);

        speedView = findViewById(R.id.speed_test_view);
        // TubeSpeedometer does not use sections like SpeedView, so skip section color setup.
        speedView.setWithTremble(false);

        speedTestRestartButton = findViewById(R.id.speed_test_restart_button);

        Spinner serversListDropdown = findViewById(R.id.speed_test_servers);
        ArrayAdapter<String> serversAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, targetServersStringList);
        serversListDropdown.setAdapter(serversAdapter);

        serversListDropdown.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                // Specify selected server by index.
                currentServerSelectionIndex = i;
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });


        Button speedTestRestartButton = findViewById(R.id.speed_test_restart_button);
        TextView speedTestClientAddressInfo = findViewById(R.id.speed_test_client_address_info);

        speedTestRestartButton.setOnClickListener(view -> startTest());

        onSpeedTestListener = this;

        speedView.setWithTremble(false);
        // Do not set max speed here; use value from XML (999) as default.

        speedTestViewModel.getCurrentSpeed().observe(this,
                speed -> {
                    if (speed > speedView.getMaxSpeed()) {
                        int newMaxSpeedValue = Units.roundNearestHundred(speed);
                        speedView.setMaxSpeed(newMaxSpeedValue);
                    }

                    speedView.setSpeedAt(speed);
                });

        speedTestViewModel.getCurrentIpAddress().observe(this,
                speedTestClientAddressInfo::setText);

        // Observes for available target servers to speed test.
        speedTestViewModel.getTargetServers().observe(this, targetServers -> {
            targetServersStringList.clear();
            targetsServersList.clear();

            targetsServersList.addAll(targetServers);

            for (Target target : targetServers) {
                // Construct server location title.
                targetServersStringList.add(target.getCountry() + ", " + target.getCity());
            }

            serversAdapter.notifyDataSetChanged();
        });

        TextView speedTestProgressStatus = findViewById(R.id.speed_test_progress_status);
        speedTestViewModel.getSpeedTestStatus().observe(this,
                speedTestProgressStatus::setText);

        TextView speedTestDownloadSpeed = findViewById(R.id.speed_test_download_speed);
        speedTestViewModel.getDownloadSpeed().observe(this,
                speedTestDownloadSpeed::setText);

        TextView speedTestUploadSpeed = findViewById(R.id.speed_test_upload_speed);
        speedTestViewModel.getUploadSpeed().observe(this,
                speedTestUploadSpeed::setText);

        LinearLayout serverInfo = findViewById(R.id.server_info);
        speedTestViewModel.getTargetServersVisibility().observe(this,
                aBoolean -> serverInfo.setVisibility(aBoolean ? View.VISIBLE : View.GONE));

        resultView = findViewById(R.id.result_view);
        speedTestViewModel.getResultAndRestartBtnVisibility().observe(this, aBoolean -> {
            if (aBoolean) {
                resultView.setVisibility(View.VISIBLE);
                speedTestRestartButton.setVisibility(View.VISIBLE);
            } else {
                resultView.setVisibility(View.GONE);
                speedTestRestartButton.setVisibility(View.GONE);
            }
        });

        serverInfo.setVisibility(View.GONE);
        resultView.setVisibility(View.GONE);
        speedTestRestartButton.setVisibility(View.GONE);

        setAvailableServers();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
        }
        return super.onOptionsItemSelected(item);
    }

    private void startTest() {
        if (targetsServersList.isEmpty()) {
            return;
        }

        resultView.setVisibility(View.GONE);
        speedTestRestartButton.setVisibility(View.GONE);
        speedView.setWithTremble(true);

        speedTestViewModel.getSpeedTestStatus().setValue("Checking download speed...");

        SpeedTestTask.startMeasuring(targetsServersList.get(currentServerSelectionIndex),
                this);
    }

    private void setAvailableServers() {
        ServersInfo.findServers(new OnAvailableServersListener() {
            @Override
            public void onFound(Servers servers) {
                speedTestViewModel.getCurrentIpAddress().setValue("Your current IP Address is "
                        + servers.getClientIpAddress());
                speedTestViewModel.getTargetServersVisibility().setValue(true);
                speedTestViewModel.getTargetServers().setValue(servers.getTargets());

                startTest();
            }

            @Override
            public void onFailed() {
                speedTestViewModel.getTargetServersVisibility().setValue(false);

                onSpeedTestListener.onSpeedTestFailed();
                speedTestViewModel.getCurrentIpAddress().setValue("Failed to connect server");
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        SpeedTestTask.stop();
    }

    @Override
    public void onSpeedTestFailed() {
        speedView.setWithTremble(false);
        resultView.setVisibility(View.GONE);
        speedTestViewModel.getSpeedTestStatus().setValue("Speed test failed");
        speedTestViewModel.getTargetServersVisibility().setValue(true);
        speedTestRestartButton.setVisibility(View.VISIBLE);
    }

    @Override
    public void onSpeedUpdate(BigDecimal bits) {
        float speed = Units.getParsedSpeed(bits);
        speedTestViewModel.getCurrentSpeed().setValue(speed);
    }

    @Override
    public void onFinished(SpeedTestReport speedTestReport, boolean isUpload) {
        // First download speed is tested, and then upload speed.
        if (isUpload) {
            speedTestViewModel.getSpeedTestStatus().setValue(null);
            speedView.setWithTremble(false);
        } else {
            speedTestViewModel.getSpeedTestStatus().setValue("Checking upload speed...");
        }

        Float speed = Units.getParsedSpeed(speedTestReport.getTransferRateBit());

        if (isUpload) {
            // Display speed test result.
            speedTestViewModel.getCurrentSpeed().setValue(0.0f);
            speedTestViewModel.getUploadSpeed().setValue(speed + " Mbps");
            speedTestViewModel.getTargetServersVisibility().setValue(true);
            speedTestViewModel.getResultAndRestartBtnVisibility().setValue(true);
        } else {
            speedTestViewModel.getDownloadSpeed().setValue(speed + " Mbps");
        }
    }
}
