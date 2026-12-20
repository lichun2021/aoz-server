package com.camelgames.doomsdayserver.payment.service;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.doomsdayserver.payment.ConstantConfig;
import com.camelgames.doomsdayserver.payment.bean.Subscription;
import com.camelgames.messages.internalrpc.RPCPaymentSubscriptionCancel;
import com.camelgames.messages.view.ViewPaymentResult;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import com.camelgames.tools.checkout.Purchase;
import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.util.Utils;
import com.google.api.services.androidpublisher.AndroidPublisher;
import com.google.api.services.androidpublisher.AndroidPublisher.Purchases.Subscriptions.Cancel;
import com.google.api.services.androidpublisher.AndroidPublisher.Purchases.Subscriptions.Refund;
import com.google.api.services.androidpublisher.AndroidPublisher.Purchases.Subscriptions.Revoke;
import com.google.api.services.androidpublisher.model.SubscriptionPurchase;

public class SubscriptionService {
    public static SubscriptionService instance;
    JdbcDBTool dbTool;
    ScheduledExecutorService scheduledService = Executors.newScheduledThreadPool(10);

    public SubscriptionService() {
        instance = this;
    }

    public void init() {
        if (!com.camelgames.PaymentDelivery.external()) return;
        Executors.newSingleThreadScheduledExecutor().scheduleWithFixedDelay(new Runnable() {

            @Override
            public void run() {
                if (ConstantConfig.is_main_server) {
                    try {
                        LoggerService.debug("SubscriptionService load start");
                        checkExpiryTimeOrder();
                        LoggerService.debug("SubscriptionService load finished");
                    } catch (Throwable e) {
                        LoggerService.error("SubscriptionService load error", new RuntimeException(e));
                    }

                    try {
                        LoggerService.debug("check subscription cancel start");
                        sendCancelSubscriptionNotice();
                        LoggerService.debug("check subscription cancel finished");
                    } catch (Throwable e) {
                        LoggerService.error("check subscription cancel error", new RuntimeException(e));
                    }
                }
            }

        }, 15000, Time.Minute, TimeUnit.MILLISECONDS);
    }

