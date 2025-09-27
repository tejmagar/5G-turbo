package ngandco.turbo.nr.only.service;


import ngandco.turbo.nr.only.tools.netwokscanner.measure.OnSpeedMonitor;
import ngandco.turbo.nr.only.tools.netwokscanner.measure.SpeedMonitor;

public class SingletonSpeedMonitor {
    private static SpeedMonitor speedMonitor;
    public static long wifiUsage, mobileUsage;

    public static void on(OnSpeedMonitor onSpeedMonitor) {
        if (speedMonitor == null) {
            speedMonitor = new SpeedMonitor(onSpeedMonitor);
        }
    }

    public static SpeedMonitor getInstance() {
        return speedMonitor;
    }
}
