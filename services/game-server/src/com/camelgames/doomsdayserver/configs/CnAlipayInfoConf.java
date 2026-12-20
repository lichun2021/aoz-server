package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;

public class CnAlipayInfoConf {
    private String payChannel;
    private String alipayAppid;
    private String alipayPrivateRsa;
    private String alipayPublicRsa;
    private static List<CnAlipayInfoConf> infoList;

    static public void addnewConf(Row row) {
        if (infoList == null) {
            infoList = new ArrayList<CnAlipayInfoConf>();
        }
        CnAlipayInfoConf in = new CnAlipayInfoConf();
        in.payChannel = row.getCellByName("channel").getString();
        in.alipayAppid = row.getCellByName("app_id").getString();
        in.alipayPrivateRsa = row.getCellByName("private_rsa").getString();
        in.alipayPublicRsa = row.getCellByName("public_rsa").getString();
        infoList.add(in);
    }


    public static List<CnAlipayInfoConf> getInfoList() {
        return infoList;
    }


    public static CnAlipayInfoConf getPayInfo(String channel) {
        List<CnAlipayInfoConf> list = getInfoList();
        if (list == null || list.isEmpty()) {
            return null;
        }
        CnAlipayInfoConf baseInfo = null;
        for (CnAlipayInfoConf info : list) {
            if (StringUtils.equals(info.payChannel, channel)) {
                return info;
            }
            if (StringUtils.equals(info.payChannel, "camel_google")) {
                baseInfo = info;
            }
        }
        return baseInfo;
    }

    public String getPayChannel() {
        return payChannel;
    }

    public void setPayChannel(String payChannel) {
        this.payChannel = payChannel;
    }

    public String getAlipayAppid() {
        return alipayAppid;
    }

    public void setAlipayAppid(String alipayAppid) {
        this.alipayAppid = alipayAppid;
    }

    public String getAlipayPrivateRsa() {
        return alipayPrivateRsa;
    }

    public void setAlipayPrivateRsa(String alipayPrivateRsa) {
        this.alipayPrivateRsa = alipayPrivateRsa;
    }

    public String getAlipayPublicRsa() {
        return alipayPublicRsa;
    }

    public void setAlipayPublicRsa(String alipayPublicRsa) {
        this.alipayPublicRsa = alipayPublicRsa;
    }
}
