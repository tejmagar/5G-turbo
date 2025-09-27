package ngandco.turbo.nr.only.tools.speedtest;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides server information from
 */
public class ServersInfo {
    public static final String TAG = "ServersInfo";

    public static void findServers(OnAvailableServersListener onAvailableServersListener) {
        Handler handler = new Handler(Looper.getMainLooper());

        new Thread(() -> {
            List<Target> targetList = new ArrayList<>();

            // Loads server information containing information about self ip address and available target servers.
            String json = SpeedTest.getSpeedTestInfo();

            if (json == null) {
                handler.post(onAvailableServersListener::onFailed);
                return;
            }

            try {
                JSONObject jsonObject = new JSONObject(json);

                JSONObject client = jsonObject.getJSONObject("client");
                String clientIpAddress = client.getString("ip");

                JSONObject location = client.getJSONObject("location");
                String city = location.getString("city");
                String country = location.getString("country");

                JSONArray targets = jsonObject.getJSONArray("targets");

                JSONObject targetObject, locationObject;

                String url, targetCity, targetCountry;

                Target target;

                for (int i = 0; i < targets.length(); i++) {
                    targetObject = targets.getJSONObject(i);
                    url = targetObject.getString("url");

                    locationObject = targetObject.getJSONObject("location");
                    targetCity = locationObject.getString("city");
                    targetCountry = locationObject.getString("country");

                    target = new Target(url, targetCity, targetCountry);
                    targetList.add(target);
                }

                Servers servers = new Servers(clientIpAddress, city, country, targetList);
                handler.post(() -> onAvailableServersListener.onFound(servers));
                return;

            } catch (JSONException e) {
                Log.e(TAG, "Failed to load servers information");
                e.printStackTrace();
            }

            handler.post(onAvailableServersListener::onFailed);
        }).start();
    }
}
