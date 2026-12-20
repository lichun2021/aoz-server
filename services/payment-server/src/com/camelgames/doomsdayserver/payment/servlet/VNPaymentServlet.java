package com.camelgames.doomsdayserver.payment.servlet;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.io.IOUtil;
import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.payment.ConstantConfig;
import com.camelgames.doomsdayserver.payment.bean.UserData;
import com.camelgames.doomsdayserver.payment.rpc.RequestContext;
import com.camelgames.doomsdayserver.payment.service.LoggerService;
import com.camelgames.doomsdayserver.payment.service.PaymentService;
import com.camelgames.doomsdayserver.payment.service.VNService;
import com.camelgames.doomsdayserver.payment.utils.MD5Util;
import com.camelgames.tools.JsonUtils;

public class VNPaymentServlet extends HttpServlet {
    private static final long serialVersionUID = -7087788570938861489L;
    private static final String verify = "verify";
    private static final String products = "products";
    private static final String payment = "payment";

    public void doPost(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {
        doGet(pRequest, pResponse);
    }

    public void doGet(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {
        if (!com.camelgames.PaymentDelivery.external()) {
            pResponse.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            pResponse.getWriter().print("FAIL");
            return;
        }
        RequestContext context = RequestContext.newInstance();
        context.setHttpRequest(pRequest);
        InputStream is = null;
        String contentStr = null;
        String traceId = null;
        Map<String, Object> resultMap = new HashMap<>();
        Map<String, Object> params = null;
        try {
            
            context.begin();
            is = pRequest.getInputStream();
            contentStr = IOUtil.toString(is, "utf-8");
            LoggerService.debug("from camel_google_vn pay callback:" + contentStr);
                params = JsonUtils.fromStringToMap(contentStr);  
            
            traceId = (String) params.get("traceId");
            resultMap.put("traceId", traceId);
            if (StringUtils.equals(verify, traceId.trim())) {
                resultMap.putAll(verifyUser(params));
            } else if (StringUtils.equals(products, traceId.trim())) {
                resultMap = VNService.instance.queryUserProducts(params);
            } else if (StringUtils.equals(payment, traceId.trim())) {
                resultMap = VNService.instance.payment(params);
                VNService.instance.addpaymentLog(params, (Integer)resultMap.get("code"));
            } else {
                resultMap.put("code", 1);
                resultMap.put("msg", "the request is mot found");
            }

            writeResult(pResponse, JsonUtils.toString(resultMap));
            context.end();
        } catch (Exception e) {
            LoggerService.error("camel_google_vn pay error, data:" + contentStr, e);
            try {
                resultMap.put("code", 1);
                resultMap.put("msg", "unknown error");
                writeResult(pResponse, JsonUtils.toString(resultMap));
                if (StringUtils.equals(payment, traceId) && params != null) {
                    VNService.instance.addpaymentLog(params, 1);
                }
            } catch (Exception ex) {

            }
            context.fail();
        } finally {          
        }

    }

    private void writeResult(HttpServletResponse response, String content) throws IOException {
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/json; charset=utf-8");
        PrintWriter out = response.getWriter();   
        out.print(content);
        out.flush();
    }

    private Map<String, Object> verifyUser(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        result.put("traceId", params.get("traceId"));
        String merchant = (String) params.get("merchant");
        String playerId = (String) params.get("playerId");
        int timestamp = (Integer) params.get("timestamp");
        String sign = (String) params.get("sign");
        String localsign = MD5Util.md5Hex(merchant + playerId + timestamp + ConstantConfig.vn_payment_key);
        Map<String, Object> data = null;
        if (StringUtils.equals(localsign, sign)) {
            UserData user = PaymentService.instance.getUserInfo(Long.parseLong(playerId.trim()));
            if (user != null) {
                data = new HashMap<>();
                data.put("serverName", "#" + user.serverId);
                data.put("roleName", user.name);
                result.put("data", data);
                result.put("code", 0);
            } else {
                result.put("msg", "user not found");
                result.put("code", 1);
            }
        } else {
            result.put("msg", "verify sign error");
            result.put("code", 1);
        }
        return result;
    }

}
