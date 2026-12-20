package com.camelgames.doomsdayserver.servlet;

import java.math.BigDecimal;
import java.util.*;
import javax.servlet.http.HttpServletRequest;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.service.WeChatPayService;
import com.github.wxpay.sdk.WXPayConstants.SignType;
import com.github.wxpay.sdk.WXPayUtil;

public class WechatPayCallback extends SignedPaymentCallback {
    protected List<String> verificationKeys() {
        WeChatPayService pay=WeChatPayService.instance;
        return Arrays.asList(pay.getOldWxConf().getKey(),pay.getNewWxConf().getKey(),
                pay.getYuyiWxConf().getKey(),pay.getDyWxConf().getKey());
    }

    protected Notification verify(HttpServletRequest req) throws Exception {
        if(!Bootstrap.isStarted())return null;
        StringBuilder body=new StringBuilder();
        java.io.BufferedReader reader=req.getReader();
        String line;
        while((line=reader.readLine())!=null) {
            if(body.length()+line.length()>65536)return null;
            body.append(line);
        }
        if(body.indexOf("<!")>=0 && body.toString().toUpperCase(Locale.ROOT).contains("<!DOCTYPE"))return null;
        Map<String,String> params=WXPayUtil.xmlToMap(body.toString());
        if(!"SUCCESS".equals(params.get("return_code")) || !"SUCCESS".equals(params.get("result_code")))return null;
        for(String key:verificationKeys()){
            if(WXPayUtil.generateSignature(params,key,SignType.MD5).equals(params.get("sign")))
                return new Notification("wechatpay",params.get("out_trade_no"),params.get("transaction_id"),
                        BigDecimal.valueOf(Long.parseLong(params.get("total_fee")),2));
        }
        return null;
    }
}
