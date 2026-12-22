package com.emode.common.utils.http;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.UnknownHostException;
import java.util.Enumeration;

public class IPUtils {

    private IPUtils() {
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(IPUtils.class);

    private static final String UNKNOWN = "unknown";

    public static String getIp() {
        String ip = getLocalIp();
        if (ip == null || ip.isEmpty()) {
            ip = getLocalIp2();
        }
        return ip;
    }

    private static String getLocalIp() {
        try {
            Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces();
            while (en.hasMoreElements()) {
                NetworkInterface networkInterface = en.nextElement();
                Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress address = addresses.nextElement();
                    if (!address.isLoopbackAddress() && !address.isLinkLocalAddress() && !address.isSiteLocalAddress()) {
                        String ipAddress = address.getHostAddress();
                        LOGGER.info("获取到的IP为【{}】", ipAddress);
                        return ipAddress;
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.error("getLocalIP1 获取IP报错", e);
        }
        return null;
    }

    public static String getLocalIp2() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            LOGGER.error("getLocalIp2 获取IP报错", e);
        }
        return null;
    }


    public static String getServerIP() {
        InetAddress[] inetAdds;
        String serverIP = null;
        try {
            inetAdds = InetAddress.getAllByName(InetAddress.getLocalHost().getHostName());
            for (int i = 0; i < inetAdds.length; i++) {
                serverIP = inetAdds[i].getHostAddress();
            }

        } catch (UnknownHostException e) {
            LOGGER.error("读取IP地址异常", e);
        }
        return serverIP;
    }


    public static String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isEmpty() && !UNKNOWN.equalsIgnoreCase(ip)) {
            // 多个IP时取第一个
            if (ip.contains(",")) {
                ip = ip.split(",")[0];
            }
        } else {
            ip = request.getHeader("Proxy-Client-IP");
        }

        if (ip == null || ip.isEmpty() || UNKNOWN.equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }

        if (ip == null || ip.isEmpty() || UNKNOWN.equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        return ip;
    }
}
