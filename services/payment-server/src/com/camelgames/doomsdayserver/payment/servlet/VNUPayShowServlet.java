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

public class VNUPayShowServlet extends HttpServlet {
    private static final long serialVersionUID = -3238836433165241422L;

    private static final String verify = "verify";
    private static final String products = "products";
    private static final String placeOrder = "placeOrder";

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
            LoggerService.debug("request from  upay website:{}", contentStr);
            params = JsonUtils.fromStringToMap(contentStr);

            traceId = (String) params.get("traceId");
            resultMap.put("traceId", traceId);
            if (StringUtils.equals(verify, traceId.trim())) {
                //根据用户Id获取必要的用户信息
                resultMap.putAll(verifyUser(params));
            } else if (StringUtils.equals(products, traceId.trim())) {
                //用户获取成功后，查找用户信息展示给用户
                resultMap = VNService.instance.queryUpayProducts(params);
            } else if (StringUtils.equals(placeOrder, traceId.trim())) {
                //用户向游戏支付服务器进行下单操作，生成cp订单号返回支付平台下单支付
                resultMap = VNService.instance.upayPlaceOrder(params);
            } else {
                resultMap.put("code", 1);
                resultMap.put("msg", "camel_cv_upay pay the request is mot found");
            }

            writeResult(pResponse, JsonUtils.toString(resultMap));
            context.end();
        } catch (Exception e) {
            LoggerService.error("camel_cv_upay pay error, data:" + contentStr, e);
            try {
                resultMap.put("code", 1);
                resultMap.put("msg", "camel_cv_upay pay unknown error");
                writeResult(pResponse, JsonUtils.toString(resultMap));
                if (StringUtils.equals(placeOrder, traceId) && params != null) {
                    VNService.instance.addpaymentLog(params, 1);
                }
            } catch (Exception ex) {
                LoggerService.error("print error occour another error", e);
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
        String merchant = (String) params.get("merchant");
        String playerId = (String) params.get("playerId");
        int timestamp = (Integer) params.get("timestamp");
        String sign = (String) params.get("sign");

        if (merchant == null || "null".equalsIgnoreCase(merchant)) {
            merchant = "";
        }
        String signSource = merchant + playerId + timestamp + ConstantConfig.vn_upay_sec_key;
        String localSign = MD5Util.md5Hex(signSource);
        Map<String, Object> data = null;
        if (StringUtils.equals(localSign, sign)) {
            long uid = Long.parseLong(playerId.trim());
            UserData user = PaymentService.instance.getUserInfo(uid);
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
            LoggerService.error("localSignStr = {}, our = {}, uploadSign={}", signSource, localSign, sign);
            result.put("msg", "verify user sign error");
            result.put("code", 1);
        }
        return result;
    }

}
