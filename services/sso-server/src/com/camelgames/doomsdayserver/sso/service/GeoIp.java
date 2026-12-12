package com.camelgames.doomsdayserver.sso.service;

import java.io.File;
import java.io.IOException;
import java.net.InetAddress;

import com.google.common.base.Strings;
import com.maxmind.geoip2.DatabaseReader;
import com.maxmind.geoip2.model.CountryResponse;

public class GeoIp {
    public static GeoIp instance = new GeoIp();
    private DatabaseReader reader;

    public void load() {
        try {
            File database = new File("conf/GeoLite2-Country.mmdb");
            reader = new DatabaseReader.Builder(database).build();
        } catch (IOException e) {
            LoggerService.error("load geo ip error");
        }
    }

    public String getCountryCode(String ip) {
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
}
