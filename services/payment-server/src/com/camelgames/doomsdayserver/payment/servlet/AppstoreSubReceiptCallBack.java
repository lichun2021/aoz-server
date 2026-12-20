package com.camelgames.doomsdayserver.payment.servlet;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.Map;
import java.util.UUID;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.io.IOUtil;
import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.payment.rpc.RequestContext;
import com.camelgames.doomsdayserver.payment.service.AppstoreNotificationService;
import com.camelgames.doomsdayserver.payment.service.AppstoreNotificationService.AppstoreNotifyLog;
import com.camelgames.doomsdayserver.payment.service.AppstoreNotificationService.AppstreNotifyOrderLog;
import com.camelgames.doomsdayserver.payment.service.LoggerService;
import com.camelgames.doomsdayserver.payment.service.PaymentService;
import com.camelgames.tools.JsonUtils;

public class AppstoreSubReceiptCallBack extends HttpServlet {
    private static final long serialVersionUID = -7087788570938861489L;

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
        pRequest.setAttribute("logName", "appstorepaycallback");
        context.setHttpRequest(pRequest);
        InputStream is = null;
        String contentStr = null;
        try {
            // 数据格式,参见appstore_callback表数据
            context.begin();
            is = pRequest.getInputStream();
            contentStr = IOUtil.toString(is, "utf-8");
            LoggerService.debug("from app store sub callback:" + contentStr);
            Map map = JsonUtils.fromStringToMap(contentStr);
            String notificationVersion = (String) map.get("notificationVersion");
            if (StringUtils.equals(notificationVersion, "2.0")) {
                AppstoreNotificationService.receiveNotificationV2(map);
            } else {
                String notificationType = (String) map.get("notification_type");
                if (!StringUtils.equals(notificationType, "CONSUMPTION_REQUEST")) {
                    AppstoreNotifyLog log = new AppstoreNotifyLog();
                    log.nodifyId = UUID.randomUUID().toString();
                    log.time = System.currentTimeMillis();
                    log.notificationType = notificationType;
                    log.autoRenew = map.containsKey("auto_renew_status");
                    log.data = contentStr;
                        AppstoreNotificationService.notifyOrderRefundV1(map, log);                 
                    savelog(log);
                }
            }

            PrintWriter writer = pResponse.getWriter();
            writer.println("ok");
            writer.flush();
            context.end();
        } catch (Exception e) {
            LoggerService.error("appstorepaycallback error, data:" + contentStr, e);
            try {
                writeHtml(pResponse, "");
            } catch (Exception ex) {

            }
            context.fail();
        } finally {

        }

    }

    private void savelog(AppstoreNotifyLog log) {
        PaymentService.instance.saveAppstoreNotifyData(log.nodifyId, log.time, log.notificationType, log.getAllOrderId(), log.data, log.isUpdate());
        for (AppstreNotifyOrderLog orderLog : log.updateOrderList) {
            PaymentService.instance.saveAppstoreNotifyOrderData(log.nodifyId, log.time, log.notificationType, log.autoRenew, orderLog.originalTransactionId, orderLog.gameOrderId,
                    orderLog.autoRenewStatus, orderLog.userId, orderLog.originalTime);
        }

    }

    private void writeHtml(HttpServletResponse response, String content) throws IOException {
        PrintWriter out = response.getWriter();
        response.setContentType("text/html; charset=utf-8");
        out.print(content);
        out.flush();
    }

}
