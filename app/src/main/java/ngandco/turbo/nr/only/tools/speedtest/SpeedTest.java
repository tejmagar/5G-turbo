package ngandco.turbo.nr.only.tools.speedtest;

import java.io.IOException;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class SpeedTest {
    // Currently public api key from fast.com is used.
    // Change api url with compatible response to use custom speed test server.
    private static final String PUBLIC_SPEED_TEST_API = "https://api.fast.com/netflix/speedtest/v2?https=true&token=YXNkZmFzZGxmbnNkYWZoYXNkZmhrYWxm&urlCount=5";

    /**
     * Response from fast.com api.
     * @return responseText
     */
    public static String getSpeedTestInfo() {
        Request request = new Request.Builder()
                .url(PUBLIC_SPEED_TEST_API)
                .build();
        OkHttpClient client = new OkHttpClient();

        try (Response response = client.newCall(request).execute()) {

            if (response.code() != 200) {
                return null;
            }

            ResponseBody responseBody = response.body();

            if (responseBody != null) {
                return responseBody.string();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }
}
