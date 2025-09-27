package ngandco.turbo.nr.only.tools.netwokscanner;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import java.io.IOException;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import ngandco.turbo.nr.only.App;
import ngandco.turbo.nr.only.Utils;

public class NetworkScanner {
    private static final int REFRESH_COUNT = 3;
    private int timeout  = 3000;

    private final Context context;
    private final OnNetworkScanListener onNetworkScanListener;
    private final Handler handler;

    private final HashMap<String, NetworkDevice> networkDeviceHashMap = new HashMap<>();
    private final ArrayList<NetworkDevice> networkDevices = new ArrayList<>();

    private String gatewayAddress;
    private String deviceIpAddress;

    private boolean running = false;

    public NetworkScanner(Context context, OnNetworkScanListener onNetworkScanListener) {
        this.context = context;
        this.onNetworkScanListener = onNetworkScanListener;
        handler = new Handler(Looper.getMainLooper());
    }

    public void setTimeout(int timeout) {
        this.timeout = timeout;
    }

    public void scan() {
        if (running) {
            return;
        }

        networkDeviceHashMap.clear();
        networkDevices.clear();

        new Thread(() -> start(context, onNetworkScanListener)).start();
    }

    private void start(Context context, OnNetworkScanListener onNetworkScanListener) {
        if (!App.isNetworkConnected(context) && App.getNetworkType(context) != ConnectivityManager.TYPE_WIFI) {
            handler.post(onNetworkScanListener::onFailed);
            return;
        }

        running = true;

        ExecutorService executorService = Executors.newFixedThreadPool(255);

        WifiManager wifiManager = (WifiManager) context.getApplicationContext()
                .getSystemService(Context.WIFI_SERVICE);
        long gateway = wifiManager.getDhcpInfo().gateway;
        gatewayAddress = Utils.parseIpAddress(gateway);

        long currentAddress = wifiManager.getDhcpInfo().ipAddress;
        deviceIpAddress = Utils.parseIpAddress(currentAddress);

        if (gatewayAddress == null) {
            handler.post(onNetworkScanListener::onFailed);
            return;
        }

        int lastIndex = gatewayAddress.lastIndexOf(".");
        String prefix = gatewayAddress.substring(0, lastIndex + 1);

        // Tries to scan multiple times before returning final result.
        for (int i = 0; i < REFRESH_COUNT; i++) {
            for (int j = 0; j < 255; j++) {
                String ipAddress = prefix + j;

                executorService.execute(new PingTask(ipAddress));
            }
        }

        executorService.shutdown();

        try {
            boolean executed = executorService.awaitTermination(5, TimeUnit.MINUTES);

            if (executed) {
                // Convert to array list

                for (String key : networkDeviceHashMap.keySet()) {
                    NetworkDevice networkDevice = networkDeviceHashMap.get(key);
                    networkDevices.add(networkDevice);
                }

                handler.post(() -> onNetworkScanListener.onComplete(networkDevices));
            } else {
                handler.post(onNetworkScanListener::onFailed);
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        running = false;
    }

    class PingTask implements Runnable {
        String currentIpAddress;

        public PingTask(String ipAddress) {
            this.currentIpAddress = ipAddress;
        }

        @Override
        public void run() {
            try {
                InetAddress inetAddress = InetAddress.getByName(currentIpAddress);

                if (inetAddress.isReachable(timeout)) {
                    NetworkDevice networkDevice = new NetworkDevice(currentIpAddress, inetAddress.getHostName());

                    if (!networkDeviceHashMap.containsKey(currentIpAddress)) {
                        networkDeviceHashMap.put(currentIpAddress, networkDevice);

                        if (networkDevice.getHostName().equals(networkDevice.getIpAddress())) {
                            networkDevice.setHostName("Generic");
                        }

                        if (currentIpAddress.equals(gatewayAddress)) {
                            networkDevice.setRouter(true);
                            networkDevice.setHostName(networkDevice.getHostName().
                                    equals("Generic") ? "Router" : networkDevice.getHostName() + " (Router)");
                        }

                        if (currentIpAddress.equals(deviceIpAddress)) {
                            networkDevice.setHostName(Build.MODEL + " (Your Device)");
                            networkDevice.setCurrentDevice(true);
                        }

                        handler.post(() -> onNetworkScanListener.onDeviceFound(networkDevice));
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
