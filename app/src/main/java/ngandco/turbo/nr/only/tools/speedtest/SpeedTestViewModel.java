package ngandco.turbo.nr.only.tools.speedtest;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;


public class SpeedTestViewModel extends ViewModel {

    private final MutableLiveData<Float> currentSpeed;
    private final MutableLiveData<String> currentIpAddress;
    private final MutableLiveData<List<Target>> targetServers;
    private final MutableLiveData<String> speedTestStatus;
    private final MutableLiveData<String> downloadSpeed;
    private final MutableLiveData<String> uploadSpeed;
    private final MutableLiveData<Boolean> targetServersVisibility;
    private final MutableLiveData<Boolean> resultAndRestartBtnVisibility;

    public SpeedTestViewModel() {
        currentSpeed = new MutableLiveData<>();
        currentIpAddress = new MutableLiveData<>();
        targetServers = new MutableLiveData<>();
        speedTestStatus = new MutableLiveData<>();
        downloadSpeed = new MutableLiveData<>();
        uploadSpeed = new MutableLiveData<>();
        targetServersVisibility = new MutableLiveData<>();
        resultAndRestartBtnVisibility = new MutableLiveData<>();
    }

    public MutableLiveData<Float> getCurrentSpeed() {
        return currentSpeed;
    }

    public MutableLiveData<String> getCurrentIpAddress() {
        return currentIpAddress;
    }

    public MutableLiveData<List<Target>> getTargetServers() {
        return targetServers;
    }

    public MutableLiveData<String> getSpeedTestStatus() {
        return speedTestStatus;
    }

    public MutableLiveData<String> getDownloadSpeed() {
        return downloadSpeed;
    }

    public MutableLiveData<String> getUploadSpeed() {
        return uploadSpeed;
    }

    public MutableLiveData<Boolean> getTargetServersVisibility() {
        return targetServersVisibility;
    }

    public MutableLiveData<Boolean> getResultAndRestartBtnVisibility() {
        return resultAndRestartBtnVisibility;
    }
}