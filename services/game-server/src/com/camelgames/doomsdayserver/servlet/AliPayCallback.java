package com.camelgames.doomsdayserver.servlet;

import java.math.BigDecimal;
import java.util.*;
import javax.servlet.http.HttpServletRequest;
import com.alipay.api.internal.util.AlipaySignature;
import com.camelgames.ChannelUtil;
import com.camelgames.doomsdayserver.configs.CnAlipayInfoConf;

public class AliPayCallback extends SignedPaymentCallback {
    protected List<String> verificationKeys() {
        List<String> keys=new ArrayList<>();
        for(String channel : Arrays.asList(ChannelUtil.camel_google_zhaoz, ChannelUtil.camel_google_cn,
                ChannelUtil.camel_google_cn_wenming,ChannelUtil.camel_google_cn_tiktok)) {
            CnAlipayInfoConf config=CnAlipayInfoConf.getPayInfo(channel);
            if(config!=null)keys.add(config.getAlipayPublicRsa());
        }
        return keys;
    }

    protected Notification verify(HttpServletRequest req) throws Exception {
        Map<String,String> params=new HashMap<>();
        for(Map.Entry<String,String[]> entry:req.getParameterMap().entrySet()) {
            if(entry.getValue().length!=1)return null;
            params.put(entry.getKey(),entry.getValue()[0]);
        }
        String status=params.get("trade_status");
        if(!"TRADE_SUCCESS".equals(status) && !"TRADE_FINISHED".equals(status))return null;
        for(String key:verificationKeys()){
            if(AlipaySignature.rsaCheckV1(new HashMap<>(params),key,"utf-8","RSA2"))
                return new Notification("cnalipay",params.get("out_trade_no"),params.get("trade_no"),
                        new BigDecimal(params.get("total_amount")));
        }
        return null;
    }
}
