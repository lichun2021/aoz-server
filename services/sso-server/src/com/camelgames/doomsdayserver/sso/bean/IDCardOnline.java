package com.camelgames.doomsdayserver.sso.bean;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.commons.lang.StringUtils;

import com.camelgames.tools.JsonUtils;

public class IDCardOnline {
    static AtomicInteger errCount = new AtomicInteger(0);
    int remain = 2000;
    String lastError = "";
    String result = "";
    
    // {"code":"10010","charge":false,"remain":0,"msg":"接口需要付费，请充值"}
    // {"code":"10000","charge":true,"remain":22381,"msg":"查询成功,扣费","result":{"error_code":0,"reason":"成功","result":{"realname":"何**","idcard":"320101************","isok":true}}}
    public void checkResult(Map resultMap) {
        try {
            if (resultMap == null) {
                errCount.addAndGet(1);
                lastError = "check IDCard result is null";
                return;
            }
            String code = (String) resultMap.get("code");
            if (code == null) {
                errCount.addAndGet(1);
                lastError = "check IDCard result=" + JsonUtils.toString(resultMap);
                return;
            }
            if (!StringUtils.equals(code, "10000")) {
                errCount.addAndGet(1);
                lastError = "check IDCard code=" + code + " msg=" + resultMap.get("msg");
            } else if (StringUtils.equals(code, "10000")) {
                Integer count = Integer.parseInt(resultMap.get("remain").toString());
                remain = count;
                if (count < 1000) {
                    errCount.addAndGet(1);
                    lastError = "check IDCard code=" + count + " msg=" + resultMap.get("msg");

                } else {
                    errCount.set(0);
                    lastError = "";
                }
            }
        } catch (Exception e) {
            errCount.addAndGet(1);
            lastError = "check IDCard  map error :" + JsonUtils.toString(resultMap);
        }

    }

    public boolean isAlert() {
        return errCount.get() > 5;
    }

    public String getAlertString() {
        return "remain=" + remain + " msg=" + lastError;

    }

    public static void main(String[] args) {
        IDCardOnline idc = new IDCardOnline();
        idc.checkResult(JsonUtils.fromStringToMap(
                "{\"code\":\"10000\",\"charge\":true,\"remain\":22381,\"msg\":\"查询成功,扣费\",\"result\":{\"error_code\":0,\"reason\":\"成功\",\"result\":{\"realname\":\"何**\",\"idcard\":\"320101************\",\"isok\":true}}}"));
        System.out.println(idc.getAlertString());
    }
}
