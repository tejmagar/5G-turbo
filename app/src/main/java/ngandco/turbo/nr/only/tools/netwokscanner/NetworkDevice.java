package ngandco.turbo.nr.only.tools.netwokscanner;

public class NetworkDevice {
    private final String ipAddress;
    private String hostName;
    private boolean router = false;
    private boolean currentDevice = false;

    public NetworkDevice(String ipAddress, String hostName) {
        this.ipAddress = ipAddress;
        this.hostName = hostName;
    }

    public void setHostName(String hostName) {
        this.hostName = hostName;
    }

    public void setRouter(boolean bool) {
        this.router = bool;
    }

    public void setCurrentDevice(boolean currentDevice) {
        this.currentDevice = currentDevice;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public String getHostName() {
        return hostName;
    }

    public boolean isRouter() {
        return router;
    }

    public boolean isCurrentDevice() {
        return currentDevice;
    }
}
