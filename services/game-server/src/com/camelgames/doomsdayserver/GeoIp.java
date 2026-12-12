package com.camelgames.doomsdayserver;

import java.io.File;
import java.io.IOException;
import java.net.InetAddress;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.base.Strings;
import com.maxmind.geoip2.DatabaseReader;
import com.maxmind.geoip2.model.CountryResponse;

public class GeoIp {

    public static GeoIp instance = new GeoIp();

    public static String path = "conf/";

    private DatabaseReader reader;

    public void load() {
        try {
            File database = new File(path + "GeoLite2-Country.mmdb");
            reader = new DatabaseReader.Builder(database).build();
        } catch (IOException e) {
            LoggerService.error("load geo ip error");
        }
    }

    public String getCountry(String ip) {
        try {
            if (!Strings.isNullOrEmpty(ip)) {
                InetAddress ipAddress = InetAddress.getByName(ip.trim());
                CountryResponse response = reader.country(ipAddress);
                return response.getCountry().getIsoCode();
            }
        } catch (Exception e) {
        }
        return null;
    }

    public boolean isFromCountry(String ip, String code) {
        if (StringUtils.equals(ip, "127.0.0.1")) {
            return true;
        }
        String ipCountry = getCountry(ip);
        if (ipCountry == null) {
            return false;
        } else {
            return ipCountry.equalsIgnoreCase(code);
        }
    }

}
