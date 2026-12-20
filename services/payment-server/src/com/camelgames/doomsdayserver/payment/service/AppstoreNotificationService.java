package com.camelgames.doomsdayserver.payment.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.json.simple.JSONArray;

public class AppstoreNotificationService {
    private static final String REFUNDED_STATUS = "REFUND";

    @SuppressWarnings("unused")
    public static void notifyOrderRefundV1(Map map, AppstoreNotifyLog log) throws IOException {
        com.camelgames.PaymentDelivery.requireExternal();
        String environment = (String) map.get("environment");
        boolean isSandBox = StringUtils.equals(environment, "SandBox");
        String notification_type = (String) map.get("notification_type");
        String password = (String) map.get("password");
        Map unified_receiptMap = map;
        if (map.containsKey("unified_receipt")) {
            unified_receiptMap = (Map) map.get("unified_receipt");
        }
        // 退款的订单不存在，不处理
        if (REFUNDED_STATUS.equalsIgnoreCase(notification_type)) {
            JSONArray latestReceiptMapArray = (JSONArray) unified_receiptMap.get("latest_receipt_info");
            if (latestReceiptMapArray == null) {
                return;
            }
            for (Object obj : latestReceiptMapArray) {
                Map latestReceiptMap = (Map) obj;
                String sourceOrderId = (String) latestReceiptMap.get("transaction_id");
                log.addOrderId(sourceOrderId);
                try {
                    String product_id = (String) latestReceiptMap.get("product_id");
                    long refundTime = Long.parseLong(latestReceiptMap.get("cancellation_date_ms").toString());
                    String gameOrderId = PaymentService.instance.getIOSGameORderIdBySourceOrderId(sourceOrderId);
                    if (gameOrderId != null) {
                        int isUpdate = PaymentService.instance.updateOrderRefundStatus(gameOrderId);
                        if (isUpdate > 0) {
                            AppstreNotifyOrderLog orderLog = new AppstreNotifyOrderLog();
                            orderLog.originalTransactionId = sourceOrderId;
                            orderLog.gameOrderId = gameOrderId;
                            orderLog.originalTime = refundTime;
                            log.addUpdate(orderLog);
                        }

                    } else {
                        LoggerService.error(" Appstore callback the receive refund order event is not exist order=" + sourceOrderId);
                    }
                } catch (Exception e) {
                    LoggerService.error(" Appstore callback the receive refund order error order=" + sourceOrderId, e);
                }
            }
        }
    }

    public static void receiveNotificationV2(Map map) {
        com.camelgames.PaymentDelivery.requireExternal();
    }

    public static class AppstoreNotifyLog {
        public String nodifyId;
        public long time;
        public String data;
        public String notificationType;
        public boolean autoRenew;
        public List<String> allOrders = new ArrayList<>();
        public List<AppstreNotifyOrderLog> updateOrderList = new ArrayList<AppstreNotifyOrderLog>();

        public void addOrderId(String orderId) {
            allOrders.add(orderId);
        }

        public String getAllOrderId() {
            return StringUtils.join(allOrders, ",");
        }

        public void addUpdate(AppstreNotifyOrderLog orderLog) {
            updateOrderList.add(orderLog);
        }

        public boolean isUpdate() {
            return updateOrderList.size() > 0;
        }
    }

    public static class AppstreNotifyOrderLog {
        public String originalTransactionId;
        public String gameOrderId;
        public int autoRenewStatus;
        public long userId;
        public long originalTime;

    }

}
