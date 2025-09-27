package ngandco.turbo.nr.only.tools.speedtest;

import androidx.annotation.NonNull;

import java.util.List;

public class Servers {
    private final String clientIpAddress;
    private final String city;
    private final String country;
    private final List<Target> targets;

    public Servers(String clientIpAddress, String city, String country, List<Target> targets) {
        this.clientIpAddress = clientIpAddress;
        this.city = city;
        this.country = country;
        this.targets = targets;
    }

    @NonNull
    public String getClientIpAddress() {
        return clientIpAddress;
    }

    @NonNull
    public String getCity() {
        return city;
    }

    @NonNull
    public String getCountry() {
        return country;
    }

    @NonNull
    public List<Target> getTargets() {
        return targets;
    }
}
