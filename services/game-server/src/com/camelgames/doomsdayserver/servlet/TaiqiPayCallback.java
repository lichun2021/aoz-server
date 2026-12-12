package com.camelgames.doomsdayserver.servlet;

import com.camelgames.doomsdayserver.bean.PaymentOrder;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.PaymentConf;
import com.camelgames.doomsdayserver.configs.PaymentConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPay3PartyReceipt;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.utils.MD5Util;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.messages.internalrpc.RPCPaymentReceipt;
import com.camelgames.messages.view.ViewReceiptResult;
import com.camelgames.rpc.RPCError;
import com.camelgames.tools.JsonUtils;
import org.apache.commons.lang.StringUtils;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class TaiqiPayCallback extends HttpServlet {

    private static final long serialVersionUID = -4721147386055704520L;
    private String key = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCpW/8cGSMR2Xro8pLHPduNTJ001xDK0JFr/3LsU6NRfEuteCR3O40TldGs9VqDH7Tf6cB8aWMFUtbiELn41p9UcaB4ma7W+uGvRNXeemQdRjIRSHrktsZ/GJpNbCdE8Z+tkHY0Lox07c560Ce4ynJuglw/OckVb04nmKPKZlccswIDAQAB";

    public void doPost(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {
        doGet(pRequest, pResponse);
    }

    public void doGet(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {

        RequestContext context = RequestContext.newInstance();
        Throwable exception = null;
        boolean failed = false;

        try {
            context.setExtraName("taiqiPayCallback");
            context.begin();
            String transId = pRequest.getParameter("transId");
            String channelId = pRequest.getParameter("channelId");
            String amount = pRequest.getParameter("amount");
            String userId = pRequest.getParameter("userId");
            String markMsg = pRequest.getParameter("markMsg");
            String signature = pRequest.getParameter("signature");
            String respCode = pRequest.getParameter("respCode");
            String currency = pRequest.getParameter("currency");
            String requestStr = JsonUtils.toString(pRequest.getParameterMap());
            LoggerService.debug("taiqi pay, request {}", requestStr);
            if (StringUtils.isEmpty(currency)) {
                currency = "cny";
            } else {
                currency = currency.toLowerCase();
            }
            if (StringUtils.isEmpty(userId)) {
                LoggerService.debug("taiqi pay, user id is empty, transaction {}", transId);
            }
            String data = transId + markMsg + respCode + amount + channelId + (StringUtils.isEmpty(userId) ? "null" : userId) + key;// "bkyd197"
            String sign = MD5Util.md5Hex(data);

            if (sign.equals(signature)) {

                String gameOrderId = markMsg;
                PaymentOrder order = PaymentService.instance.findPaymentOrder(gameOrderId);
                if (order == null) {
                    LoggerService.debug("taiqi order not found {}", markMsg);
                    pResponse.getWriter().print("error");
                    return;
                }
                PaymentConf conf = PaymentConfManager.instance.getPaymentConf(order.getConfKey());
                if (Math.abs(conf.getRmbPrice() - Float.parseFloat(amount)) > 1) {
                    LoggerService.debug("fake taiqi order {}", requestStr);
                    pResponse.getWriter().print("error");
                    return;
                }
                UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
                context.setCurrentUser(user);
                RPCPaymentReceipt.Response receiptResult = new RPCPaymentReceipt.Response();
                receiptResult.result = new ViewReceiptResult();
                receiptResult.result.status = 1;
                receiptResult.result.sourceOrderId = transId;
                receiptResult.result.itemId = conf.getProductId();
                RPCPay3PartyReceipt.Response response = PaymentService.instance.processReceiptResult(user, "taiqi", requestStr, receiptResult, gameOrderId, user.getAOZCoinMap(), null);
                ViewService.instance.fillResponseMessage(response);
                response.commonResponse = context.getDefaultCommonResponse().getMessage();
                WorldMessageManager.instance.send(user.getId(), response);
                LoggerService.debug("taiqi pay success, {}", transId);
            } else {
                LoggerService.error("sign is error, {}", transId);
            }

            pResponse.getWriter().print("success");
        } catch (Throwable e) {
            exception = e;
            failed = true;
            if (exception instanceof RPCError) {
                LoggerService.error((RPCError) exception);
            } else {
                LoggerService.error(exception.getMessage(), exception);
            }
            pResponse.getWriter().print("error");
        } finally {
            try {
                if (failed) {
                    try {
                        context.fail();
                    } finally {
                        context.clear();
                    }
                } else {
                    try {
                        context.end();
                        context.sendAllMessages();
                        context.syncViewData();
                        LoggerService.logEvent();
                    } finally {
                        context.clear();
                    }
                }
            } catch (Throwable e2) {
                if (e2 instanceof RPCError) {
                    LoggerService.error((RPCError) e2);
                } else {
                    LoggerService.error(e2.getMessage(), e2);
                }
            } finally {

            }
        }

    }
    
    public static void main(String[] argv) throws Exception {
        String transId = "202002041448220259";
        String markMsg = "222336067_134220586_3146_camel_google_taiqi";
        String respCode = "200";
        String amount = "6.0";
        String channelId = "10025";
        String userId = "TEST_10001f0:41:c8:7c:ea:2999001251130428";
        String key = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDAk9soYJhjZjasguuZhrB95hJfZKi+GjVRYfiQGNymKsblwMwhhCgxCb9H8xAp5aHYevgszh5690fe1Z7e7slBvwdjRE/3w+nrCzyngkI/0tqwOx+tFAjA419KLJe/G1NloyiJZTMsoFr9tPWQa7VkQ/xHLeP2zYRyZsshr3GeIQIDAQAB";

        String signature = "ab762f50d2c33ed2f793917a4c82b2f3";
        
        String data = transId + markMsg + respCode + amount + channelId + 
                (StringUtils.isEmpty(userId) ? "null" : userId) + key;
        String sign = MD5Util.md5Hex(data);

        if (sign.equals(signature)) {
            System.err.println();
        }
        
    }
}
