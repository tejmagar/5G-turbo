package ngandco.turbo.nr.only.tools.netwokscanner;

import java.util.ArrayList;

public interface OnNetworkScanListener {
    void onDeviceFound(NetworkDevice networkDevice);
    void onComplete(ArrayList<NetworkDevice> networkDevices);
    void onFailed();
}
