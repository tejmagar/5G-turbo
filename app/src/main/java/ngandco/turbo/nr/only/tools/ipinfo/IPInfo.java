package ngandco.turbo.nr.only.tools.ipinfo;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Makes network request to free api of <a href="https://ipinfo.io">https://ipinfo.io</a>
 */
public class IPInfo {
    public static final String TAG = "IPInfo";

    private OnIPInfoListener onIPInfoListener = null;
    private Handler handler = null;

    public IPInfo() {}

    public IPInfo(OnIPInfoListener onIPInfoListener) {
        this.onIPInfoListener = onIPInfoListener;
        handler = new Handler(Looper.getMainLooper());
    }

    public HashMap<String, String> parseIPDetails(String response) {
        try {
            JSONObject jsonObject = new JSONObject(response);
            HashMap<String, String> details = new HashMap<>();

            Iterator<String> keys = jsonObject.keys();

            // Loops through each key, values and creates the HashMap.
            while (keys.hasNext()) {
                String key = keys.next();
                String value = jsonObject.getString(key);
                details.put(key, value);
            }

            return details;

        } catch (JSONException e) {
            e.printStackTrace();
            Log.e(TAG, "Failed to parse json received from ip info.");
            handler.post(onIPInfoListener::onFailed);
        }

        return null;
    }

    public String getResponse(String ipAddress) {
        String apiUrl = (ipAddress == null) ? "https://ipinfo.io/json/" : "https://ipinfo.io/"
                + ipAddress + "/json/";

        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
                .url(apiUrl)
                .build();

        // Enable clear text traffic
        try (Response response = client.newCall(request).execute()) {
            if (response.code() == 200) {
                if (response.body() != null) {
                    ResponseBody responseBody = response.body();
                    return responseBody.string();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            Log.e(TAG, "Failed to fetch response from https://ipinfo.io");
        }

        return null;
    }

    private void loadIPDetails(String ipAddress) {
        new Thread(() -> {
            String response = getResponse(ipAddress);
            if (response == null) {
                // Failed callback
                handler.post(onIPInfoListener::onFailed);
                return;
            }

            HashMap<String, String> details = parseIPDetails(response);

            if (details != null) {
                // Success callback
                handler.post(() -> onIPInfoListener.onSuccess(details));
            } else {
                // Failed callback
                handler.post(onIPInfoListener::onFailed);
            }
        }).start();
    }


    /**
     * For custom ip address
     *
     * @param ipAddress IP Address
     */
    public void get(String ipAddress) {
        loadIPDetails(ipAddress);
    }

    /**
     * For current IP Address
     */
    public void get() {
        loadIPDetails(null);
    }

}
