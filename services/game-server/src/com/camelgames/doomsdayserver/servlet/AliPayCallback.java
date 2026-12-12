package com.camelgames.doomsdayserver.servlet;

import com.alipay.api.internal.util.AlipaySignature;
import com.camelgames.ChannelUtil;
import com.camelgames.doomsdayserver.bean.PaymentOrder;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.CnAlipayInfoConf;
import com.camelgames.doomsdayserver.configs.PaymentConf;
import com.camelgames.doomsdayserver.configs.PaymentConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPay3PartyReceipt;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.messages.internalrpc.RPCPaymentReceipt;
import com.camelgames.messages.view.ViewReceiptResult;
import com.camelgames.rpc.RPCError;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Lists;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class AliPayCallback extends HttpServlet {
    private static final long serialVersionUID = -7087788570938861489L;

    public void doPost(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {
        doGet(pRequest, pResponse);
    }

    public void doGet(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {

        RequestContext context = RequestContext.newInstance();
        pRequest.setAttribute("logName", "alipaycallback");
        Throwable exception = null;
        boolean failed = false;

        try {
            context.begin();
            Map<String, String> singleValueParamsMap = new HashMap<String, String>();
            Map<String, String[]> requestParams = pRequest.getParameterMap();
            for (Iterator<String> iter = requestParams.keySet().iterator(); iter.hasNext(); ) {
                String name = iter.next();
                String[] values = requestParams.get(name);
                String valueStr = "";
                for (int i = 0; i < values.length; i++) {
                    valueStr = (i == values.length - 1) ? valueStr + values[i]
                            : valueStr + values[i] + ",";
                }
                //乱码解决，这段代码在出现乱码时使用。
                //valueStr = new String(valueStr.getBytes("ISO-8859-1"), "utf-8");
                singleValueParamsMap.put(name, valueStr);
            }

            LoggerService.debug("Request param:{}", JsonUtils.toString(singleValueParamsMap));
            //切记alipaypublickey是支付宝的公钥，请去open.alipay.com对应应用下查看。
            //boolean AlipaySignature.rsaCheckV1(Map<String, String> params, String publicKey, String charset, String sign_type)
            String gameOrderId = pRequest.getParameter("out_trade_no");
            if (StringUtil.isNullOrTrimEmpty(gameOrderId)) {
                LoggerService.debug("alipay gameOrderId order not found, out_trade_no is null or empty");
                pResponse.getWriter().print("failure");
                return;
            }

            PaymentOrder order = PaymentService.instance.findPaymentOrder(gameOrderId);
            if (order == null) {
                LoggerService.debug("alipay order not found {}", JsonUtils.toString(singleValueParamsMap));
                pResponse.getWriter().print("failure");
                return;
            }

            if (order.getStatus() == 2 || order.getStatus() == 3) {
                LoggerService.debug("alipay first check gameOrderId :{} is success , this notify is return pay server is ok", gameOrderId);
                pResponse.getWriter().print("success");
                return;
            } else {
                LoggerService.debug("alipay first check gameOrderId :{} is not pay success ,pay success will continue", gameOrderId);
            }

            UserInfo user = AccountService.instance.getUserInfo(order.getUserId());

            if (user == null) {
                LoggerService.debug("Cur paymentorder:{} not find user:{}", order.getId(), order.getUserId());
            }

            List<String> channels = Lists.newArrayList(ChannelUtil.camel_google_zhaoz, ChannelUtil.camel_google_cn, ChannelUtil.camel_google_yuyitt,
                    ChannelUtil.camel_google_cn_tiktok);
            boolean flag = false;
            for (String channel : channels) {
                LoggerService.debug("alipay callback try {}", channel);
                CnAlipayInfoConf conf = CnAlipayInfoConf.getPayInfo(channel);
                if (conf == null) {
                    LoggerService.debug("alipay callback try {} null", channel);
                    continue;
                }
                String publicRsaKey = conf.getAlipayPublicRsa();
                LoggerService.debug("alipay callback try {} rsaCheckV1 {}", channel, publicRsaKey);
                try {
                    flag = AlipaySignature.rsaCheckV1(singleValueParamsMap, publicRsaKey, "utf-8", "RSA2");
                } catch (Exception e) {
                    LoggerService.error("alipay callback try {} check error", channel, e);
                }
                if (flag) {
                    break;
                }
            }

            if (flag) {
                String status = pRequest.getParameter("trade_status");
                if (status.equals("TRADE_SUCCESS") || status.equals("TRADE_FINISHED")) {
                    String sourceGameOrderId = pRequest.getParameter("trade_no");
                    context.setCurrentUser(user);
                    if (order.getStatus() == 2 || order.getStatus() == 3) {
                        LoggerService.debug("gameOrderId :{} is success , this notify is return pay server is ok", gameOrderId);
                        pResponse.getWriter().print("success");
                        return;
                    } else {
                        LoggerService.debug("gameOrderId :{} is not pay success ,pay success will continue", gameOrderId);
                    }
                    RPCPaymentReceipt.Response receiptResult = new RPCPaymentReceipt.Response();
                    PaymentConf conf = PaymentConfManager.instance.getPaymentConf(order.getConfKey());
                    float orderRmb = Float.parseFloat(pRequest.getParameter("total_amount"));
                    if (Math.abs(orderRmb - conf.getRmbPrice()) > 1e-1) {
                        LoggerService.error("alipay find fake order! conf rmb price={} , order rmb={}, data={}", conf.getRmbPrice(), orderRmb,
                                JsonUtils.toString(singleValueParamsMap));
                        pResponse.getWriter().print("failure");
                        return;
                    }
                    receiptResult.result = new ViewReceiptResult();
                    receiptResult.result.status = 1;
                    receiptResult.result.sourceOrderId = sourceGameOrderId;
                    receiptResult.result.itemId = conf.getProductId();
                    String reciptData = JsonUtils.toString(singleValueParamsMap);
                    RPCPay3PartyReceipt.Response response = PaymentService.instance.processReceiptResult(user, "cnalipay", reciptData, receiptResult, gameOrderId, user.getAOZCoinMap(), null);
                    ViewService.instance.fillResponseMessage(response);
                    response.commonResponse = context.getDefaultCommonResponse().getMessage();
                    WorldMessageManager.instance.send(user.getId(), response);
                    LoggerService.payError("alipay order successs status {}", JsonUtils.toString(singleValueParamsMap));
                } else {
                    LoggerService.payError("alipay order unsuccesss status {}", JsonUtils.toString(singleValueParamsMap));
                }
                pResponse.getWriter().print("success");
            } else {
                LoggerService.error("alipay notify verify error! {}", JsonUtils.toString(singleValueParamsMap));
                pResponse.getWriter().print("failure");
            }

        } catch (Throwable e) {
            exception = e;
            failed = true;
            if (exception instanceof RPCError) {
                LoggerService.error((RPCError) exception);
            } else {
                LoggerService.error(exception.getMessage(), exception);
            }
            pResponse.getWriter().print("failure");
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
}
