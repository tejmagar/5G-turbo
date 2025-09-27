package ngandco.turbo.nr.only.tools.ipinfo;

import java.util.HashMap;

public interface OnIPInfoListener {
    void onSuccess(HashMap<String, String> details);
    void onFailed();
}
