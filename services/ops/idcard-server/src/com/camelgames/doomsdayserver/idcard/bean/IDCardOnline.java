package com.camelgames.doomsdayserver.idcard.bean;

import com.camelgames.tools.JsonUtils;
import org.apache.commons.lang.StringUtils;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class IDCardOnline {
    static AtomicInteger errCount = new AtomicInteger(0);
    int remain = 2000;
    String lastError = "";
    String result = "";
    
    private static AtomicInteger aliYunErrCount = new AtomicInteger(0);
    private static String aliYunLastError = "";

    private static AtomicInteger aliYun2ErrCount = new AtomicInteger(0);
    private static String aliYun2LastError = "";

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
    
    public void checkResultForAliYun(long userId, String name, String idcard, String codeStr, boolean succ) {
        if (codeStr.equalsIgnoreCase("200") || codeStr.equalsIgnoreCase("401")) {
            aliYunErrCount.set(0);
            aliYunLastError = "";
        } else {
            aliYunErrCount.addAndGet(1);
            aliYunLastError = "aliyun-idcard userId=" + userId + ", name=" + name + ", idcard=" + idcard + " , codeStr=" + codeStr + ", succ=" + succ;
        }
    }

    public void checkResultForAliYun2(long userId, String name, String idcard, String codeStr, boolean succ) {
        if (codeStr.equalsIgnoreCase("0")) {
            aliYun2ErrCount.set(0);
            aliYun2LastError = "";
        } else if (codeStr.equalsIgnoreCase("10035")) {
            // {"error_code":10035,"reason":"风控预警参数组合访问频率过高","result":null,"sn":"0920030719486652189040306571"}
            // 阿里云那个报错的，就这样吧，不用管，本身就涉及到网上找身份证信息用
            // 同一个证件号，不同的姓名频繁的不通过，或者相同的姓名不同的证件号频繁不通过，或者某一个参数不变其他参数任意组合，国家系统会预警，同时会核实应用场景，建议看一下终端用户的行为是否合规，避免引起不必要的政策风险。
            // 风险预警只针对，当前预警频繁的某一参数预警，其他参数不受影响，建议重视排查一下终端用户的行为是否合规，避免引起不必要的政策风险。如果是调试，换其他证件号和姓名正常调试就可以。或者隔5分钟风控减除后再试。
        } else {
            aliYun2ErrCount.addAndGet(1);
            aliYun2LastError = "aliyun2-idcard userId=" + userId + ", name=" + name + ", idcard=" + idcard + " , codeStr=" + codeStr + ", succ=" + succ;
        }
    }

    public boolean isAlert() {
        return errCount.get() + aliYunErrCount.get() > 5 || aliYun2ErrCount.get() > 10;
    }

    public void clearAlert() {
        this.errCount.set(0);
        this.aliYunErrCount.set(0);
        this.aliYun2ErrCount.set(0);
    }

    public String getAlertString() {
        return "wanxiangremain=" + remain + " wanxiangmsg=" + lastError + " aliyunmsg=" + aliYunLastError + " wanxiangCount=" + errCount.get() + " aliYunCount=" + aliYunErrCount.get()
                + " aliYun2Count=" + aliYun2ErrCount.get();
    }

    public static void main(String[] args) {
        IDCardOnline idc = new IDCardOnline();
        idc.checkResult(JsonUtils.fromStringToMap(
                "{\"code\":\"10000\",\"charge\":true,\"remain\":22381,\"msg\":\"查询成功,扣费\",\"result\":{\"error_code\":0,\"reason\":\"成功\",\"result\":{\"realname\":\"何**\",\"idcard\":\"320101************\",\"isok\":true}}}"));
        System.out.println(idc.getAlertString());
    }
}
