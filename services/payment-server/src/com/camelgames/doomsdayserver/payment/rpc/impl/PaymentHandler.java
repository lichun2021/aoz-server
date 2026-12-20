package com.camelgames.doomsdayserver.payment.rpc.impl;

import com.camelgames.doomsdayserver.payment.bean.Subscription;
import com.camelgames.doomsdayserver.payment.bean.SuccessRecord;
import com.camelgames.doomsdayserver.payment.messagepack.messages.rpc.RPCIOSLookupOrderInfo;
import com.camelgames.doomsdayserver.payment.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.payment.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.payment.rpc.RequestContext;
import com.camelgames.doomsdayserver.payment.service.IosPaymentService;
import com.camelgames.doomsdayserver.payment.service.IosPaymentService.ServerResponseData;
import com.camelgames.doomsdayserver.payment.service.LoggerService;
import com.camelgames.doomsdayserver.payment.service.PaymentService;
import com.camelgames.doomsdayserver.payment.service.SubscriptionService;
import com.camelgames.messages.internalrpc.RPCCheckServerStatus;
import com.camelgames.messages.internalrpc.RPCPaymentAddPaymentResult;
import com.camelgames.messages.internalrpc.RPCPaymentCheckSubscription;
import com.camelgames.messages.internalrpc.RPCPaymentReceipt;
import com.camelgames.messages.internalrpc.RPCPaymentUserAOZCoinLog;
import com.camelgames.messages.internalrpc.RPCSuccessRecordFlameRefund;
import com.camelgames.messages.view.ViewPaymentSubscripon;
import com.camelgames.messages.view.ViewSuccessRecordFlameRefund;
import com.camelgames.messages.view.ViewUserAOZCoinLog;
import com.camelgames.messages.view.ViewUserJailBreakLog;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RPCAnnotation
public class PaymentHandler {

    @RPCMethodAnnotation(auth = false)
    public RPCCheckServerStatus.Response checkServerStatus(RequestContext content, RPCCheckServerStatus.Request request) {
        JdbcDBTool dbTool = PaymentService.instance.getDbTool();
        boolean ok = dbTool.checkHeal();
        RPCCheckServerStatus.Response response = new RPCCheckServerStatus.Response();
        response.statusOK = ok;
        return response;
    }

    @RPCMethodAnnotation
    public RPCPaymentUserAOZCoinLog.Response paymentUserFlameLog(RequestContext context, RPCPaymentUserAOZCoinLog.Request request) throws IOException {
        com.camelgames.PaymentDelivery.requireExternal();

        if (request.list != null) {
            for (ViewUserAOZCoinLog l : request.list) {
                PaymentService.instance.getDbTool().getJdbcTemplate().update(
                        "insert into user_flame_log_payment(user_id,flame,free_flame,gm_flame,date_id,create_time,game_order_id,server_id,uuid_str,refund_flame,refund_free_flame,refund_gm_flame) value (?,?,?,?,?,?,?,?,?,?,?,?)", new Object[] { l.userId,
                                l.aozCoin, l.freeAOZCoin, l.gmAOZCoin, l.dateId, l.createTime, l.gameOrderId, l.serverId, l.uuidStr, l.refundAOZCoin, l.refundFreeAOZCoin, l.refundGmAOZCoin });
            }
        }
        if (request.jailBreakList != null) {
            for (ViewUserJailBreakLog l : request.jailBreakList) {
                PaymentService.instance.getDbTool().getJdbcTemplate().update(
                        "insert into user_jail_break_log_payment(user_id,gid,create_time,source_order_id,game_order_id,receipt,product_id,server_id,uuid_str, " +
                                "original_purchase_date, quantity, original_purchase_date_pst, purchase_date_ms, purchase_date, original_transaction_id, in_app_ownership_type, " +
                                "unique_identifier, original_purchase_date_ms, transaction_id, unique_vendor_identifier, version_external_identifier, item_id, app_item_id, " +
                                "purchase_date_pst, bvrs, is_trial_period, bid, is_in_intro_offer_period, device_id, uuid) value (?,?,?,?,?,?,?,?,?,?, ?, ?, ?, ?, ?, ?, ?, ?, ?," +
                                " ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        new Object[] { l.userId, l.gid, l.createTime, l.sourceOrderId, l.gameOrderId, l.receipt, l.productId, l.serverId, l.uuidStr, l.original_purchase_date, l.quantity,
                                l.original_purchase_date_pst, l.purchase_date_ms, l.purchase_date, l.original_transaction_id, l.in_app_ownership_type, l.unique_identifier, l.original_purchase_date_ms,
                                l.transaction_id, l.unique_vendor_identifier, l.version_external_identifier, l.item_id, l.app_item_id, l.purchase_date_pst, l.bvrs, l.is_trial_period, l.bid,
                                l.is_in_intro_offer_period, l.deviceId, l.uuid });
            }
        }

