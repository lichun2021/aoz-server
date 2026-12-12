package com.camelgames.doomsdayserver.payment;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.apache.commons.lang.StringUtils;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.tools.FileConfig;

public class ConstantConfig {
    public static int cache_timeout = 3600 * 24; // in seconds
    public static boolean is_allow_test_api = false;
    public static boolean is_main_server = false;

    public static String vn_payment_key = null;
    public static String vn_icon_url = null;
    public static String vn_icon_local_path = null;

    public static String vn_upay_app = null;
    public static String vn_upay_card_fee_point = null;
    public static String vn_upay_banking_or_momo_fee_point = null;
    public static String vn_upay_icon_url = null;
    public static String vn_upay_icon_local_path = null;
    public static String vn_upay_sec_key = "";
    public static String vn_upay_callback_sec_key = "";
    public static Set<Integer> test_server_ids = Collections.synchronizedSet(new HashSet<Integer>());
    public enum VnUPayOrderState implements GameEnum {
        Placed(0),
        Callbacked(1),

        ;
        private int id;

        private VnUPayOrderState(int id) {
            this.id = id;
        }

        static {
            IdEnum.check(VnUPayOrderState.class);
        }

        @Override
        public int id() {
            return id;
        }
    }

    public void init() {
        ConstantConfig.loadSystemConf();
    }

    public static void loadSystemConf() {
        FileConfig config = new FileConfig();
        config.setConfigFileName("system.conf");
        config.init();
        String allTestStr = config.getProperty("is_allow_test_api");
        if (allTestStr != null) {
            is_allow_test_api = Boolean.parseBoolean(allTestStr);
        }
        String isMainServerStr = config.getProperty("is_main_server");
        if (isMainServerStr != null) {
            is_main_server = Boolean.parseBoolean(isMainServerStr);
        }

        String vnkeyStr = config.getProperty("vn_payment_key");
        if (!StringUtils.isEmpty(vnkeyStr)) {
            vn_payment_key = vnkeyStr;
        }

        String vnIconUrl = config.getProperty("vn_icon_url");
        if (!StringUtils.isEmpty(vnIconUrl)) {
            vn_icon_url = vnIconUrl;
        }

        String vnIconLocalPath = config.getProperty("vn_icon_local_path");
        if (!StringUtils.isEmpty(vnIconLocalPath)) {
            vn_icon_local_path = vnIconLocalPath;
        }

        String vnUpayKeyStr = config.getProperty("vn_upay_sec_key");
        if (!StringUtils.isEmpty(vnUpayKeyStr)) {
            vn_upay_sec_key = vnUpayKeyStr;
        }

        String vnUpayIconUrl = config.getProperty("vn_upay_icon_url");
        if (!StringUtils.isEmpty(vnUpayIconUrl)) {
            vn_upay_icon_url = vnUpayIconUrl;
        }

        String vnUpayIconLocalPath = config.getProperty("vn_upay_icon_local_path");
        if (!StringUtils.isEmpty(vnUpayIconLocalPath)) {
            vn_upay_icon_local_path = vnUpayIconLocalPath;
        }

        String vnUpayCardFeePoint = config.getProperty("vn_upay_card_fee_point");
        if (!StringUtils.isEmpty(vnUpayCardFeePoint)) {
            vn_upay_card_fee_point = vnUpayCardFeePoint;
        }

        String vnUpayBankingMomoFeePoint = config.getProperty("vn_upay_banking_or_momo_fee_point");
        if (!StringUtils.isEmpty(vnUpayBankingMomoFeePoint)) {
            vn_upay_banking_or_momo_fee_point = vnUpayBankingMomoFeePoint;
        }

        String vnUpayAppName = config.getProperty("vn_upay_app");
        if (!StringUtils.isEmpty(vnUpayAppName)) {
            vn_upay_app = vnUpayAppName;
        }

        String vnUpayCallbackSecKey = config.getProperty("vn_upay_callback_sec_key");
        if (!StringUtils.isEmpty(vnUpayCallbackSecKey)) {
            vn_upay_callback_sec_key = vnUpayCallbackSecKey;
        }
        test_server_ids.add(0);
        String test_server_idslStr = config.getProperty("test_server_ids");       
        if (!StringUtils.isEmpty(test_server_idslStr)) {
            String[] idsArray = test_server_idslStr.split(",");
            for(String sid:idsArray) {
                if (!StringUtils.isEmpty(sid)){
                    int serverId = Integer.parseInt(sid);
                    if(!test_server_ids.contains(serverId)) {
                        test_server_ids.add(serverId);
                    }
                }               
            }           
        }
    }
    
    public static boolean isTestServer(int serverId) {
        return test_server_ids.contains(serverId);
    }
}
