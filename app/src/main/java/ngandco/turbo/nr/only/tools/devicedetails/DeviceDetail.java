package ngandco.turbo.nr.only.tools.devicedetails;

public class DeviceDetail {
    private final String name;
    private final String  value;

    public DeviceDetail(String name, String value) {
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public String getValue() {
        return value;
    }
}