        RPCPaymentUserAOZCoinLog.Response response = new RPCPaymentUserAOZCoinLog.Response();
        response.status = 1;
        return response;
    }

    @RPCMethodAnnotation
    public RPCPaymentReceipt.Response payFrom3PartyReceipt(RequestContext context, RPCPaymentReceipt.Request request) throws IOException {
        RPCPaymentReceipt.Response response = new RPCPaymentReceipt.Response();
        response.paymentVersion=RPCPaymentReceipt.VERSION;
        if (request==null || !Integer.valueOf(RPCPaymentReceipt.VERSION).equals(request.paymentVersion))
            throw com.camelgames.rpc.RPCExceptions.error(com.camelgames.rpc.RPCErrorType.ErrorDataError);
        com.camelgames.PaymentDelivery.requireExternal();
        if (Boolean.TRUE.equals(request.probe) && request.receipt==null && request.source==null && request.uid==null
                && request.iosTransactionId==null && request.channel==null && request.gameOrderId==null
                && request.iosType==null && !request.isSubscripon && Float.compare(request.amount,0f)==0) {
            response.probeStatus=RPCPaymentReceipt.READY;
            return response;
        }
        if (!Boolean.FALSE.equals(request.probe) || request.uid==null || request.uid<=0 ||
                request.receipt==null || request.source==null)
            throw com.camelgames.rpc.RPCExceptions.error(com.camelgames.rpc.RPCErrorType.ErrorDataError);
        response.result = PaymentService.instance
                .manager3PartyReceipt(request.source, request.receipt, request.uid, request.isSubscripon, request.amount, request.channel, request.iosTransactionId, request.iosType).toView();
        PaymentService.instance.bindReceiptKind(request.source,request.uid,response.result);
        return response;
    }

    @RPCMethodAnnotation
    public RPCSuccessRecordFlameRefund.Response RPCPaymentRefundFlameLog(RequestContext context, RPCSuccessRecordFlameRefund.Request request) throws IOException {
        com.camelgames.PaymentDelivery.requireExternal();
        for (ViewSuccessRecordFlameRefund f : request.realOrders) {
            PaymentService.instance.getDbTool().getJdbcTemplate().update(
                    "INSERT INTO `success_record_flame_refund` (`user_id`, `server_id`, `source_order_id`, `game_order_id`, `source_create_time`, `source_refund_time`, `refund_source_order_id`, `refund_game_order_id`, `refund_create_time`, `amount_new`, `record_flame`) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    new Object[] { request.refundOrder.userId, request.refundOrder.serverId, request.refundOrder.sourceOrderId, request.refundOrder.gameOrderId, request.refundOrder.orderCreateTime,
                            request.refundOrder.orderRefundTime, f.sourceOrderId, f.gameOrderId, f.orderCreateTime, f.amountNew, f.flame });
        }

        RPCSuccessRecordFlameRefund.Response response = new RPCSuccessRecordFlameRefund.Response();
        response.status = 1;
        return response;
    }

    @RPCMethodAnnotation
    public RPCPaymentAddPaymentResult.Response addSuccessRecordInternal(RequestContext context, RPCPaymentAddPaymentResult.Request request) throws IOException {
        RPCPaymentAddPaymentResult.Response response = new RPCPaymentAddPaymentResult.Response();
        response.paymentVersion=RPCPaymentAddPaymentResult.VERSION;
        response.status=0;
        com.camelgames.PaymentDelivery.requireExternal();
        if (request!=null && Integer.valueOf(RPCPaymentAddPaymentResult.VERSION).equals(request.paymentVersion)) {
            if (Boolean.TRUE.equals(request.probe) && request.paymentResult==null) {
                response.status=RPCPaymentAddPaymentResult.READY;
            } else if (Boolean.FALSE.equals(request.probe) && request.paymentResult!=null) {
                response.status=PaymentService.instance.addPaymentSuccessRecordInternal(request.paymentResult);
            }
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCPaymentCheckSubscription.Response checkSubscriponInternal(RequestContext context, RPCPaymentCheckSubscription.Request request) throws IOException {
        com.camelgames.PaymentDelivery.requireExternal();
        Subscription sub = SubscriptionService.instance.getSubscription(request.uid);
        ViewPaymentSubscripon viewSub = new ViewPaymentSubscripon();
        if (sub != null) {
            if (request.isNew) {
                sub = SubscriptionService.instance.checkOrderFromGoogle(sub);
            }
            viewSub.gameOrderId = sub.getGameOrderId();
            viewSub.buyChannel = sub.getBuyChannel();
            viewSub.expiryTime = sub.getExpiryTime();
            viewSub.active = sub.isActive();
            viewSub.productId = sub.getProductId();
            viewSub.sourceOrderId = sub.getSourceOrderId();
            viewSub.startTime = sub.getStartTime();
            viewSub.subSourceOrderId = sub.getCurrentOrderId();
            viewSub.userId = sub.getUserId();
            viewSub.checkStatus = sub.getCheckStatus();
            viewSub.mainOrderState = sub.getMainOrderState();
            if (! sub.isActive() && ! sub.isCancelSync() && sub.getNewOrder() != null) {
                sub.setCancelSync(true);
                SubscriptionService.instance.updateSubscription(sub);
            }
        } else {
            LoggerService.error("paymentCheckSubscripon error the subscripon data is null, user:" + request.uid + " game_order_id:" + request.gameOrderId);
            viewSub.checkStatus = 2;
        }
        RPCPaymentCheckSubscription.Response response = new RPCPaymentCheckSubscription.Response();
        response.paymentSubscripon = viewSub;
        return response;
    }

    @RPCMethodAnnotation
    public RPCIOSLookupOrderInfo.Response iosLookupOrderInfo(RequestContext content, RPCIOSLookupOrderInfo.Request request) throws Exception {
        com.camelgames.PaymentDelivery.requireExternal();
        RPCIOSLookupOrderInfo.Response response = new RPCIOSLookupOrderInfo.Response();
        List<Integer> iosTypes = IosPaymentService.instance.getIOSConfigType();
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<Map<String, Object>> list = new ArrayList<>();
        for (int iosType : iosTypes) {
            List<ServerResponseData> datas = IosPaymentService.instance.lookupOrderInfo(request.clientOrderId, iosType);
            if (datas != null) {
                for (ServerResponseData data : datas) {
                    Map<String, Object> map = data.transactionInfo;
                    Map<String, Object> result = new HashMap<>();
                    String transactionId = (String) map.get("transactionId");
                    result.put("inAppOwnershipType", (String) map.get("inAppOwnershipType"));
                    result.put("purchaseDate", format.format(new Date((Long) map.get("purchaseDate"))));
                    result.put("quantity", (Integer) map.get("quantity"));
                    result.put("productId", (String) map.get("productId"));
                    result.put("bundleId", (String) map.get("bundleId"));
                    result.put("transactionId", transactionId);
                    result.put("transactionReason", (String) map.get("transactionReason"));
                    result.put("environment", (String) map.get("environment"));
                    result.put("originalTransactionId", (String) map.get("originalTransactionId"));
                    result.put("signedDate", format.format(new Date((Long) map.get("signedDate"))));
                    result.put("originalPurchaseDate", format.format(new Date((Long) map.get("originalPurchaseDate"))));
                    result.put("storefront", (String) map.get("storefront"));
                    List<SuccessRecord> recordList = PaymentService.instance.getSuccessRecordBySourceOrderId(transactionId);
                    if(recordList == null || recordList.size()==0) {
                        recordList = PaymentService.instance.getSuccessRecordBySourceOrderId(request.clientOrderId);
                    }
                    if (recordList != null && recordList.size() > 0) {
                        result.put("userId", recordList.get(0).getUserId());
                        result.put("gameOrderId", recordList.get(0).getGameOrderId());
                    }
                    list.add(result);
                }
            }
        }
        response.transactions = JsonUtils.toString(list);
        return response;
    }

}