    private List<Subscription> getAllExpiryTimeOrder() {
        @SuppressWarnings("unchecked")
        List<Subscription> list = (List<Subscription>) dbTool.getJdbcTemplate().query("select * from  subscription where active=1 and unix_timestamp(now())*1000 > expiry_time ;",
                new ResultSetExtractor() {

                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<Subscription> list = new ArrayList<Subscription>();
                        if (rs.next()) {
                            Subscription sub = new Subscription();
                            sub.processRow(rs);
                            list.add(sub);
                        }
                        return list;
                    }
                });
        return list;

    }

    private void checkExpiryTimeOrder() throws FileNotFoundException, IOException {
        List<Subscription> list = getAllExpiryTimeOrder();
        LoggerService.debug("SubscriptionService load size=" + list.size());
        if (list.size() > 0) {
            AndroidPublisher publisher = getPublisher();
            for (Subscription sub : list) {
                try {
                    checkOrderFromGoogle(publisher, sub);
                } catch (Exception e) {
                    LoggerService.error("check subscription from google error", e);
                    sub.setCheckStatus(Subscription.check_status_unknow);
                    this.updateSubscription(sub);
                }
            }

        }

    }

    public void createSubscription(Subscription sub) {
        com.camelgames.PaymentDelivery.requireExternal();
        dbTool.getJdbcTemplate()
                .update("insert into subscription (user_id,source_order_id,game_order_id,product_id,buy_channel,price_currency_code,price_amount_micros,start_time,expiry_time,active,purchase_token,cancel_reason, current_order_id,payment_state,purchase_type,check_status,auto_renewing,cancel_result,linked_purchase_token,sync_time,main_order_state,new_order,amount,cancel_sync) values(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                        new Object[] { sub.getUserId(), sub.getSourceOrderId(), sub.getGameOrderId(), sub.getProductId(), sub.getBuyChannel(), sub.getPriceCurrencyCode(), sub.getPriceAmountMicros(),
                                sub.getStartTime(), sub.getExpiryTime(), sub.isActive(), sub.getPurchaseToken(), sub.getCancelReason(), sub.getCurrentOrderId(), sub.getPaymentState(),
                                sub.getPurchaseType(), sub.getCheckStatus(), sub.isAutoRenewing(), sub.getCancelSurveyResult(), sub.getLinkedPurchaseToken(), sub.getSyncTime(),
                                sub.getMainOrderState(), sub.getNewOrder(), sub.getAmount(), sub.isCancelSync() });
    }

    public void updateSubscription(Subscription sub) {
        dbTool.getJdbcTemplate()
                .update("update subscription set source_order_id=?,game_order_id=?,product_id=?,buy_channel=?,price_currency_code=?,price_amount_micros=?,start_time=?,expiry_time=?,active=?,purchase_token=?,cancel_reason=?,current_order_id=?,payment_state=?,purchase_type=?,check_status=?,auto_renewing=?,cancel_result=?,linked_purchase_token=?,sync_time=?,main_order_state=?,new_order=?, amount=?, cancel_sync=? where user_id=?",
                        new Object[] { sub.getSourceOrderId(), sub.getGameOrderId(), sub.getProductId(), sub.getBuyChannel(), sub.getPriceCurrencyCode(), sub.getPriceAmountMicros(),
                                sub.getStartTime(), sub.getExpiryTime(), sub.isActive(), sub.getPurchaseToken(), sub.getCancelReason(), sub.getCurrentOrderId(), sub.getPaymentState(),
                                sub.getPurchaseType(), sub.getCheckStatus(), sub.isAutoRenewing(), sub.getCancelSurveyResult(), sub.getLinkedPurchaseToken(), sub.getSyncTime(),
                                sub.getMainOrderState(), sub.getNewOrder(), sub.getAmount(), sub.isCancelSync(), sub.getUserId() });
    }

    public Subscription getSubscription(long userId) {
        Subscription sub = (Subscription) dbTool.getJdbcTemplate().query("select * from subscription where user_id= ? ", new Object[] { userId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                Subscription sub = null;
                if (rs.next()) {
                    sub = new Subscription();
                    sub.processRow(rs);
                }
                return sub;
            }
        });
        return sub;
    }

    public Subscription searchSubscriptionByToken(String purchaseToken) {
        Subscription sub = (Subscription) dbTool.getJdbcTemplate().query("select * from subscription where purchase_token= ? ", new Object[] { purchaseToken }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                Subscription sub = null;
                if (rs.next()) {
                    sub = new Subscription();
                    sub.processRow(rs);

                }
                return sub;
            }
        });
        return sub;

    }

    public void createSubscription(long userId, Purchase purchase, float amount) {
        com.camelgames.PaymentDelivery.requireExternal();
        Subscription oldsub = this.getSubscription(purchase.getDeveloperPayload(), purchase.getOrderId(), purchase.getToken());
        if (oldsub != null) {
            return;
        }
        Subscription sub = this.getSubscription(userId);
        String sourceOrderId = purchase.getOrderId();
        String subSourceOrderid = purchase.getOrderId();
        if (sourceOrderId.contains("..")) {
            sourceOrderId = sourceOrderId.split("\\.\\.")[0];
        }
        if (sub == null) {
            sub = new Subscription();
            sub.setUserId(userId);
            sub.setBuyChannel("camel_google");
            String gameOrderId = purchase.getDeveloperPayload();
            sub.setGameOrderId(gameOrderId);
            sub.setSourceOrderId(sourceOrderId);
            sub.setProductId(purchase.getSku());
            sub.setPurchaseToken(purchase.getToken());
            sub.setExpiryTime(0);
            sub.setProductId(purchase.getSku());
            sub.setStartTime(System.currentTimeMillis());
            sub.setCurrentOrderId(subSourceOrderid);
            sub.setAutoRenewing(purchase.isAutoRenewing());
            sub.setActive(true);
            sub.setMainOrderState(0);
            sub.setAmount(amount);
            this.createSubscription(sub);
        } else {
            sub.setBuyChannel("camel_google");
            String gameOrderId = purchase.getDeveloperPayload();
            sub.setGameOrderId(gameOrderId);
            sub.setSourceOrderId(sourceOrderId);
            sub.setProductId(purchase.getSku());
            sub.setPurchaseToken(purchase.getToken());
            sub.setExpiryTime(0);
            sub.setActive(true);
            sub.setProductId(purchase.getSku());
            sub.setStartTime(System.currentTimeMillis());
            sub.setCurrentOrderId(subSourceOrderid);
            sub.setAutoRenewing(purchase.isAutoRenewing());
            sub.setMainOrderState(0);
            sub.setLinkedPurchaseToken(null);
            sub.setAmount(amount);
            sub.setNewOrder(null);
            sub.setCancelSync(false);
            this.updateSubscription(sub);

        }
    }

    public AndroidPublisher getPublisher() throws FileNotFoundException, IOException {
        com.camelgames.PaymentDelivery.requireExternal();
        GoogleCredential credential = GoogleCredential.fromStream(new FileInputStream("conf/War and Order-efc397e8169b.json")).createScoped(
                Collections.singleton("https://www.googleapis.com/auth/androidpublisher"));
        AndroidPublisher publisher = new AndroidPublisher.Builder(Utils.getDefaultTransport(), Utils.getDefaultJsonFactory(), credential).setApplicationName("com.camelgames.superking").build();
        return publisher;

    }

    public Subscription checkOrderFromGoogle(Subscription sub) throws IOException {
        com.camelgames.PaymentDelivery.requireExternal();
        AndroidPublisher publisher = getPublisher();
        return checkOrderFromGoogle(publisher, sub);
    }

    public Subscription checkOrderFromGoogle(AndroidPublisher publisher, Subscription sub) throws IOException {
        com.camelgames.PaymentDelivery.requireExternal();
        SubscriptionPurchase subscriptionPurchase = publisher.purchases().subscriptions().get("com.camelgames.superking", sub.getProductId(), sub.getPurchaseToken()).execute();
        if (subscriptionPurchase != null) {
            LoggerService.debug("check subscription from google, user=" + sub.getUserId() + " gameOrder=" + sub.getGameOrderId() + " result:" + subscriptionPurchase.toPrettyString());
            int mainOrderState = 0;
            Integer paymentState = subscriptionPurchase.getPaymentState();// 0浠樻绛夊緟涓�,1宸叉敹鍒颁粯娆�,2鍏嶈垂璇曠敤
            if (paymentState != null) {
                sub.setPaymentState(paymentState);
                if (paymentState == 2) {
                    mainOrderState = -2;
                    // setSubscriptionOrderMojoState(sub.getGameOrderId(),sub.getSourceOrderId(),sub.getUserId(),-2);
                }
            }
            String linkedPurchaseToken = (String) subscriptionPurchase.get("linkedPurchaseToken");
            // 褰撳墠token涓嶄竴鏍�
            if (linkedPurchaseToken != null && !StringUtils.equals(linkedPurchaseToken, sub.getPurchaseToken())) {
                // 涓婄骇linktoken娌℃湁鍋氳褰�
                if (!StringUtils.equals(linkedPurchaseToken, sub.getLinkedPurchaseToken())) {
                    Subscription otherSubscription = searchSubscriptionByToken(linkedPurchaseToken);
                    // 鎶婁笂绾inktoken鐨勮鍗曚负鏃犳晥
                    if (otherSubscription != null && otherSubscription.getUserId() != sub.getUserId()) {
                        otherSubscription.setActive(false);
                        otherSubscription.setNewOrder(sub.getSourceOrderId());
                        this.updateSubscription(otherSubscription);
                    }
                    mainOrderState = -1;
                    // setSubscriptionOrderMojoState(sub.getGameOrderId(),sub.getSourceOrderId(),sub.getUserId(),-1);
                }
            }
            sub.setMainOrderState(mainOrderState);
            if (!StringUtils.equals(linkedPurchaseToken, sub.getLinkedPurchaseToken())) {
                sub.setLinkedPurchaseToken(linkedPurchaseToken);
            }
            sub.setAutoRenewing(subscriptionPurchase.getAutoRenewing());

            sub.setGameOrderId(subscriptionPurchase.getDeveloperPayload());
            sub.setPriceAmountMicros(subscriptionPurchase.getPriceAmountMicros());
            sub.setPriceCurrencyCode(subscriptionPurchase.getPriceCurrencyCode());
            if (subscriptionPurchase.getCancelReason() != null) {
                sub.setCancelReason(subscriptionPurchase.getCancelReason());
            }
            if ((BigDecimal) subscriptionPurchase.get("purchaseType") != null) {
                sub.setPurchaseType(((BigDecimal) subscriptionPurchase.get("purchaseType")).intValue());
            }
            if (subscriptionPurchase.get("cancelSurveyResult") != null) {
                // setCancelResult
            }
            sub.setExpiryTime(subscriptionPurchase.getExpiryTimeMillis());
            if (System.currentTimeMillis() < sub.getExpiryTime()) {
                sub.setActive(true);
            } else {
                if (!subscriptionPurchase.getAutoRenewing()) {
                    sub.setActive(false);
                } else {
                    sub.setActive(false);
                }
            }
            String sourceOrderId = (String) subscriptionPurchase.get("orderId");
            String subOrderId = sourceOrderId;

            if (subOrderId.contains("..")) {
                sourceOrderId = subOrderId.split("\\.\\.")[0];
            }
            LoggerService.debug("check subscription from google, update order=" + sourceOrderId + " sub=" + subOrderId);

            if (!StringUtils.equals(subOrderId, sub.getCurrentOrderId())) {
                sub.setCurrentOrderId(subOrderId);
                sub.setSourceOrderId(sourceOrderId);
                addGoogleSubscriptionOrderPaymentSuccess(sub.getUserId(), sub.getGameOrderId(), sub);
            }
            sub.setCheckStatus(Subscription.check_status_success);
            sub.setSyncTime(System.currentTimeMillis());
            updateSubscription(sub);
        } else {
            sub.setCheckStatus(Subscription.check_status_failed);
            updateSubscription(sub);
            LoggerService.debug("check subscription from google, user=" + sub.getUserId() + " gameOrder=" + sub.getGameOrderId() + " result: null");

        }
        return sub;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public void cancel(AndroidPublisher publisher, Subscription sub) throws IOException {
        com.camelgames.PaymentDelivery.requireExternal();
        // SubscriptionPurchase subscriponPurchase =
        // publisher.purchases().subscriptions().get("com.camelgames.superking",
        // sub.getProductId(), sub.getPurchaseToken()).execute();
        Cancel cancel = publisher.purchases().subscriptions().cancel("com.camelgames.superking", sub.getProductId(), sub.getPurchaseToken());
        cancel.execute();

    }

    public void refund(AndroidPublisher publisher, Subscription sub) throws IOException {
        com.camelgames.PaymentDelivery.requireExternal();
        // SubscriptionPurchase subscriponPurchase =
        // publisher.purchases().subscriptions().get("com.camelgames.superking",
        // sub.getProductId(), sub.getPurchaseToken()).execute();
        Refund refund = publisher.purchases().subscriptions().refund("com.camelgames.superking", sub.getProductId(), sub.getPurchaseToken());
        refund.execute();

    }

    public void revoke(AndroidPublisher publisher, Subscription sub) throws IOException {
        com.camelgames.PaymentDelivery.requireExternal();
        // SubscriptionPurchase subscriponPurchase =
        // publisher.purchases().subscriptions().get("com.camelgames.superking",
        // sub.getProductId(), sub.getPurchaseToken()).execute();
        Revoke revoke = publisher.purchases().subscriptions().revoke("com.camelgames.superking", sub.getProductId(), sub.getPurchaseToken());
        revoke.execute();

    }

    private Subscription getSubscription(String gameOrderId, String sourceOrderId, String token) {

        Subscription sub = (Subscription) dbTool.getJdbcTemplate().query("select * from subscription where game_order_id=? and source_order_id= ? and purchase_token=?",
                new Object[] { gameOrderId, sourceOrderId, token }, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        Subscription sub = null;
                        if (rs.next()) {
                            sub = new Subscription();
                            sub.processRow(rs);
                        }
                        return sub;
                    }
                });
        return sub;
    }

    private void setSubscriptionOrderMojoState(String gameOrderId, String sourceOrderId, long userId, int mojoFlag) {
        dbTool.getJdbcTemplate().update(" update success_record set amount=0,item_mojo=" + mojoFlag + " where game_order_id=? and source_order_id=? and user_id=?",
                new Object[] { gameOrderId, sourceOrderId, userId });

    }

    private void addGoogleSubscriptionOrderPaymentSuccess(long userId, String gameOrderId, Subscription sub) {
        try {
            boolean isExist = PaymentService.instance.checkPaymentOrderAndUserIdExist(sub.getCurrentOrderId(), userId);
            LoggerService.debug("check subscription from google new order id exist=" + isExist + ", user=" + sub.getUserId() + " gameOrder=" + sub.getGameOrderId() + " rootOrderId="
                    + sub.getSourceOrderId() + " currentOrderId=" + sub.getCurrentOrderId());
            if (!isExist) {
                ViewPaymentResult paymentResult = (ViewPaymentResult) dbTool.getJdbcTemplate().query("select * from success_record where game_order_id=? and source_order_id=? and user_id=?  ",
                        new Object[] { gameOrderId, sub.getSourceOrderId(), userId }, new ResultSetExtractor() {
                            @Override
                            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                                ViewPaymentResult result = null;
                                if (rs.next()) {
                                    result = new ViewPaymentResult();
                                    result.serverId = rs.getInt("server_id");
                                    result.paymentChannel = rs.getString("payment_channel");
                                    result.sourceOrderId = rs.getString("source_order_id");
                                    result.gameOrderId = rs.getString("game_order_id");
                                    result.gid = rs.getInt("gid");
                                    result.currencyAmount = rs.getFloat("amount");
                                    result.userId = rs.getLong("user_id");
                                    result.mojo = rs.getInt("mojo");
                                    result.freeMojo = rs.getInt("free_mojo");
                                    result.totalMojo = rs.getInt("total_mojo");
                                    result.totalFreeMojo = rs.getInt("total_free_mojo");
                                    result.createTime = rs.getLong("create_time");
                                    result.userName = rs.getString("user_name");
                                    result.level = rs.getInt("level");
                                    result.cityLevel = rs.getInt("city_level");
                                    result.countryCode = rs.getString("country_code");
                                    result.userChannel = rs.getString("user_channel");
                                    result.rewards = JsonUtils.fromStringToList(rs.getString("rewards"));
                                    result.source = rs.getString("source");
                                    result.redeem = rs.getBoolean("redeem");
                                    result.itemMojo = rs.getInt("item_mojo");
                                }
                                return result;
                            }
                        });
                LoggerService.debug("check subscription from google add new success_record rootOrder exist=" + (paymentResult != null) + " paymentstatus=" + sub.getPaymentState() + ", user="
                        + sub.getUserId() + " gameOrder=" + sub.getGameOrderId() + " rootOrderId=" + sub.getSourceOrderId() + " currentOrderId=" + sub.getCurrentOrderId());
                if (paymentResult != null) {
                    // if(sub.getPaymentState()>0 &&
                    // !StringUtils.equals(sub.getSourceOrderId(),sub.getCurrentOrderId())){
                    // dbTool.getJdbcTemplate()
                    // .update(" update success_record set amount=0, item_mojo=-1 where game_order_id=?  and source_order_id=? and user_id=?",new
                    // Object[] { gameOrderId,sub.getSourceOrderId(), userId });
                    // }
                    dbTool.getJdbcTemplate()
                            .update(" insert into success_record(server_id,payment_channel,source_order_id,game_order_id,gid,amount,user_id,mojo,"
                                    + "free_mojo,total_mojo,total_free_mojo,create_time,user_name,level,city_level,country_code,user_channel,rewards,source,redeem,item_mojo) value (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                                    new Object[] { paymentResult.serverId, paymentResult.paymentChannel, sub.getCurrentOrderId(), paymentResult.gameOrderId, paymentResult.gid, sub.getAmount(),
                                            paymentResult.userId, paymentResult.mojo, paymentResult.freeMojo, paymentResult.totalMojo, paymentResult.totalFreeMojo, System.currentTimeMillis(),
                                            paymentResult.userName, paymentResult.level, paymentResult.cityLevel, paymentResult.countryCode, paymentResult.userChannel,
                                            JsonUtils.toString(paymentResult.rewards), paymentResult.source, paymentResult.redeem, 0 });
                }
            }
        } catch (Exception e) {
            LoggerService.error("check add google subscription order error,user_id=" + userId + " gameOrderId=" + gameOrderId + " sourceOrderId=" + sub.getCurrentOrderId(), e);
        }
    }

    public void sendCancelSubscriptionNotice() {
        com.camelgames.PaymentDelivery.requireExternal();
        @SuppressWarnings("unchecked")
        List<Subscription> subs = (List<Subscription>) dbTool.getJdbcTemplate().query("select * from subscription where active=? and cancel_sync=?  and new_order is not null ",
                new Object[] { false, false }, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<Subscription> subs = new ArrayList<Subscription>();
                        while (rs.next()) {
                            Subscription sub = new Subscription();
                            sub.processRow(rs);
                            subs.add(sub);
                        }
                        return subs;
                    }
                });
        LoggerService.debug("check subscription cancel notic size=" + subs.size());
        if (subs.size() > 0) {
            String ids = "";
            for (Subscription sub : subs) {
                if (ids.length() > 0) {
                    ids = ids + ",";
                }
                ids = ids + sub.getUserId();
            }
            List<Map> userList = dbTool.getJdbcTemplate().queryForList(
                    " select user.id as user_id,server_id,internal_ip,tcp_port,http_port from (select id,server_id from aoz_sso.user_account where id in(" + ids
                            + ")) user left join superking_sso.server_info server on server.id=user.server_id left join aoz_sso.host_info host on host.id=user.server_id");
            Map<Long, Map> userMap = new HashMap<Long, Map>();
            for (Map map : userList) {
                userMap.put((Long) map.get("user_id"), map);
            }
            LoggerService.debug("check subscription cancel notic get user size=" + userList.size());
            for (Subscription sub : subs) {
                long userId = sub.getUserId();
                Map map = userMap.get(userId);
                if (map == null) {
                    LoggerService.error("check subscription cancel error, user=" + userId + " server_info is null");
                    continue;
                }
                String ip = (String) map.get("internal_ip");
                Integer port = (Integer) map.get("http_port");
                if (ip == null || port == null) {
                    LoggerService.error("scheck subscription cancel error, ip port is null,url=" + ip + ":" + port + " user=" + userId);
                    continue;
                }
                RPCPaymentSubscriptionCancel.Request request = new RPCPaymentSubscriptionCancel.Request();
                request.gameOrderId = sub.getGameOrderId();
                request.userId = sub.getUserId();
                try {
                    RPCPaymentSubscriptionCancel.Response result = ServerUtility.call(ip + ":" + port, request, RPCPaymentSubscriptionCancel.Response.class);
                    if (result.success && result.status) {
                        sub.setCancelSync(true);
                        this.updateSubscription(sub);
                        LoggerService.debug("check subscription cancel success, server=" + map.get("server_id") + ",url=" + ip + ":" + port + " user=" + userId);
                    } else {
                        LoggerService.error("send subscription cancel notic error, result error user=" + userId + " result:" + result.toString());
                    }
                } catch (Exception e) {
                    LoggerService.error("send subscription cancel notic error, user=" + userId, e);
                }
            }
        }
    }

    public static void main(String[] args) {

        GoogleCredential credential;
        try {
            credential = GoogleCredential.fromStream(new FileInputStream("conf/War and Order-efc397e8169b.json")).createScoped(
                    Collections.singleton("https://www.googleapis.com/auth/androidpublisher"));
            AndroidPublisher publisher = new AndroidPublisher.Builder(Utils.getDefaultTransport(), Utils.getDefaultJsonFactory(), credential).setApplicationName("com.camelgames.superking").build();
            SubscriptionPurchase subscriponPurchase = publisher
                    .purchases()
                    .subscriptions()
                    .get("com.camelgames.superking", "com.camelgames.superking.packx1",
                            "ndioehhoddffimljohcnaaag.AO-J1OyRtyFE4kOayZeRq1DkAOtjkwBJrl_u7584Cmh2bpB6Q6pU8NPQ5VaDVpkkX4Nv1Ilft0QKWqlsliNbnjcuHXzbfKCXwXmYsfl1kbtZ9vajEcFelvcFc6G70zjQMacfIXEhbyoyIEMN3sVGHXPv5ugPf3OLKQ")
                    .execute();

            System.out.println(subscriponPurchase.getPaymentState());
            System.out.println(subscriponPurchase.get("status"));
            System.out.print(subscriponPurchase.toPrettyString());
        } catch (FileNotFoundException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }
}
