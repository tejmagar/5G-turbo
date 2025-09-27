package ngandco.turbo.nr.only.tools.traceroute;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import ngandco.turbo.nr.only.App;
import ngandco.turbo.nr.only.tools.ipinfo.IPInfo;


/**
 * Traceroute implementation using ping command.
 */
public class Traceroute {
    public static final String TAG = "Traceroute";
    private final Context context;

    private final int ttl = 64;
    private boolean isRunning = false;

    private static final String UNKNOWN_HOST_PREFIX = "ping: unknown host";

    private final Pattern routePattern;
    private final Pattern ipAddressPattern;

    private final Handler handler;
    private String lastRoute;

    private final List<Route> routes = new ArrayList<>();

    public Traceroute(Context context) {
        this.context = context;

        handler = new Handler(Looper.getMainLooper());
        routePattern = Pattern.compile("(From|from)(.*?):");
        ipAddressPattern = Pattern.compile("[(](.*?)[)]");
    }

    private Route parseRoute(String response) {
        Matcher routeMatcher = routePattern.matcher(response);

        if (routeMatcher.find()) {
            Route route = new Route();
            route.rawAddress = routeMatcher.group(2);

            if (route.rawAddress != null) {
                Matcher ipAddressMatcher = ipAddressPattern.matcher(route.rawAddress);

                if (ipAddressMatcher.find()) {
                    route.ipAddress = ipAddressMatcher.group(1);
                } else {
                    route.ipAddress = route.rawAddress;
                }
            }

            return route;
        }

        return null;
    }

    public void start(String target, OnTracerouteListener onTracerouteListener) {
        if (isRunning || !App.isNetworkConnected(context)) {
            onTracerouteListener.onFailed();
            return;
        }

        isRunning = true;
        routes.clear();

        new Thread(() -> {
            ExecutorService executorService = Executors.newSingleThreadExecutor();
            TraceroutePing ping;

            String result;

            for (int i = 0; i < ttl; i++) {
                ping = new TraceroutePing(target, i + 1);
                Future<String> future = executorService.submit(ping);
                try {
                    result = future.get();
                    if (result == null) {
                        return;
                    }

                    if (result.equals(UNKNOWN_HOST_PREFIX)) {
                        isRunning = false;
                        handler.post(onTracerouteListener::onFailed);
                        return;
                    }

                    // Extracts route from raw ping command.
                    Route route = parseRoute(result);
                    if (route == null) {
                        continue;
                    }

                    if (route.rawAddress.equals(lastRoute)) {
                        isRunning = false;
                        handler.post(() -> onTracerouteListener.onComplete(routes));
                        continue;
                    }

                    // Extracts ip information country and org from the ping with IPInfo instance.
                    IPInfo ipInfo = new IPInfo();
                    String responseText = ipInfo.getResponse(route.ipAddress);
                    if (responseText != null) {
                        HashMap<String, String> map = ipInfo.parseIPDetails(responseText);
                        if (map.containsKey("country")) {
                            route.countryCode = map.get("country");
                        }

                        if (map.containsKey("org")) {
                            route.organization = map.get("org");
                        }
                    }

                    routes.add(route);

                    handler.post(() -> onTracerouteListener.onRouteAdd(route));
                    lastRoute = route.rawAddress;
                } catch (ExecutionException | InterruptedException e) {
                    Log.e(TAG, "Failed to traceroute");
                    e.printStackTrace();
                }
            }

            executorService.shutdown();

            isRunning = false;
            handler.post(() -> onTracerouteListener.onComplete(routes));
        }).start();
    }


    static class TraceroutePing implements Callable<String> {
        private final String target;
        private final int ttl;

        public TraceroutePing(String target, int ttl) {
            this.target = target;
            this.ttl = ttl;
        }

        @Override
        public String call() throws Exception {
            Process process = Runtime.getRuntime().exec("ping -c 1 -w 1 -t " + ttl + " " + target);

            process.waitFor();

            int exitCode = process.exitValue();

            InputStream inputStream;

            if (exitCode == 2) {
                // Ping command failed.
                inputStream = process.getErrorStream();
            } else {
                // Ping command success.
                inputStream = process.getInputStream();
            }

            InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
            BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

            String line;

            // Extracts host information from raw ping result.
            while ((line = bufferedReader.readLine()) != null) {
                if (line.startsWith(UNKNOWN_HOST_PREFIX)) {
                    return UNKNOWN_HOST_PREFIX;
                }

                if (line.contains("From") || line.contains("from")) {
                    return line;
                }
            }

            bufferedReader.close();
            inputStreamReader.close();
            inputStream.close();

            return null;
        }
    }
}
