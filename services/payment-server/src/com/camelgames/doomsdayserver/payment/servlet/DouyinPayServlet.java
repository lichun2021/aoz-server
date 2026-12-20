package com.camelgames.doomsdayserver.payment.servlet;

import com.camelgames.doomsdayserver.payment.bean.DouyinPaymentOrder;
import com.camelgames.doomsdayserver.payment.rpc.RequestContext;
import com.camelgames.doomsdayserver.payment.service.LoggerService;
import com.camelgames.doomsdayserver.payment.service.PaymentService;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.MD5;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import org.apache.commons.io.IOUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class DouyinPayServlet extends HttpServlet {
    private static final long serialVersionUID = - 6245240334626096677L;
    private static final String appId = "15006";
    private static final String packageName = "com.yungame.aoz.tt";
    protected String signingKey() { return System.getenv("AOZ_DOUYIN_SIGNING_KEY"); }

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
        pRequest.setAttribute("logName", "douyin_pay");
        context.setHttpRequest(pRequest);
        InputStream is = null;
        String contentStr = null;
        String acknowledgement = "FAIL";

        try {
            if (Strings.isNullOrEmpty(signingKey())) {
                pResponse.getWriter().print("FAIL");
                return;
            }
            context.begin();
            is = pRequest.getInputStream();
            contentStr = IOUtil.toString(is, "utf-8");
            Map map = JsonUtils.fromStringToMap(contentStr);
            String sign1 = (String) map.get("sign");
            String orderId = (String) map.get("order_id");
            int orderAmount = (int) map.get("order_amount");
            boolean isOnline = (boolean) map.get("is_online"); // 是否正式订单
            String payType = (String) map.get("pay_type"); // ALI_PAY(支付宝) WECHAT_PAY(微信)
            String status = (String) map.get("status"); // WAIT_PAY 等待支付, SUCCESS 成功, FAIL 支付失败;
            String extra = (String) map.get("extra");

            if (! status.equals("SUCCESS")) {
                LoggerService.debug("douyin pay notify order unsuccesss status {} {}", status, JsonUtils.toString(map));
            } else {
                String param = "is_online=" + isOnline + "&order_amount=" + orderAmount + "&order_id=" + orderId + "&pay_type=" + payType + "&status=" + status + "&secret=" + signingKey();
                if (!Strings.isNullOrEmpty(extra)) {
                    param = "extra=" + extra + "&" + param;
                }
                String sign = MD5.Encoder(param);
                if (!sign.equals(sign1)) {
                    LoggerService.error("Douyin signature mismatch");
                    acknowledgement = "FAIL";
                } else {
                    DouyinPaymentOrder order = this.queryOrder(orderId);
                    if (order != null && order.code == 0 && "SUCCESS".equals(order.status)
                            && orderId != null && orderId.equals(order.gameOrderId)
                            && orderAmount > 0 && order.orderAmount==orderAmount && isOnline==order.isOnline
                            && payType!=null && payType.equals(order.payType) && extra!=null && extra.equals(order.extra)
                            && !Strings.isNullOrEmpty(order.sourceOrderId)) {
                        LoggerService.debug("douyin pay notify order 1 {} {}", orderId, order);
                        if (status.equals("SUCCESS")) {
                            String result = PaymentService.instance.douyinPayToGameServer(order);
                            acknowledgement = result;
                        } else {
                            LoggerService.debug("douyin pay notify order 2 not finish {} {}", orderId, order);
                            acknowledgement = "FAIL";
                        }
                    } else {
                        LoggerService.error("douyin pay notify order {} not finish : {}", orderId, order);
                        acknowledgement = "FAIL";
                    }
                }
            }
            context.end();
        } catch (Exception e) {
            acknowledgement="FAIL";
            context.fail();
            LoggerService.error("Douyin verification or settlement failed");
        } finally {
            context.clear();
        }
        pResponse.getWriter().print(acknowledgement);
    }

    protected DouyinPaymentOrder queryOrder(String orderId) {
        String remoteUrl = "https://cgp.snssdk.com/";
        String rest = "open/api/v1/pay/order/status/query";


        long time = Time.nowLong();

        String params = "app_id=" + appId + "&order_id=" + orderId + "&package_name=" + packageName + "&timestamp=" + time + "&secret=" + signingKey();
        String sign = MD5.Encoder(params);

        Map<String, Object> data = new HashMap<>();
        data.put("app_id", appId);
        data.put("package_name", packageName);
        data.put("order_id", orderId);
        data.put("timestamp", time);
        data.put("sign", sign);
        String json = JsonUtils.toString(data);
        DouyinPaymentOrder order = new DouyinPaymentOrder();
        try {
            URL url = new URL(remoteUrl + rest);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setDoOutput(true);
            conn.setConnectTimeout(30000);
            conn.setReadTimeout(30000);
            conn.setRequestProperty("Connection", "close");
            conn.setRequestMethod("POST");
            LoggerService.debug("douyin query pay, param {} sign {}", params, sign);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Accept", "application/json");
            conn.connect();
            OutputStream out = conn.getOutputStream();
            byte[] input = json.getBytes("UTF-8");
            out.write(input);
            out.close();
            InputStream is = conn.getInputStream();
            byte[] buff = IOUtil.toByteArray(is);
            is.close();
            String response = new String(buff, StandardCharsets.UTF_8);
            LoggerService.debug("douyin query pay resp {}", response);
            conn.disconnect();
            Map map = JsonUtils.fromStringToMap(response);
            int respCode = (int) map.get("code");
            String message = (String) map.get("message");
            order.code = respCode;
            order.message = message;
            if (respCode == 0) {
                Map respData = (Map) map.get("data");
                order.isOnline = (boolean) respData.get("is_online");
                order.gameOrderId = (String) respData.get("order_id");
                order.payType = (String) respData.get("pay_type");
                order.status = (String) respData.get("status");
                order.extra = (String) respData.get("extra");
                order.sourceOrderId = (String) respData.get("channel_order_id");
                order.orderAmount = (int) respData.get("order_amount");
                order.realAmount = (int) respData.get("real_amount");
                return order;
            } else {
                return order;
            }
        } catch (Exception e) {
            LoggerService.error("Douyin order query failed");
        } finally {
            return order;
        }
    }
}
