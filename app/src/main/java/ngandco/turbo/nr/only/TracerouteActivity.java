package ngandco.turbo.nr.only;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

import ngandco.turbo.nr.only.adapters.TracerouteAdapter;
import ngandco.turbo.nr.only.tools.traceroute.OnTracerouteListener;
import ngandco.turbo.nr.only.tools.traceroute.Route;
import ngandco.turbo.nr.only.tools.traceroute.Traceroute;

public class TracerouteActivity extends AppCompatActivity implements OnTracerouteListener {

    private TracerouteAdapter tracerouteAdapter;
    private final ArrayList<Route> routeArrayList = new ArrayList<>();

    private Button tracerouteBtn;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_traceroute);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setElevation(0);
            App.setTransparentToolbar(this, getSupportActionBar());
        }

        TextInputEditText address = findViewById(R.id.traceroute_address);
        tracerouteBtn = findViewById(R.id.traceroute_btn);

        RecyclerView tracerouteView = findViewById(R.id.traceroute_list);
        tracerouteAdapter = new TracerouteAdapter(this, routeArrayList, route -> {
            Intent intent = new Intent(this, DeviceDetailsActivity.class);
            intent.putExtra("ip_address", route.ipAddress);
            intent.putExtra("external", true);
            startActivity(intent);
        });
        tracerouteView.setLayoutManager(new LinearLayoutManager(this));
        tracerouteView.setAdapter(tracerouteAdapter);

        Traceroute traceroute = new Traceroute(this);
        tracerouteBtn.setOnClickListener(v -> {
            if (address.getText() == null) {
                return;
            }

            String finalAddress = address.getText().toString();
            if (finalAddress.isEmpty()) {
                address.setError("Please specify domain or IP address");
                return;
            }

            tracerouteBtn.setText(getString(R.string.scanning));
            tracerouteBtn.setEnabled(false);
            routeArrayList.clear();

            finalAddress = finalAddress.replaceFirst("http://", "");
            finalAddress = finalAddress.replaceFirst("https://", "");
            traceroute.start(finalAddress, this);
        });
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void onRouteAdd(Route route) {
        routeArrayList.add(route);
        tracerouteAdapter.notifyDataSetChanged();
    }

    @Override
    public void onComplete(List<Route> routes) {
        tracerouteBtn.setEnabled(true);
        tracerouteBtn.setText(getString(R.string.traceroute));
    }

    @Override
    public void onFailed() {
        tracerouteBtn.setEnabled(true);
        tracerouteBtn.setText(getString(R.string.traceroute));
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
        }
        return super.onOptionsItemSelected(item);
    }

}
