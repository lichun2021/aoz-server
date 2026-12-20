package com.camelgames.doomsdayserver.payment.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.camelgames.doomsdayserver.payment.ConstantConfig;
import com.camelgames.doomsdayserver.payment.rpc.RequestContext;
import com.camelgames.doomsdayserver.payment.service.LoggerService;
import com.camelgames.doomsdayserver.payment.service.VNService;
import com.camelgames.doomsdayserver.payment.utils.MD5Util;
import com.google.common.collect.Maps;

public class VNUPayCallbackServlet extends HttpServlet {
    private static final long serialVersionUID = -9114094438205130896L;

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
        boolean cpDetailResult = false;

        //参数摘要（recieveKey为upay分配），加密时参数名称按字母升序排列，计算hash用到管理平台中的产品中的recieveKey。
        //特别注意：Hash为动态验签，请以实际请求回调地址的参数生成hash。
        String hash = "";

        Map<String, String> paramsMap = transferParamsMap(pRequest);
        try {
            hash = paramsMap.get("hash");
            paramsMap.remove("hash");

            String myTransferHash = transferSign(paramsMap);

            if (!myTransferHash.equalsIgnoreCase(hash)) {
                LoggerService.error("sign not match:our={}, upay={}", myTransferHash, hash);
                writeResult(pResponse, "FAIL");
                return;
            }

            context.begin();
            cpDetailResult = VNService.instance.vnUpayPayment(paramsMap);

            pResponse.getWriter().write(cpDetailResult ? "SUCCESS" : "FAIL");
            context.end();
        } catch (Exception e) {
            LoggerService.error("vn upay pay error, data:{}", pRequest.getParameterMap(), e);
            try {
                writeResult(pResponse, "FAIL");
                if (paramsMap != null) {
                    VNService.instance.addUpayPaymentLog(paramsMap, -1L, 0);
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

    private String transferSign(Map paramMap) throws Exception {
        List<String> keys = new ArrayList<String>(paramMap.keySet());
        Collections.sort(keys);
        String prestr = "";
        for (int i = 0; i < keys.size(); i++) {
            String key = (String) keys.get(i);
            String value = String.valueOf(paramMap.get(key) == null ? ""
                    : paramMap.get(key));
            if ("null".equalsIgnoreCase(value)) {//
                value = "";
                paramMap.put(key, value);
            } else {
                value = URLEncoder.encode(value, "UTF-8");
            }
            if (i == keys.size() - 1)
                prestr = prestr + key + "=" + value;
            else {
                prestr = prestr + key + "=" + value + "&";
            }
        }

        //现在用新的密钥替换旧密钥
        prestr = prestr + ConstantConfig.vn_upay_callback_sec_key;

        String hash = MD5Util.md5Hex(prestr);//生成大写的MD5签名
        return hash;

    }

    private Map<String, String> transferParamsMap(HttpServletRequest request) {
        Map<String, String> map = Maps.newHashMap();

        //得到枚举类型的参数名称，参数名称若有重复的只能得到第一个
        Enumeration enumeration = request.getParameterNames();
        while (enumeration.hasMoreElements()) {
            String paramName = (String) enumeration.nextElement();

            String paramValue = request.getParameter(paramName);

            //形成键值对应的map
            map.put(paramName, paramValue);

        }

        return map;
    }

}
