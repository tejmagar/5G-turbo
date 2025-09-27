package ngandco.turbo.nr.only.tools.speedtest;

public class Target {
    private final String url;
    private final String city;
    private final String country;

    public Target(String url, String city, String country) {
        this.url = url;
        this.city = city;
        this.country = country;
    }

    public String getUrl() {
        return url;
    }

    public String getCity() {
        return city;
    }

    public String getCountry() {
        return country;
    }
}
