package ngandco.turbo.nr.only.tools.speedtest;

public interface OnAvailableServersListener {
    void onFound(Servers servers);
    void onFailed();
}
