package ngandco.turbo.nr.only;


import android.util.Log;

import org.apache.commons.lang3.ArrayUtils;

import java.math.BigInteger;
import java.net.InetAddress;
import java.net.UnknownHostException;

public class Utils {
    public static final String TAG = "Utils";

    /**
     * Converts long type of IP Address value to representable string format.
     *
     * @param ip - IpAddress long format
     * @return ipAddress
     */
    public static String parseIpAddress(long ip) {
        try {
            byte[] byteAddress = BigInteger.valueOf(ip).toByteArray();
            ArrayUtils.reverse(byteAddress);
            return InetAddress.getByAddress(byteAddress).getHostAddress();
        } catch (UnknownHostException e) {
            Log.e(TAG, "Host not found.");
        }

        return null;
    }
}