package ngandco.turbo.nr.only.tools.traceroute;

import java.util.List;


public interface OnTracerouteListener {
    void onRouteAdd(Route route);
    void onComplete(List<Route> routes);
    void onFailed();
}
