package com.camelgames.doomsdayserver.servlet;

import java.math.BigDecimal;
import javax.servlet.http.HttpServletRequest;
import com.camelgames.doomsdayserver.utils.MD5Util;
import org.apache.commons.lang.StringUtils;

public class TaiqiPayCallback extends SignedPaymentCallback {
    protected String signingKey() {return System.getenv("AOZ_TAIQI_SIGNING_KEY");}
    protected String approvedStatus() {return System.getenv("AOZ_TAIQI_APPROVED_STATUS");}
    protected String failure(){return "error";}

    protected Notification verify(HttpServletRequest req) {
        String key=signingKey(), approved=approvedStatus();
        if(StringUtils.isBlank(key)||StringUtils.isBlank(approved))return null;
        String id=req.getParameter("transId"), order=req.getParameter("markMsg");
        String code=req.getParameter("respCode"), amount=req.getParameter("amount");
        String channel=req.getParameter("channelId"), uid=req.getParameter("userId");
        if(!approved.equals(code) || StringUtils.isBlank(channel) ||
                !"cny".equalsIgnoreCase(StringUtils.defaultIfEmpty(req.getParameter("currency"),"cny")))return null;
        String data=id+order+code+amount+channel+StringUtils.defaultString(uid)+key;
        if(!MD5Util.md5Hex(data).equals(req.getParameter("signature")))return null;
        return new Notification("taiqi",order,id,new BigDecimal(amount));
    }
}
