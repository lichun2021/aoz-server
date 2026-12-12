package com.camelgames.doomsdayserver.servlet;

import com.camelgames.doomsdayserver.Bootstrap;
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
import com.camelgames.doomsdayserver.service.WeChatPayService;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.messages.internalrpc.RPCPaymentReceipt;
import com.camelgames.messages.view.ViewReceiptResult;
import com.camelgames.rpc.RPCError;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.github.wxpay.sdk.WXPayConstants.SignType;
import com.github.wxpay.sdk.WXPayUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

public class WechatPayCallback extends HttpServlet {
    private static final long serialVersionUID = -7087788570938861489L;

    public void doPost(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {
        doGet(pRequest, pResponse);
    }

    public void doGet(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {

        //添加微信回调游戏没有启动完成时直接按照失败返回,等待对方再次回调
        if (!Bootstrap.isStarted()) {
            LoggerService.debug("Gameserver is not started , return wechat callback failed. Now time int is : {}", Time.nowInt());
            pResponse.getWriter().print("failure");
            return;
        }

        RequestContext context = RequestContext.newInstance();
        pRequest.setAttribute("logName", "wechapaycallback");
        context.setHttpRequest(pRequest);
        Throwable exception = null;
        boolean failed = false;

        try {
            context.begin();
            Map<String, String> singleValueParamsMap = WeChatPayService.instance.processResponseXml(pRequest);
            String reciptData = JsonUtils.toString(singleValueParamsMap);
            LoggerService.debug("wechat_pay_notify parse:{}", reciptData);
            String sign1 = singleValueParamsMap.get("sign");
            String oldKeySign = WXPayUtil.generateSignature(singleValueParamsMap, WeChatPayService.instance.getOldWxConf().getKey(), SignType.MD5);
            String newKeySign = WXPayUtil.generateSignature(singleValueParamsMap, WeChatPayService.instance.getNewWxConf().getKey(), SignType.MD5);
            String yuyiKeySign = WXPayUtil.generateSignature(singleValueParamsMap, WeChatPayService.instance.getYuyiWxConf().getKey(), SignType.MD5);
            String douyinKeySign = WXPayUtil.generateSignature(singleValueParamsMap, WeChatPayService.instance.getDyWxConf().getKey(), SignType.MD5);
            if (!sign1.equals(oldKeySign)&&!sign1.equals(newKeySign)&&!sign1.equals(yuyiKeySign)&&!sign1.equals(douyinKeySign)) {
                LoggerService.debug("wechat_pay_notify sign error {}", JsonUtils.toString(singleValueParamsMap));
                pResponse.getWriter().print("failure");
                return;
            }
            String status = singleValueParamsMap.get("result_code");
            if (status.equals("SUCCESS")) {
                String wechatGameOrderId = singleValueParamsMap.get("out_trade_no");
                String sourceGameOrderId = singleValueParamsMap.get("transaction_id");

                PaymentOrder order = PaymentService.instance.findPaymentOrder(wechatGameOrderId);
                if (order == null) {
                    LoggerService.debug("wechat_pay_notify order not found {}", JsonUtils.toString(singleValueParamsMap));
                    pResponse.getWriter().print("failure");
                    return;
                }
                if (Integer.parseInt(singleValueParamsMap.get("total_fee")) != WeChatPayService.instance.getWeChatPayPrice(order)) {
                    LoggerService.debug("wechat_pay_notify order total_fee erro {}", JsonUtils.toString(singleValueParamsMap));
                    pResponse.getWriter().print("failure");
                    return;
                }
                if (order.getStatus() == 2) {
                    pResponse.getWriter().print("success");
                    return;
                }
                String gameOrderId = order.getOrderId();
                MapNodeManager.getInstance().lockUser(order.getUserId());
                UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
                context.setCurrentUser(user);
                RPCPaymentReceipt.Response receiptResult = new RPCPaymentReceipt.Response();
                PaymentConf conf = PaymentConfManager.instance.getPaymentConf(order.getConfKey());
                receiptResult.result = new ViewReceiptResult();
                receiptResult.result.status = 1;
                receiptResult.result.sourceOrderId = sourceGameOrderId;
                receiptResult.result.itemId = conf.getProductId();
                RPCPay3PartyReceipt.Response response = PaymentService.instance.processReceiptResult(user, "wechatpay", reciptData, receiptResult, gameOrderId, user.getAOZCoinMap(), null);
                ViewService.instance.fillResponseMessage(response);
                response.commonResponse = context.getDefaultCommonResponse().getMessage();
                WorldMessageManager.instance.send(user.getId(), response);
                LoggerService.payError("wechat_pay_notify order successs status {}", JsonUtils.toString(singleValueParamsMap));
            } else {
                LoggerService.payError("wechat_pay_notify order unsuccesss status {}", JsonUtils.toString(singleValueParamsMap));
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
