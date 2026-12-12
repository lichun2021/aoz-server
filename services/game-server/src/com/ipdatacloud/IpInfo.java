package com.ipdatacloud;

public class IpInfo {
    private String countryCode = "";
    private String cityCode = "";
    private String city = "";

    public IpInfo() {

    }

    // 洲|国家|省份|城市|区县|运营商|区域代码|国家英文|国家英文简写|经度|纬度|海拔|邮编|城市代码|气象站|ASN码
    // 亚洲|中国|北京|北京||电信|110100|China|CN|116.405285|39.904989|53|100000|010|CHXX0008|AS4847||
    public IpInfo(String addrArr) {
        String[] str = addrArr.split("\\|");
        countryCode = str[8];
        cityCode = str[13];
        city = str[3];
    }

    public IpInfo(String countryCode, String cityCode, String city) {

        this.countryCode = countryCode;
        this.cityCode = cityCode;
        this.city = city;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public String getCityCode() {
        return cityCode;
    }

    public String getCity() {
        return city;
    }
}
