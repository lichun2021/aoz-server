package com.camelgames;

import org.apache.commons.lang.StringUtils;

import java.util.Arrays;
import java.util.List;

public class ChannelUtil {

    //马甲包-支付宝
    public static final String camel_google_zhaoz = "camel_google_zhaoz";
    public static final String camel_google_cn_wenming = "camel_google_cn_wenming";
    //CN-国内包
    public static final String camel_google_cn = "camel_google_cn";
    public static final String camel_google_cn_taptap = "camel_google_cn_taptap";
    public static final String camel_google_cn_baidu = "camel_google_cn_baidu";
    public static final String camel_google_cn_tencent = "camel_google_cn_tencent";
    public static final String camel_google_cn_3839 = "camel_google_cn_3839";
    public static final String camel_google_cn_baiduyuansheng = "camel_google_cn_baiduyuansheng";
    public static final String camel_google_cn_kuaishou = "camel_google_cn_kuaishou";
    public static final String camel_google_cn_xingtu = "camel_google_cn_xingtu";
    public static final String camel_google_yuyitt = "camel_google_yuyitt";
    public static final String camel_google_cn_tiktok = "camel_google_cn_tiktok";

    public static final String camel_ios_cn = "camel_ios_cn";
    // 新阿语包
    public static final String camel_google_arabic = "camel_google_arabic";
    
    public static final String camel_google_vn = "camel_google_vn";
    public static final String camel_google_vnnew = "camel_google_vnnew";
    public static final String camel_banshu_vn = "camel_banshu_vn";
    public static final String camel_ios_arab = "camel_ios_arab";
    
    public static final String camel_google_dev = "camel_google_dev";
    public static final String camel_appgallery = "camel_appgallery";
    public static final String camel_pc_dev = "camel_pc_dev";
    
    public static final String camel_ios = "camel_ios";
    
    public static boolean isDevChannle(String channel) {
        if (channel == null) {
            return false;
        }
        switch (channel) {
            case camel_google_dev:
            case camel_pc_dev:
            return true;
        default:
            return false;
        }
    }

    public static boolean isVNIOSChannel(String channel) {
        if (channel == null) {
            return false;
        }
        switch (channel) {
            case camel_ios_arab:
                return true;
            default:
                return false;
        }
    }
    
    public static boolean isVNChannel(String channel) {
        if (channel == null) {
            return false;
        }
        switch (channel) {
        case camel_google_vn:
        case camel_banshu_vn:
        case camel_ios_arab:
        case camel_google_vnnew:
            return true;
        default:
            return false;
        }
    }

    public static boolean isArabChannel(String channel) {
        if (channel == null) {
            return false;
        }
        switch (channel) {
        case camel_google_arabic:
            return true;
        default:
            return false;
        }
    }
    
    public static boolean isMaJiaChannel(String channel) {
        if (channel == null) {
            return false;
        }
        switch (channel) {
        case camel_google_zhaoz:
        case camel_google_cn_wenming:
            return true;
        default:
            return false;
        }
    }

    public static boolean containsChannel(List<String> channelList, String channel) {
        for (String ch : channelList) {
            if (equalsChannel(channel, ch)) {
                return true;
            }
        }
        return false;
    }

    public static boolean equalsChannel(String channel1, String channel2) {
        if (StringUtils.equalsIgnoreCase(channel1, channel2)) {
            return true;
        }
        return false;
    }

    public static boolean isCNClient(String channel) {
        return isCNIOSClient(channel) || isCNGoogleClient(channel);
    }

    public static boolean isCNIOSClient(String channel) {
        if (channel == null) {
            return false;
        }
        switch (channel) {
        case camel_ios_cn:
            return true;
        default:
            return false;
        }
    }

    public static boolean isCNGoogleClient(String channel) {
        if (channel == null) {
            return false;
        }
        switch (channel) {
        case camel_google_cn:
        case camel_google_cn_taptap:
        case camel_google_cn_baidu:
        case camel_google_cn_tencent:
        case camel_google_cn_3839:
        case camel_google_cn_baiduyuansheng:
        case camel_google_cn_kuaishou:
        case camel_google_cn_xingtu:
        case camel_google_yuyitt:
        case camel_google_cn_tiktok:
            return true;
        default:
            return false;
        }
    }

    public static List<String> getCNGoogleChannel() {
        return Arrays.asList(ChannelUtil.camel_google_cn, ChannelUtil.camel_google_cn_taptap, ChannelUtil.camel_google_cn_baidu, ChannelUtil.camel_google_cn_tencent,
                ChannelUtil.camel_google_cn_3839, ChannelUtil.camel_google_cn_baiduyuansheng, ChannelUtil.camel_google_cn_kuaishou, ChannelUtil.camel_google_cn_xingtu,
                ChannelUtil.camel_google_yuyitt, ChannelUtil.camel_google_cn_tiktok);
    }

    public static List<String> getCNIOSChannel() {
        return Arrays.asList(ChannelUtil.camel_ios_cn);
    }

    public static List<String> getMajiaChannel() {
        return Arrays.asList(ChannelUtil.camel_google_zhaoz, ChannelUtil.camel_google_cn_wenming);
    }

}
