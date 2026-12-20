package com.camelgames.doomsdayserver.payment.service;

import com.camelgames.doomsdayserver.payment.ConstantConfig;
import com.camelgames.doomsdayserver.payment.bean.CamelPaymentOrder;
import com.camelgames.doomsdayserver.payment.bean.CamelPaymentOrder.CamelOrderStatus;
import com.camelgames.doomsdayserver.payment.bean.ChannelOrderCheckConfig;
import com.camelgames.doomsdayserver.payment.bean.ChannelOrderCheckConfig.ChannelOrderCheckType;
import com.camelgames.doomsdayserver.payment.bean.DouyinPaymentOrder;
import com.camelgames.doomsdayserver.payment.bean.GooglePayInfoConf;
import com.camelgames.doomsdayserver.payment.bean.IosVerifyConfig;
import com.camelgames.doomsdayserver.payment.bean.ReceiptResult;
import com.camelgames.doomsdayserver.payment.bean.RefundConfig;
import com.camelgames.doomsdayserver.payment.bean.SuccessRecord;
import com.camelgames.doomsdayserver.payment.bean.UserData;
import com.camelgames.doomsdayserver.payment.messagepack.messages.rpc.RPCCamelPaymentReceipt;
import com.camelgames.doomsdayserver.payment.messagepack.messages.rpc.RPCDouyinPaymentReceipt;
import com.camelgames.doomsdayserver.payment.messagepack.messages.rpc.RPCGmPaymentRefund;
import com.camelgames.doomsdayserver.payment.service.IosPaymentService.ServerResponseData;
import com.camelgames.doomsdayserver.payment.service.google.GooglePublisher;
import com.camelgames.doomsdayserver.payment.utils.OnestoreTools;
import com.camelgames.messages.view.ViewPaymentResult;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.MathUtils;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import com.camelgames.tools.checkout.Base64;
import com.camelgames.tools.checkout.Purchase;
import com.camelgames.tools.checkout.Security;
import com.camelgames.tools.checkout.Security3v;
import com.camelgames.tools.tuple.Tuple2;
import com.camelgames.tools.tuple.Tuples;
import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.util.Utils;
import com.google.api.services.androidpublisher.AndroidPublisher;
import com.google.api.services.androidpublisher.model.ProductPurchase;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.security.PublicKey;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@SuppressWarnings("rawtypes")
public class PaymentService {
    public static PaymentService instance;
    JdbcDBTool dbTool;
    JdbcDBTool readDBTool;
    JdbcDBTool ssoDBTool;
    public static int appstore_sadBox_code = 21007;// appstore校验，沙盒错误返回码
    public static final String amazon_payment_key = "2:VKJ0uVjiFtnGr3EZr9jWEEk4pY1dHHaQICCq3A0b97iFtRSE46AO9beE5YCVnyF6:VWcE8o68Y_5vb8biyQWmPw==";

    public final static int payment_success_status = 1;// 支付成功
    public final static int payment_failed_status = 0;// 第三方支付提示支付失败
    public final static int payment_already_exist_status = 2;// 订单已存在
    public final static int payment_sadbox_success_status = 3;// 沙盒支付订单
    public final static int payment_alread_exist_and_not_the_same_user = 4;// 订单已存在，且非存在订单用户id，可能是欺诈订单
    public final static int payment_call_game_server_add_mojo_failed_status = 9;// 支付失败
    public final static int payment_retry_call_game_server_add_to_tasks_array_status = 10;// 重试的支付订单提交至处理进程
    public final static int payment_retry_call_game_server_subscription_order = 11;// 重复的无需处理的订阅信息，在过期，查看，管理时客户端会发过来
    public final static int payment_temporary_order = 12;
    public final static int payment_appstore_expire_time_order = 13;
    public final static int payment_transaction_busy = 20; // 订单的source_order_id 当前正在被其他玩家占用
    
    public static final Set<String> ios_bundle_ids = new HashSet<>(Arrays.asList("com.camelgames.aoz.zh", "com.camelgames.aoz", "com.camelgames.aozarab"));
    // cn "1460508470", vn "1464502423", us "1376515087"
    public static final Set<String> ios_app_ids = new HashSet<>(Arrays.asList("1460508470", "1464502423", "1376515087"));

    public static final Set<String> ios_item_ids = new HashSet<>(Arrays.asList("1435749559","1435749572","1435750261","1435750264","1435749969","1435750514","1435750185","1435750605","1435750202","1435750608","1435750208","1435750612","1435750244","1435750245","1435750248","1435750257","1435750617","1504425887","1504419447","1504423252","1504425869","1504425875","1504423724","1504423897","1504426069","1504426077","1504423861","1504424886","1504425046","1504425060","1504426286","1504425345","1504418853","1504425361","1466198876","1466202517","1466202765","1466203002","1466203315","1466203675","1466203756","1466203859","1466204006","1466198642","1466201788","1466201849","1466201859","1466202214","1466202364","1466202275","1466202379"));

    /**
     * key: host 的地址数据
     * 
     * value: 上一次发送refund请求的时间
     * 
     */
    public Map<String, Long> serverRefundTime = new ConcurrentHashMap<String, Long>();
    public PaymentService() {
        instance = this;
    }
    public void init() {
        if (!com.camelgames.PaymentDelivery.external()) return;
        if (ConstantConfig.is_main_server) {
            Executors.newSingleThreadScheduledExecutor().scheduleWithFixedDelay(new Runnable() {
                @Override
                public void run() {
                        try {
                            LoggerService.debug("payment auto refund main start");
                            autoCheckAndRefund();
                            LoggerService.debug("payment auto refund main finished");
                        } catch (Throwable e) {
                            LoggerService.error("payment auto refund main error", new RuntimeException(e));
                        }


                    }


            }, 15000, Time.Minute, TimeUnit.MILLISECONDS);
        
            Executors.newSingleThreadScheduledExecutor().scheduleWithFixedDelay(new Runnable() {
                @Override
                public void run() {
                        try {
                            LoggerService.debug("payment check google receipt sandbox start");
                            checkGoogleOrderSandBox();
                            LoggerService.debug("payment check google receipt sandbox finished");
                        } catch (Throwable e) {
                            LoggerService.error("payment check google receipt sandbox error", new RuntimeException(e));
                        }

                    }


            }, 15000, Time.Minute*5, TimeUnit.MILLISECONDS);

        }
        loadIosVerifyConfig();

        Executors.newSingleThreadScheduledExecutor().scheduleWithFixedDelay(new Runnable() {
            @Override
            public void run() {
                try {
                    LoggerService.debug("load ios verify config file");
                    loadIosVerifyConfig();
                    LoggerService.debug("load ios verify config file finished");
                } catch (Throwable e) {
                    LoggerService.error("load ios verify config file error", new RuntimeException(e));
                }
            }

        }, 15000, Time.Minute * 5, TimeUnit.MILLISECONDS);
    }

    private void loadIosVerifyConfig() {
        List<Map> list = dbTool.getList("select * from ios_verify_config", new Object[0]);
        for (Map<String, Object> m : list) {
            IosVerifyConfig config = new IosVerifyConfig();
            int id = ((Number) m.get("id")).intValue();
            String kid = m.get("kid").toString();
            String bundleId = m.get("bundle_id").toString();
            String issuerId = m.get("issuer_id").toString();
            String keyFile = m.get("key_file").toString();
            int iosType = ((Number) m.get("ios_type")).intValue();
            config.setId(id);
            config.setKid(kid);
            config.setBundleId(bundleId);
            config.setKeyFile(keyFile);
            config.setIosType(iosType);
            config.setIssuerId(issuerId);
            IosPaymentService.instance.addIosConfig(config);
        }
    }

    public JdbcDBTool getSsoDBTool() {
        return ssoDBTool;
    }

    public void setSsoDBTool(JdbcDBTool ssoDBTool) {
        this.ssoDBTool = ssoDBTool;
    }

    public ReceiptResult manager3PartyReceipt(String source, String receiptData, long userId, boolean isSubscripon, float amount, String userChannel, String iosTransactionId,
                                              Integer iosType) throws IOException {
        com.camelgames.PaymentDelivery.requireExternal();
        ReceiptResult ret = null;
        if (source.equals("app_store")) {
            ret = paymentAppStore(receiptData, userId, iosTransactionId, iosType);
        } else if (source.startsWith("google")) {
            ret = paymentCheckoutV2(receiptData, userId, userChannel);
//            ret = paymentCheckout(receiptData, userId, isSubscripon, amount, userChannel);
        } else if (source.startsWith("amazon")) {
            ret = paymentAmazon(receiptData, userId);
        } else if (source.startsWith("onestore")) {
            ret = paymentOnestore(receiptData, userId);
        } else if (source.startsWith("appgallery")) {
            ret = paymentAppGallery(receiptData, userId);
        } else {
            throw RPCExceptions.unknow("3party receipt error! unknwon source {}, receipt {}", source, receiptData);
        }
        return ret;
    }

    private ReceiptResult paymentOnestore(String receiptData, long userId) {
        ReceiptResult receiptResult = new ReceiptResult();
        try {
            Map receiptMap = JsonUtils.fromStringToMap(receiptData);
            String purchaseId = receiptMap.get("purchaseId").toString();
            String productId = receiptMap.get("productId").toString();
            String sourceOrderId = receiptMap.get("orderId").toString();
            String clientGameOrderId = receiptMap.get("developerPayload").toString(); //这个有可能被伪造，后面需要做进一步校验

            boolean isSandbox = purchaseId.toLowerCase().startsWith("sandbox");
            String accessToken = OnestoreTools.getAccessToken(isSandbox);
            String purchaseDetails = OnestoreTools.getPurchaseDetailsByProductId(isSandbox, accessToken, purchaseId, productId);
            Map purchaseMap = JsonUtils.fromStringToMap(purchaseDetails);
            if (purchaseMap == null || !purchaseMap.containsKey("developerPayload")) {
                throw RPCExceptions.unknow("purchase details error! details=%s", purchaseDetails);
            }
            String developerPayload = purchaseMap.get("developerPayload").toString();

            if (!StringUtils.equals(developerPayload, clientGameOrderId)
                    || !sourceOrderId.equals(purchaseMap.get("orderId"))
                    || !productId.equals(purchaseMap.get("productId"))) {
                LoggerService.error(
                        "onestore error, developerPayload not equals clientGameOrderId! receiptData = {}, developerPayload = {}, clientGameOrderID={}",
                        receiptData, developerPayload, clientGameOrderId);
                receiptResult.setStatus(payment_failed_status);
            } else {
                receiptResult.setGameOrderId(developerPayload);
                receiptResult.setItemId(productId);
                receiptResult.setSourceOrderId(sourceOrderId);
                if (checkPaymentOrderExist(sourceOrderId)) {
                    if (checkPaymentOrderAndUserIdExist(sourceOrderId, userId)) {
                        receiptResult.setStatus(payment_already_exist_status);
                    } else {
                        receiptResult.setStatus(payment_alread_exist_and_not_the_same_user);
                    }
                } else {
                    if (isSandbox) {
                        receiptResult.setStatus(payment_sadbox_success_status);
                    } else {
                        receiptResult.setStatus(payment_success_status);
                    }
                }
                saveOnestorePurchaseInfo(purchaseId, clientGameOrderId, productId, purchaseDetails);
            }
        } catch (Exception e) {
            LoggerService.error("onestore receiption parse error!receiptData=" + receiptData, e);
            receiptResult.setStatus(payment_failed_status);
        }
        return receiptResult;
    }

    private void saveOnestorePurchaseInfo(String purchaseId, String gameOrderId, String productId, String purchaseDetails) {
        LoggerService.debug("save onestore purchase info!purchaseId=%s, gameOrderId=%s, productId=%s, purchaseDetails=%s", purchaseId, gameOrderId, productId,
                purchaseDetails);
        try {
            dbTool.getJdbcTemplate().update("delete from onestore_purchase_info where game_order_id = ? ", new Object[] { gameOrderId });
            dbTool.getJdbcTemplate().update(
                    "insert into onestore_purchase_info(purchase_id, game_order_id, product_id, purchase_details,timestamp) value(?,?,?,?,?) ",
                    new Object[] { purchaseId, gameOrderId, productId, purchaseDetails, System.currentTimeMillis() });
        } catch (Exception e) {
            LoggerService.error("save onestore purchase info error", e);
        }
    }

    private ReceiptResult paymentAmazon(String receiptData, long userId) {
        ReceiptResult receiptResult = new ReceiptResult();
        try {
            LoggerService.debug("amazon pay step0 receipt data {}", receiptData);
            Map m = JsonUtils.fromStringToMap(receiptData);
            String originalJson = m.get("d_rep").toString();
            String amazonUserId = m.get("d_sig").toString();
            boolean cancel = (Boolean) m.get("cancel");
            boolean sandbox = m.get("sandbox") != null;
            String receiptIdKey = "receiptId";
            Map data = JsonUtils.fromStringToMap(originalJson);
            String receiptId = (String) data.get(receiptIdKey);
            String url = null;

            if (sandbox && ConstantConfig.is_allow_test_api)
                url = "http://106.75.53.116:8088/RVSSandbox/";
            else
                url = "https://appstore-sdk.amazon.com/";
            url = url + "version/1.0/verifyReceiptId/developer/" + amazon_payment_key + "/user/" + amazonUserId + "/receiptId/" + receiptId;

            LoggerService.debug("Amazon Receipt Validation URL: " + url);
            URL obj = new URL(url);
            HttpURLConnection con = (HttpURLConnection) obj.openConnection();
            int responseCode = con.getResponseCode();

            LoggerService.debug("Amazon RVS Response Code: " + responseCode);
            if (cancel) {
                receiptResult.setStatus(payment_alread_exist_and_not_the_same_user);
                recordRefundBySourceOrderId(receiptId);
            } else {
                switch (responseCode) {
                case 400:
                    LoggerService.debug("Amazon RVS Error: Invalid receiptID, data {}", receiptData);
                    receiptResult.setStatus(payment_failed_status);
                    break;
                case 496:
                    LoggerService.debug("Amazon RVS Error: Invalid developerSecret, data {}", receiptData);
                    receiptResult.setStatus(payment_failed_status);
                    break;
                case 497:
                    LoggerService.debug("Amazon RVS Error: Invalid userId, data {}", receiptData);
                    receiptResult.setStatus(payment_failed_status);
                    break;
                case 500:
                    LoggerService.debug("Amazon RVS Error: Internal Server Error, data {}", receiptData);
                    receiptResult.setStatus(payment_failed_status);
                    break;
                case 200:
                    BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
                    String inputLine;
                    StringBuffer response = new StringBuffer();

                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();
                    LoggerService.debug("Amazon RVS Response: {}", response.toString());
                    Map responseJson = JsonUtils.fromStringToMap(response.toString());
                    String productId = (String) responseJson.get("productId");
                    receiptResult.setItemId(productId);
                    receiptResult.setSourceOrderId(receiptId);
                    if (sandbox) {
                        receiptResult.setStatus(payment_sadbox_success_status);
                    } else {
                        receiptResult.setStatus(payment_success_status);
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.error("amazon receiption parse error", e);
            receiptResult.setStatus(payment_failed_status);
        }
        return receiptResult;

    }

    public boolean checkPaymentOrderExist(String sourceOrderId) {
        int count = dbTool.getJdbcTemplate().queryForInt("select count(*) from success_record where source_order_id = ?", new Object[] { sourceOrderId });
        return count > 0;
    }

    public boolean checkPaymentOrderAndUserIdExist(String sourceOrderId, long userId) {
        int count = dbTool.getJdbcTemplate().queryForInt("select count(*) from success_record where source_order_id = ? and user_id = ?", new Object[] { sourceOrderId, userId });
        return count > 0;
    }

    public ReceiptResult paymentAppStore(String receiptData, long userId, String transactionId, Integer iosType) throws IOException {
        com.camelgames.PaymentDelivery.requireExternal();
        if (StringUtils.isNotBlank(transactionId)) {
            return paymentAppStoreWithServerAPI(receiptData, transactionId, userId, iosType);
        } else {
            if (receiptData.indexOf("signature") > 0) {
                return paymentAppStoreV1(receiptData, userId);
            } else {
                return paymentAppStoreV2(receiptData, userId);
            }
        }
    }

    public ReceiptResult paymentAppStoreWithServerAPI(String receiptData, String transactionId, long userId, int iosType) {
        com.camelgames.PaymentDelivery.requireExternal();
        ReceiptResult receiptResult = new ReceiptResult();
        try {
            ServerResponseData responseData = IosPaymentService.instance.getTransactionInfo(transactionId, iosType, userId);
            trySaveErrorAppstoreReceiptServerAPIResponse(responseData, transactionId, userId, iosType);
            if (responseData == null || responseData.responseCode == 429) {
                //使用 receiptData 形式验证
                LoggerService.error("paymentAppStoreWithServerAPI error code:{}", responseData == null ? null : responseData.responseCode);
                return paymentAppStore(receiptData, userId, null, iosType);
            }
            Map<String, Object> transactionInfo = responseData.transactionInfo;
            if (transactionInfo == null) {
                receiptResult.setStatus(payment_failed_status);
                LoggerService.error("paymentAppStoreWithServerAPI appstore receipts parse error {},{},{},{}", transactionId, userId, iosType, responseData.responseCode);
//                saveAppstoreReceipt(userId, transactionId, "canNotFindTransaction" + responseData.responseCode, -1, receiptData, System.currentTimeMillis(), null);
            } else {
                LoggerService.debug("appstore paymentAppStoreWithServerAPI transactionInfo {}", transactionInfo);
                boolean isFalseOrder = false;
                String bid = transactionInfo.get("bundleId").toString();
                long purchase_date_ms = Long.valueOf(transactionInfo.get("purchaseDate").toString());
                String productId = transactionInfo.get("productId").toString();
                String transactionInfoGetId =  transactionInfo.get("transactionId").toString();
                String appAccountToken = transactionInfo.containsKey("appAccountToken") ? transactionInfo.get("appAccountToken").toString() : null;
                boolean isSandBox = "Sandbox".equals(transactionInfo.get("environment").toString());
                //因为账号公用,相同账号的订单伪造
                receiptResult.setItemId(productId);
                receiptResult.setSourceOrderId(transactionId);

                long nowTime = Time.nowLong();
                Tuple2<Long, Boolean> lastRecord = TransactionExpire.compute(transactionId, (k, v) -> {
                    if (v != null && nowTime <= v.getV1()) {
                        return Tuples.of(v.getV1(), true);
                    } else {
                        return Tuples.of(nowTime + Time.Second, false);
                    }
                });

                long expireTime = lastRecord.getV1();
                boolean isBusyTransactionID = lastRecord.getV2();
                if (isBusyTransactionID) { // 订单source_order_id 已经被其他请求占用
                    receiptResult.setStatus(payment_transaction_busy);
                    isFalseOrder = true;

                    LoggerService.debug("user {} transactionId {} productId {} expireTime {}", userId, transactionId, productId, expireTime);

                } else if (bid == null || !ios_bundle_ids.contains(bid)) {
                    receiptResult.setStatus(payment_failed_status);
                    isFalseOrder = true;
                } else if (!transactionId.equals(transactionInfoGetId)) {
                    LoggerService.error("has error transactionId id:{},getId:{},user:{}", transactionId, transactionInfoGetId, userId);
                    receiptResult.setStatus(payment_failed_status);
                    isFalseOrder = true;
                } else if (checkPaymentOrderExist(transactionId)) {
                    if (checkPaymentOrderAndUserIdExist(transactionId, userId)) {
                        receiptResult.setStatus(payment_already_exist_status);
                    } else {
                        receiptResult.setStatus(payment_alread_exist_and_not_the_same_user);
                    }
                }
//                else if (!ios_app_ids.contains(app_item_id)) {
//                    if (isSandBox && "0".equalsIgnoreCase(app_item_id)) {
//                        receiptResult.setStatus(payment_sadbox_success_status);
//                    } else {
//                        isFalseOrder = true;
//                        LoggerService.error("the order appinfo error userId={} productid={} id={} app_item_id={}", userId, productid, id, app_item_id);
//                        receiptResult.setStatus(payment_failed_status);
//                    }
//                }
                else if (Math.abs(System.currentTimeMillis() - purchase_date_ms) > 1 * 24 * 3600 * 1000) {
                    saveAppStoreTimeOutReceipt(userId, "app_store", transactionId, purchase_date_ms, productId);
                    receiptResult.setStatus(payment_appstore_expire_time_order);
                } else {
                    if (isSandBox) {
                        receiptResult.setStatus(payment_sadbox_success_status);
                    } else {
                        receiptResult.setStatus(payment_success_status);
                    }
                }
                saveAppstoreReceipt(userId, transactionId, productId, isFalseOrder ? -1 : 0, receiptData, System.currentTimeMillis(), null);
                AppstoreReceiptDetail detail = createAppstoreDetailV3(transactionInfo, iosType);
                String uuid = saveAppstoreReceiptDetail(detail);
                receiptResult.setUuid(uuid);
                receiptResult.setAppAccountToken(appAccountToken);
            }
        } catch (Exception e) {
            receiptResult.setStatus(payment_failed_status);
            LoggerService.error("paymentAppWithServerApi exception ", e);

        }
        return receiptResult;
    }

    /*
    {
      "transactionId": "550001484494181",
      "originalTransactionId": "550001484494181",
      "bundleId": "com.camelgames.aoz",
      "productId": "com.camelgames.aoz.ios.pack5",
      "purchaseDate": 1690967689000,
      "originalPurchaseDate": 1690967689000,
      "quantity": 1,
      "type": "Consumable",
      "appAccountToken": "21DA731F-28FA-4D6E-AA0E-B182D9EBFB20",
      "inAppOwnershipType": "PURCHASED",
      "signedDate": 1691043120812,
      "environment": "Production",
      "transactionReason": "PURCHASE",
      "storefront": "USA",
      "storefrontId": "143441"
    }
     */
    private AppstoreReceiptDetail createAppstoreDetailV3(Map<String, Object> transactionInfo, int iosType) {
        try {
            AppstoreReceiptDetail detail = new AppstoreReceiptDetail();
            detail.quantity = String.valueOf(transactionInfo.getOrDefault("quantity", ""));
            detail.bid = String.valueOf(transactionInfo.getOrDefault("bundleId", ""));
            detail.transactionId = String.valueOf(transactionInfo.getOrDefault("transactionId", ""));
            detail.originalTransactionId = String.valueOf(transactionInfo.getOrDefault("originalTransactionId", ""));
            detail.purchaseDateMs = String.valueOf(transactionInfo.getOrDefault("purchaseDate", ""));
            detail.originalPurchaseDateMs = String.valueOf(transactionInfo.getOrDefault("originalPurchaseDate", ""));
            detail.appItemId = String.valueOf(iosType);
            return detail;
        } catch (Exception e) {
            LoggerService.error("createAppstoreDetailV3 error", e);
        }
        return null;
    }

    private void trySaveErrorAppstoreReceiptServerAPIResponse(ServerResponseData responseData, String transactionId, long userId, int iosType) {
        if (responseData != null && responseData.responseCode == 200) {
            return;
        }
        try {
            dbTool.getJdbcTemplate().update("insert into  appstore_receipt_server_api_error " + //
                            "(`user_id`,`response_code`,`transaction_id`,`ios_type`)" + //
                            " values(?,?,?,?)",//
                    new Object[] { userId, responseData == null ? -1 : responseData.responseCode, transactionId, iosType });
        } catch (Exception e) {
            LoggerService.error("save appstoreReceipt api error", e);
        }
    }


    private static Map<String, Tuple2<Long, Boolean>> TransactionExpire = Maps.newConcurrentMap();



    @SuppressWarnings("rawtypes")
    private ReceiptResult paymentAppStoreV2(String receiptData, long userId) throws IOException {
        ReceiptResult receiptResult = new ReceiptResult();
        try {

            LoggerService.debug("appStore step0 receipt {}", receiptData);
            Map<String, Object> receiptMap = new HashMap<>();
            receiptMap.put("receipt-data", receiptData);
            String str = JsonUtils.toString(receiptMap);
            LoggerService.debug("appStore step1 str {}", str);
            URL u = new URL("https://buy.itunes.apple.com/verifyReceipt");
            String resStr = appstoreVerificationV2(u, str);
            LoggerService.debug("appStore step2 receipt {}", resStr);
            Map<String, Object> resMap = JsonUtils.fromStringToMap(resStr);
            boolean isSandBox = false;
            if ((Integer) resMap.get("status") == 21002) {
                LoggerService.debug("sandbox in product envirment verify failed");
            }
            if ((Integer) resMap.get("status") == appstore_sadBox_code || (Integer) resMap.get("status") == 21002) {
                if (StringUtils.contains(receiptData, "\"environment\" = \"Sandbox\"") || (Integer) resMap.get("status") == appstore_sadBox_code) {
                    u = new URL("https://sandbox.itunes.apple.com/verifyReceipt");
                    resStr = appstoreVerificationV2(u, str);
                    LoggerService.debug("appStore step2 receipt {}", resStr);
                    resMap = JsonUtils.fromStringToMap(resStr);
                    isSandBox = true;
                }
            }

            if ((Integer) resMap.get("status") != 0) {
                receiptResult.setStatus(payment_failed_status);
            } else {
                Map receiptBackMap = (Map) resMap.get("receipt");
                String bid = (String) receiptBackMap.get("bundle_id");
                // ios应用的唯一ID,文档说明 this identifier only in production,沙盒支付是0
                String app_item_id = String.valueOf(receiptBackMap.get("app_item_id"));
                // 当前我们的支付方式 可能有多笔没有消除的订单
                List<Map> prodList = (List) receiptBackMap.get("in_app");
                if (prodList.size() == 0) {
                    // perhaps customer use Ask-to-Buy scenario,  means that the application won’t know until “later” (which could be hours later) of a formal response.
                    LoggerService.debug("appStore v2 in_app is empty. receipt {}", resStr);
                    receiptResult.setStatus(payment_temporary_order);
                    return receiptResult;
                }
                if (prodList.size() > 1) {
                    Collections.sort(prodList, new Comparator<Map>() {
                        @Override
                        public int compare(Map o1, Map o2) {
                            String purchase_date_ms1 = (String) o1.get("purchase_date_ms");
                            String purchase_date_ms2 = (String) o2.get("purchase_date_ms");

                            long purchaseTime1 = 0;
                            long purchaseTime2 = 0;
                            if (StringUtils.isNotBlank(purchase_date_ms1)) {
                                purchaseTime1 = MathUtils.parseLong(purchase_date_ms1);
                            }
                            if (StringUtils.isNotBlank(purchase_date_ms2)) {
                                purchaseTime2 = MathUtils.parseLong(purchase_date_ms2);
                            }

                            return Long.compare(purchaseTime2, purchaseTime1);

                        }
                    });
                    LoggerService.error("has many products user:{},receiptData:{}", JsonUtils.toString(receiptBackMap));
                }

                Map inAppDataMap = (Map) prodList.get(0);
                String productid = (String) inAppDataMap.get("product_id");
                String id = (String) inAppDataMap.get("transaction_id");
                String purchase_date_ms = (String) inAppDataMap.get("purchase_date_ms");

                boolean isFalseOrder = false;

                receiptResult.setItemId(productid);
                receiptResult.setSourceOrderId(id);
                if (purchase_date_ms != null) {
                    receiptResult.setPurchaseTime(Long.parseLong(purchase_date_ms));
                }
                long nowTime = Time.nowLong();
                Tuple2<Long, Boolean> lastRecord = TransactionExpire.compute(id, (k, v) -> {
                    if (v != null && nowTime <= v.getV1()) {
                        return Tuples.of(v.getV1(), true);
                    } else {
                        return Tuples.of(nowTime + Time.Second, false);
                    }
                });

                long expireTime = lastRecord.getV1();
                boolean isBusyTransactionID = lastRecord.getV2();
                if (isBusyTransactionID) { // 订单source_order_id 已经被其他请求占用
                    receiptResult.setStatus(payment_transaction_busy);
                    isFalseOrder = true;

                    LoggerService.debug("user {} transactionId {} productId {} expireTime {}", userId, id, productid, expireTime);

                } else if (bid == null || !ios_bundle_ids.contains(bid)) {
                    receiptResult.setStatus(payment_failed_status);
                    isFalseOrder = true;
                } else if (checkPaymentOrderExist(id)) {
                    if (checkPaymentOrderAndUserIdExist(id, userId)) {
                        receiptResult.setStatus(payment_already_exist_status);
                    } else {
                        receiptResult.setStatus(payment_alread_exist_and_not_the_same_user);
                    }
                } else if (!ios_app_ids.contains(app_item_id)) {
                    if (isSandBox && "0".equalsIgnoreCase(app_item_id)) {
                        receiptResult.setStatus(payment_sadbox_success_status);
                    } else {
                        isFalseOrder = true;
                        LoggerService.error("the order appinfo error userId={} productid={} id={} app_item_id={}", userId, productid, id, app_item_id);
                        receiptResult.setStatus(payment_failed_status);
                    }
                } else if (purchase_date_ms != null && Math.abs(System.currentTimeMillis() - Long.valueOf(purchase_date_ms)) > 1 * 24 * 3600 * 1000) {
                    long purchaseDateMs = Long.parseLong(purchase_date_ms);
                    saveAppStoreTimeOutReceipt(userId, "app_store", id, purchaseDateMs, productid);
                    receiptResult.setStatus(payment_appstore_expire_time_order);
                } else {
                    if (isSandBox) {
                        receiptResult.setStatus(payment_sadbox_success_status);
                    } else {
                        receiptResult.setStatus(payment_success_status);
                    }
                }

                saveAppstoreReceipt(userId, id, productid, isFalseOrder ? -1 : 0, receiptData, System.currentTimeMillis(), null);
                AppstoreReceiptDetail detail = createAppstoreDetailV2(receiptBackMap, inAppDataMap);
                String uuid = saveAppstoreReceiptDetail(detail);
                receiptResult.setUuid(uuid);
            }
        } catch (Exception e) {
            receiptResult.setStatus(payment_failed_status);
            LoggerService.error("appstore receiption parse error", e);
        }

        return receiptResult;

    }

    private AppstoreReceiptDetail createAppstoreDetailV2(Map receiptBackMap, Map inAppDataMap) {
        try {
            AppstoreReceiptDetail detail = new AppstoreReceiptDetail();
            detail.uniqueIdentifier = (String) receiptBackMap.getOrDefault("unique_identifier", "");
            detail.uniqueVendorIdentifier = (String) receiptBackMap.getOrDefault("unique_vendor_identifier", "");
            detail.versionExternalIdentifier = String.valueOf(receiptBackMap.getOrDefault("version_external_identifier", ""));
            detail.originalPurchaseDate = (String) inAppDataMap.getOrDefault("original_purchase_date", "");
            detail.appItemId = String.valueOf(receiptBackMap.getOrDefault("app_item_id", ""));
            detail.bvrs = (String) receiptBackMap.getOrDefault("bvrs", "");
            detail.bid = (String) receiptBackMap.getOrDefault("bundle_id", "");
            detail.isInIntroOfferPeriod = (String) receiptBackMap.getOrDefault("is_in_intro_offer_period", "");

            detail.quantity = (String) inAppDataMap.getOrDefault("quantity", "");
            detail.originalPurchaseDatePst = (String) inAppDataMap.getOrDefault("original_purchase_date_pst", "");
            detail.purchaseDateMs = (String) inAppDataMap.getOrDefault("purchase_date_ms", "");
            detail.purchaseDate = (String) inAppDataMap.getOrDefault("purchase_date", "");
            detail.originalTransactionId = (String) inAppDataMap.getOrDefault("original_transaction_id", "");
            detail.inAppOwnershipType = (String) inAppDataMap.getOrDefault("in_app_ownership_type", "");
            detail.originalPurchaseDateMs = (String) inAppDataMap.getOrDefault("original_purchase_date_ms", "");
            detail.transactionId = (String) inAppDataMap.getOrDefault("transaction_id", "");
            detail.itemId = (String) inAppDataMap.getOrDefault("item_id", "");
            detail.purchaseDatePst = (String) inAppDataMap.getOrDefault("purchase_date_pst", "");
            detail.isTrialPeriod = (String) inAppDataMap.getOrDefault("is_trial_period", "");
            return detail;
        } catch (Exception e) {
            LoggerService.error("createAppstoreDetailV2 error", e);
        }
        return null;
    }

    public ReceiptResult paymentAppStoreV1(String receiptData, long userId) throws IOException {
        com.camelgames.PaymentDelivery.requireExternal();
        ReceiptResult receiptResult = new ReceiptResult();
        try {

            LoggerService.debug("appStore step0 receipt {}", receiptData);
            Map receiptMap = new HashMap();
            receiptMap.put("receipt-data", Base64.encode(receiptData.getBytes()));
            String str = JsonUtils.toString(receiptMap);
            LoggerService.debug("appStore step1 str {}", str);
            URL u = new URL("https://buy.itunes.apple.com/verifyReceipt");
            String resStr = appstoreVerification(u, str);
            LoggerService.debug("appStore step2 receipt {}", resStr);
            Map resMap = JsonUtils.fromStringToMap(resStr);
            boolean isSandBox = false;
            if ((Integer) resMap.get("status") == 21002) {
                LoggerService.debug("sandbox in product envirment verify failed");
            }
            if ((Integer) resMap.get("status") == appstore_sadBox_code || (Integer) resMap.get("status") == 21002) {
                if (StringUtils.contains(receiptData, "\"environment\" = \"Sandbox\"")) {
                    u = new URL("https://sandbox.itunes.apple.com/verifyReceipt");
                    resStr = appstoreVerification(u, str);
                    LoggerService.debug("appStore step2 receipt {}", resStr);
                    resMap = JsonUtils.fromStringToMap(resStr);
                    isSandBox = true;
                }
            }

            if ((Integer) resMap.get("status") != 0) {
                receiptResult.setStatus(payment_failed_status);
            } else {
                Map receiptBackMap = (Map) resMap.get("receipt");
                String productid = (String) receiptBackMap.get("product_id");
                String id = (String) receiptBackMap.get("transaction_id");
                String bid = (String) receiptBackMap.get("bid");
                String purchase_date_ms = (String) receiptBackMap.get("purchase_date_ms");
              //支付项ID
                String item_id = (String) receiptBackMap.get("item_id");
                boolean isFalseOrder = false;
                receiptResult.setItemId(productid);
                receiptResult.setSourceOrderId(id);
                if (purchase_date_ms != null) {
                    receiptResult.setPurchaseTime(Long.parseLong(purchase_date_ms));
                }
                long nowTime = Time.nowLong();
                Tuple2<Long, Boolean> lastRecord = TransactionExpire.compute(id, (k, v) -> {
                    if (v != null && nowTime <= v.getV1()) {
                        return Tuples.of(v.getV1(), true);
                    } else {
                        return Tuples.of(nowTime + Time.Second, false);
                    }
                });

                long expireTime = lastRecord.getV1();
                boolean isBusyTransactionID = lastRecord.getV2();
                if (isBusyTransactionID) { // 订单source_order_id 已经被其他请求占用
                    receiptResult.setStatus(payment_transaction_busy);
                    isFalseOrder = true;

                    LoggerService.debug("user {} transactionId {} productId {} expireTime {}", userId, id, productid, expireTime);

                } else if (bid == null || !ios_bundle_ids.contains(bid)) {
                    receiptResult.setStatus(payment_failed_status);
                    isFalseOrder = true;
                } else if (!ios_item_ids.contains(item_id)) {
                    receiptResult.setStatus(payment_failed_status);
                    isFalseOrder = true;                       
                    LoggerService.error("appstore order receipt item_id error userId={} productid={} id={} item_id={}", userId, productid, id, item_id);
                } else if (checkPaymentOrderExist(id)) {
                    if (checkPaymentOrderAndUserIdExist(id, userId)) {
                        receiptResult.setStatus(payment_already_exist_status);
                    } else {
                        receiptResult.setStatus(payment_alread_exist_and_not_the_same_user);
                    }
                } else if (purchase_date_ms != null && Math.abs(System.currentTimeMillis() - Long.valueOf(purchase_date_ms)) > 1 * 24 * 3600 * 1000) {
                    long purchaseDateMs = Long.parseLong(purchase_date_ms);
                    saveAppStoreTimeOutReceipt(userId, "app_store", id, purchaseDateMs, productid);
                    receiptResult.setStatus(payment_appstore_expire_time_order);
                } else {
                    if (isSandBox) {
                        receiptResult.setStatus(payment_sadbox_success_status);
                    } else {
                        receiptResult.setStatus(payment_success_status);
                    }
                }

                saveAppstoreReceipt(userId, id, productid, isFalseOrder? -1 : 0, receiptData, System.currentTimeMillis(), null);
                AppstoreReceiptDetail detail = createAppstoreDetailV1(receiptBackMap);
                String uuid = saveAppstoreReceiptDetail(detail);
                receiptResult.setUuid(uuid);
            }
        } catch (Exception e) {
            receiptResult.setStatus(payment_failed_status);
            LoggerService.error("appstore receiption parse error", e);
        }

        return receiptResult;
    }

    private AppstoreReceiptDetail createAppstoreDetailV1(Map receiptBackMap) {
        try {
            AppstoreReceiptDetail detail = new AppstoreReceiptDetail();
            detail.originalPurchaseDate = (String) receiptBackMap.getOrDefault("original_purchase_date", "");
            detail.quantity = (String) receiptBackMap.getOrDefault("quantity", "");
            detail.originalPurchaseDatePst = (String) receiptBackMap.getOrDefault("original_purchase_date_pst", "");
            detail.purchaseDateMs = (String) receiptBackMap.getOrDefault("purchase_date_ms", "");
            detail.purchaseDate = (String) receiptBackMap.getOrDefault("purchase_date", "");
            detail.originalTransactionId = (String) receiptBackMap.getOrDefault("original_transaction_id", "");
            detail.inAppOwnershipType = (String) receiptBackMap.getOrDefault("in_app_ownership_type", "");
            detail.uniqueIdentifier = (String) receiptBackMap.getOrDefault("unique_identifier", "");
            detail.originalPurchaseDateMs = (String) receiptBackMap.getOrDefault("original_purchase_date_ms", "");
            detail.transactionId = (String) receiptBackMap.getOrDefault("transaction_id", "");
            detail.uniqueVendorIdentifier = (String) receiptBackMap.getOrDefault("unique_vendor_identifier", "");
            detail.versionExternalIdentifier = (String) receiptBackMap.getOrDefault("version_external_identifier", "");
            detail.itemId = (String) receiptBackMap.getOrDefault("item_id", "");
            detail.appItemId = (String) receiptBackMap.getOrDefault("app_item_id", "");
            detail.purchaseDatePst = (String) receiptBackMap.getOrDefault("purchase_date_pst", "");
            detail.bvrs = (String) receiptBackMap.getOrDefault("bvrs", "");
            detail.isTrialPeriod = (String) receiptBackMap.getOrDefault("is_trial_period", "");
            detail.bid = (String) receiptBackMap.getOrDefault("bid", "");
            detail.isInIntroOfferPeriod = (String) receiptBackMap.getOrDefault("is_in_intro_offer_period", "");
            return detail;
        } catch (Exception e) {
            LoggerService.error("createAppstoreDetailV1 error", e);
        }
        return null;
    }

    private void saveAppstoreReceipt(long userId, String sourceOrderId, String procudId, float amount, String receipt, long time, String rootSourceOrder) {
        try {
            int count = dbTool.getJdbcTemplate().queryForInt("select count(user_id) from appstore_receipt where user_id=? and source_order_id=?", new Object[] { userId, sourceOrderId });
            if (count == 0) {
                dbTool.getJdbcTemplate().update("insert into  appstore_receipt (`user_id`,`source_order_id`,`product_id`,`amount`,`receipt`,`time`,`root_source_order`) values(?,?,?,?,?,?,?)",
                        new Object[] { userId, sourceOrderId, procudId, amount, receipt, time, rootSourceOrder });
            }
        } catch (Exception e) {
            LoggerService.error("save appstoreReceipt error", e);
        }
    }

    public static class AppstoreReceiptDetail {
        String originalPurchaseDate;
        String quantity;
        String originalPurchaseDatePst;
        String purchaseDateMs;
        String purchaseDate;
        String originalTransactionId;
        String inAppOwnershipType;
        String uniqueIdentifier;
        String originalPurchaseDateMs;
        String transactionId;
        String uniqueVendorIdentifier;
        String versionExternalIdentifier;
        String itemId;
        String appItemId;
        String purchaseDatePst;
        String bvrs;
        String isTrialPeriod;
        String bid;
        String isInIntroOfferPeriod;
    }

    private String saveAppstoreReceiptDetail(AppstoreReceiptDetail detail) {
        if (detail == null) {
            return null;
        }
        try {
            String uuid = UUID.randomUUID().toString();
            int count = dbTool.getJdbcTemplate().queryForInt("select count(*) from appstore_receipt_detail where transaction_id=?", new Object[] { detail.transactionId });
            if (count == 0) {
                dbTool.getJdbcTemplate().update("insert into  appstore_receipt_detail (`uuid`,`original_purchase_date`,`quantity`,`original_purchase_date_pst`, " +
                                "`purchase_date_ms`,`purchase_date`,`original_transaction_id`, `in_app_ownership_type`, `unique_identifier`, `original_purchase_date_ms`, " +
                                "`transaction_id`, `unique_vendor_identifier`, `version_external_identifier`, `item_id`, `app_item_id`, `purchase_date_pst`, `bvrs`, " +
                                "`is_trial_period`, `bid`, `is_in_intro_offer_period`) values(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                        new Object[] { uuid, detail.originalPurchaseDate, detail.quantity, detail.originalPurchaseDatePst, detail.purchaseDateMs, detail.purchaseDate,
                                detail.originalTransactionId, detail.inAppOwnershipType, detail.uniqueIdentifier, detail.originalPurchaseDateMs, detail.transactionId,
                                detail.uniqueVendorIdentifier, detail.versionExternalIdentifier, detail.itemId, detail.appItemId, detail.purchaseDatePst, detail.bvrs,
                                detail.isTrialPeriod, detail.bid, detail.isInIntroOfferPeriod });
            } else {
                uuid = (String) dbTool.getJdbcTemplate().query("select uuid from appstore_receipt_detail where transaction_id=?", new Object[] { detail.transactionId },
                        new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        if (rs.next()) {
                            return rs.getString("uuid");
                        }
                        return null;
                    }
                });
            }
            return uuid;
        } catch (Exception e) {
            LoggerService.error("save appstoreReceipt detail error", e);
        }
        return null;
    }

    private void saveAppStoreTimeOutReceipt(long userId, String source, String sourceOrderId, long purchaseTime, String productId) {
        try {
            int count = dbTool.getJdbcTemplate().queryForInt("select count(user_id) from appstore_timeout_receipt where user_id=? and source_order_id=?", new Object[] { userId, sourceOrderId });
            if (count == 0) {
                int dateId = Time.getDateId(Time.nowLong());
                String sql = "insert into appstore_timeout_receipt (`user_id`,`source`, `source_order_id`, `product_id`, `purchase_time`, `date_id`) values(?,?,?,?,?,?)";
                Object[] params = new Object[] { userId, source, sourceOrderId, productId, purchaseTime, dateId };
                dbTool.getJdbcTemplate().update(sql, params);
            }
        } catch (Exception e) {
            LoggerService.error("save timeout order error", e);
        }
    }
    
    protected static String appstoreVerification(URL u, String receiptMapStr) throws IOException {
        URLConnection uc = u.openConnection();
        uc.setDoOutput(true);
        uc.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        PrintWriter pw = new PrintWriter(uc.getOutputStream());
        pw.println(receiptMapStr);
        pw.close();
        BufferedReader in = new BufferedReader(new InputStreamReader(uc.getInputStream()));
        String line = null;
        StringBuilder sb = new StringBuilder();
        while ((line = in.readLine()) != null) {
            sb.append(line);
        }
        in.close();
        return sb.toString();
    }

    static protected String appstoreVerificationV2(URL u, String receiptMapStr) throws IOException {
        HttpURLConnection uc = (HttpURLConnection) u.openConnection();
        uc.setDoOutput(true);
        uc.setRequestProperty("Content-Type", "application/json");
        uc.setRequestMethod("POST");
        PrintWriter pw = new PrintWriter(uc.getOutputStream());
        pw.println(receiptMapStr);
        pw.close();
        BufferedReader in = new BufferedReader(new InputStreamReader(uc.getInputStream()));
        String line = null;
        StringBuilder sb = new StringBuilder();
        while ((line = in.readLine()) != null) {
            sb.append(line);
        }
        in.close();
        return sb.toString();
    }

    public static void main(String[] args) {

        try {
            String originalInput = new String(
                    Base64.decode("eyJkX3JlcCI6IntcIm9yZGVySWRcIjpcIkdQQS4zMzI1LTQyNjItNTAzOC0zNzczMlwiLFwicGFja2FnZU5hbWVcIjpcImNvbS5jYW1lbGdh\n" +
                            "bWVzLmFvelwiLFwicHJvZHVjdElkXCI6XCJjb20uY2FtZWxnYW1lcy5hb3oucGFjazVcIixcInB1cmNoYXNlVGltZVwiOjE3MDM0NjIzOTQ5MTQsXCJwdXJjaGFzZVN0YXRlXCI6MCxcInB1cmNoYXNlVG9rZW5cIjpcImprZWRpaW9nbW1oYWhmamhpY2NqYmNvYi5BTy1KMU94QWZCOS1mcTA2TVF3V1Bn\n" +
                            "V1BINnl0bWlDWGx4eXExUGw5UEZNN3FZV2Vhd3daMjVGbnVHbkt4a0lyb2VzWmEtUXNJakE0RUhndEM1aVVrUTRfajUtY0I4OGhrQVwiLFwib2JmdXNjYXRlZEFjY291bnRJZFwiOlwiMTRjYjIzY2Y3NmYwMGRiYWEyYzZlNjNlNjY4ZjBiNDM5ZjY2NjJiYTBiYTI2MTEyNDc4YTY3ODY5ZDczMDViM1wi\n" +
                            "LFwib2JmdXNjYXRlZFByb2ZpbGVJZFwiOlwiYzRhMDEwZWI0MGVhZTg0MDI3NmRkOWUzZDRmNGIwNzMyMGMzZTkwZjgwMzZhYTQ2ZDJiOWYwYzdmMDg2YjFkNFwiLFwicXVhbnRpdHlcIjoxLFwiYWNrbm93bGVkZ2VkXCI6ZmFsc2V9IiwiZF9zaWciOiJRMzBPcHN2cjVrRFk3Mm5FZTZpTFAxSHN1b0Mx\n" +
                            "aG1RUUxXYktpWGludWo3MEFTNkQzWlZcL293ZGFOMHA1WFJlTmk4dlRrYkFZbmtSUjVZMkoxMHpTdDJBS0poVTYrT1BHcHdTdUpqYXRkeGpcL0hRaWphODQ2TDFJN3l2YUNKalpkekZ1dlFhN2N3QVdsQ1BTUmhybmJ0U3QySWx3N1lLbTNNWXhoTDJcL2M5dkVmUk02UHdQZTc5aG5cL1ZBUmwzVHlMdlpv\n" +
                            "c2IyaHB5V2hkejZ0cW9yOUVGRVZINGVRaXc5cW1vNHN6dlwvaG5ZdU0rT1wvQ2ZzbUUxWEw4emtrVWJSUWtJMVwvXC9TSlgwZndHN1VCakU3MDBkYnFxRzBRYkg4ZVNaZ3RuTVwvZVZDbEh6SVd2YjVCVkhIUko1eHZ5RGpEZkx0eE11akVpMTZLV3BLdHJiM3dQSlBqaHc9PSIsIm9yZGVyaWQiOiJHUEEu\n" +
                            "MzMyNS00MjYyLTUwMzgtMzc3MzIiLCJwdXJjaGFzZVN0YXRlIjoxLCJwdXJjaGFzZVRpbWUiOjE3MDM0NjIzOTQ5MTQsImRldmVsb3BlclBheWxvYWQiOiIiLCJwYWNrYWdlTmFtZSI6ImNvbS5jYW1lbGdhbWVzLmFveiIsInB1cmNoYXNlVG9rZW4iOiJqa2VkaWlvZ21taGFoZmpoaWNjamJjb2IuQU8t\n" +
                            "SjFPeEFmQjktZnEwNk1Rd1dQZ1dQSDZ5dG1pQ1hseHlxMVBsOVBGTTdxWVdlYXd3WjI1Rm51R25LeGtJcm9lc1phLVFzSWpBNEVIZ3RDNWlVa1E0X2o1LWNCODhoa0EiLCJza3UiOiJjb20uY2FtZWxnYW1lcy5hb3oucGFjazUiLCJhdXRvUmVuZXdpbmciOmZhbHNlLCJ1c2VySWRTaGEyNTYiOiIxNGNi\n" +
                            "MjNjZjc2ZjAwZGJhYTJjNmU2M2U2NjhmMGI0MzlmNjY2MmJhMGJhMjYxMTI0NzhhNjc4NjlkNzMwNWIzIiwib3JkZXJJZFNoYTI1NiI6ImM0YTAxMGViNDBlYWU4NDAyNzZkZDllM2Q0ZjRiMDczMjBjM2U5MGY4MDM2YWE0NmQyYjlmMGM3ZjA4NmIxZDQifQ=="),
                    "utf-8");
            Map m = JsonUtils.fromStringToMap(originalInput);
            System.out.println(m);
            String originalJson = m.get("d_rep").toString();
            Map originalM = JsonUtils.fromStringToMap(originalJson);
            System.out.println(originalM);



//            String receipt =
//                    "ewoJInNpZ25hdHVyZSIgPSAiQkRFaXoxOGJzTnI0NFpwV3gvYWJsMGZ0WWhzMEYwQ1dsNmliZlE5b2FpSFpLeG5FS2wwSnBLaFl4V0Nzb1U0RDUrOGFyRGFzUER5RVBWNUxiQ0syWmp1elM4TjVvcCtsWXZIbTU3TWJRQmZNZFEvWnFnVDk1VXVnWmt2NHpZL1p1YlprZGs0UEJQNUh1RUxsTm54Z1RHWTFiWDhacnhRaUNQNnBUY0E1S05CcG5qUmxOR2V6UDBrWDdrTmFZT3dqSldTekl3emxNQ3U4QWl3eUw1eVA2SXRRZFJ2SEdxd2NXTzlwUlRVVVNkelFlbnRxVm1qQzFrVTdDa3ZxZ0phZXMrc2lnTHNLTDduemExZ1dRREhxUkdqMlNoL0NQOTZ1T0ZTUEYvMm1MRVJ3RDZ1L1ByaGtIODZMaldCaVRTMmkrYzhDMS9wQndjVEFKbGExdDc3cExBTUFBQVhLTUlJRnhqQ0NCSzZnQXdJQkFnSVFGZWVmemxKVkNtVUJmSkhmNU82eldUQU5CZ2txaGtpRzl3MEJBUXNGQURCMU1VUXdRZ1lEVlFRREREdEJjSEJzWlNCWGIzSnNaSGRwWkdVZ1JHVjJaV3h2Y0dWeUlGSmxiR0YwYVc5dWN5QkRaWEowYVdacFkyRjBhVzl1SUVGMWRHaHZjbWwwZVRFTE1Ba0dBMVVFQ3d3Q1J6VXhFekFSQmdOVkJBb01Da0Z3Y0d4bElFbHVZeTR4Q3pBSkJnTlZCQVlUQWxWVE1CNFhEVEl5TURrd01qRTVNVE0xTjFvWERUSTBNVEF3TVRFNU1UTTFObG93Z1lreE56QTFCZ05WQkFNTUxrMWhZeUJCY0hBZ1UzUnZjbVVnWVc1a0lHbFVkVzVsY3lCVGRHOXlaU0JTWldObGFYQjBJRk5wWjI1cGJtY3hMREFxQmdOVkJBc01JMEZ3Y0d4bElGZHZjbXhrZDJsa1pTQkVaWFpsYkc5d1pYSWdVbVZzWVhScGIyNXpNUk13RVFZRFZRUUtEQXBCY0hCc1pTQkpibU11TVFzd0NRWURWUVFHRXdKVlV6Q0NBU0l3RFFZSktvWklodmNOQVFFQkJRQURnZ0VQQURDQ0FRb0NnZ0VCQUx4RXpndXRhakIycjhBSkREUjZHV0h2dlNBTjlmcERuaFAxclBNOGt3N1haWnQwd2xvM0oxVHdqczFHT29MTWRiOFM0QXNwN2xocm9PZENLdmVIQUoraXpLa2k1bTNvRGVmTEQvVFFaRnV6djQxanpjS2JZckFwMTk3QW80MnRHNlQ0NjJqYmM0WXVYOHk3SVgxcnVEaHVxKzhpZzBnVDlrU2lwRWFjNVdMc2REdC9ONVNpZG1xSUlYc0VmS0hUczU3aU5XMm5qbyt3NDJYV3lETWZUbzZLQSt6cHZjd2Z0YWVHamdUd2tPKzZJWTV0a21KeXdZblFtUDdqVmNsV3hqUjAvdlFlbWtOd1lYMStoc0o1M1ZCMTNRaXc1S2kxZWpaOWwvejVTU0FkNXhKaXFHWGFQQlpZL2laUmo1RjVxejFidS9rdTB6dFNCeGd3NTM4UG1POENBd0VBQWFPQ0Fqc3dnZ0kzTUF3R0ExVWRFd0VCL3dRQ01BQXdId1lEVlIwakJCZ3dGb0FVR1l1WGpVcGJZWGhYOUtWY05SS0tPUWpqc0hVd2NBWUlLd1lCQlFVSEFRRUVaREJpTUMwR0NDc0dBUVVGQnpBQ2hpRm9kSFJ3T2k4dlkyVnlkSE11WVhCd2JHVXVZMjl0TDNkM1pISm5OUzVrWlhJd01RWUlLd1lCQlFVSE1BR0dKV2gwZEhBNkx5OXZZM053TG1Gd2NHeGxMbU52YlM5dlkzTndNRE10ZDNka2NtYzFNRFV3Z2dFZkJnTlZIU0FFZ2dFV01JSUJFakNDQVE0R0NpcUdTSWIzWTJRRkJnRXdnZjh3TndZSUt3WUJCUVVIQWdFV0syaDBkSEJ6T2k4dmQzZDNMbUZ3Y0d4bExtTnZiUzlqWlhKMGFXWnBZMkYwWldGMWRHaHZjbWwwZVM4d2djTUdDQ3NHQVFVRkJ3SUNNSUcyRElHelVtVnNhV0Z1WTJVZ2IyNGdkR2hwY3lCalpYSjBhV1pwWTJGMFpTQmllU0JoYm5rZ2NHRnlkSGtnWVhOemRXMWxjeUJoWTJObGNIUmhibU5sSUc5bUlIUm9aU0IwYUdWdUlHRndjR3hwWTJGaWJHVWdjM1JoYm1SaGNtUWdkR1Z5YlhNZ1lXNWtJR052Ym1ScGRHbHZibk1nYjJZZ2RYTmxMQ0JqWlhKMGFXWnBZMkYwWlNCd2IyeHBZM2tnWVc1a0lHTmxjblJwWm1sallYUnBiMjRnY0hKaFkzUnBZMlVnYzNSaGRHVnRaVzUwY3k0d01BWURWUjBmQkNrd0p6QWxvQ09nSVlZZmFIUjBjRG92TDJOeWJDNWhjSEJzWlM1amIyMHZkM2RrY21jMUxtTnliREFkQmdOVkhRNEVGZ1FVSXNrOGUyTVRoYjQ2TzhVenFiVDZzYkNDa3hjd0RnWURWUjBQQVFIL0JBUURBZ2VBTUJBR0NpcUdTSWIzWTJRR0N3RUVBZ1VBTUEwR0NTcUdTSWIzRFFFQkN3VUFBNElCQVFBOFJ1N1BxRHk0L1o2RHkxSHc5cWhSL09JSEhZSWszTzZTaWh2cVRhanFPMCtITXBvNU9kdGIrRnZhVFkzTit3bEtDN0hObWhsdlRzZjlhRnM3M1BsWGo1TWtTb1IwamFBa1ozYzVnamtOank5OGdZRVA3ZXRiK0hXMC9QUGVsSkc5VElVY2ZkR09aMlJJZ2dZS3NHRWt4UEJRSzFaYXJzMXV3SGVBWWM4SThxQlI1WFA1QVpFVFp6TC9NM0V6T3pCUFN6QUZmQzJ6T1d2ZkpsMnZmTGwyQnJtdUN4OWxVRlVCemFHelR6bHhCREhHU0hVVkpqOUszeXJrZ3NxT0dHWHBZTENPaHVMV1N0UnptU1N0VGhWT2JVVklhOFlEdTNjMFJwMUgxNlJvOXc5MFFFSTNlSVFvdmdJckNnNk0zbFpKbWxETkFuazdqTkE2cUsrWkhNcUIiOwoJInB1cmNoYXNlLWluZm8iID0gImV3b0pJbTl5YVdkcGJtRnNMWEIxY21Ob1lYTmxMV1JoZEdVdGNITjBJaUE5SUNJeU1ESXpMVEExTFRNeElERTJPalU1T2pVNElFRnRaWEpwWTJFdlRHOXpYMEZ1WjJWc1pYTWlPd29KSW5CMWNtTm9ZWE5sTFdSaGRHVXRiWE1pSUQwZ0lqRTJPRFUxTnpjMU9UZzJOelFpT3dvSkluVnVhWEYxWlMxcFpHVnVkR2xtYVdWeUlpQTlJQ0l3TURBd09ERXdNUzB3TURGQk4wUkRRek5ETVRFd01ERkZJanNLQ1NKdmNtbG5hVzVoYkMxMGNtRnVjMkZqZEdsdmJpMXBaQ0lnUFNBaU5EVXdNREF4TkRRME1UWTROVE14SWpzS0NTSmlkbkp6SWlBOUlDSXhOekUwT1RZaU93b0pJbUZ3Y0MxcGRHVnRMV2xrSWlBOUlDSXhNemMyTlRFMU1EZzNJanNLQ1NKMGNtRnVjMkZqZEdsdmJpMXBaQ0lnUFNBaU5EVXdNREF4TkRRME1UWTROVE14SWpzS0NTSnhkV0Z1ZEdsMGVTSWdQU0FpTVNJN0Nna2lhVzR0WVhCd0xXOTNibVZ5YzJocGNDMTBlWEJsSWlBOUlDSlFWVkpEU0VGVFJVUWlPd29KSW05eWFXZHBibUZzTFhCMWNtTm9ZWE5sTFdSaGRHVXRiWE1pSUQwZ0lqRTJPRFUxTnpjMU9UZzJOelFpT3dvSkluVnVhWEYxWlMxMlpXNWtiM0l0YVdSbGJuUnBabWxsY2lJZ1BTQWlNRUV5TkRNeFF6QXRRVGxETVMwME1URkdMVUpFTXpRdFFqVkRRMEl4UWpBNU56YzBJanNLQ1NKcGRHVnRMV2xrSWlBOUlDSXhORE0xTnpVd01qVTNJanNLQ1NKMlpYSnphVzl1TFdWNGRHVnlibUZzTFdsa1pXNTBhV1pwWlhJaUlEMGdJamcxTlRnM09ESTVOaUk3Q2draWFYTXRhVzR0YVc1MGNtOHRiMlptWlhJdGNHVnlhVzlrSWlBOUlDSm1ZV3h6WlNJN0Nna2ljSEp2WkhWamRDMXBaQ0lnUFNBaVkyOXRMbU5oYldWc1oyRnRaWE11WVc5NkxtbHZjeTV3WVdOck1UQWlPd29KSW5CMWNtTm9ZWE5sTFdSaGRHVWlJRDBnSWpJd01qTXRNRFV0TXpFZ01qTTZOVGs2TlRnZ1JYUmpMMGROVkNJN0Nna2lhWE10ZEhKcFlXd3RjR1Z5YVc5a0lpQTlJQ0ptWVd4elpTSTdDZ2tpYjNKcFoybHVZV3d0Y0hWeVkyaGhjMlV0WkdGMFpTSWdQU0FpTWpBeU15MHdOUzB6TVNBeU16bzFPVG8xT0NCRmRHTXZSMDFVSWpzS0NTSmlhV1FpSUQwZ0ltTnZiUzVqWVcxbGJHZGhiV1Z6TG1GdmVpSTdDZ2tpY0hWeVkyaGhjMlV0WkdGMFpTMXdjM1FpSUQwZ0lqSXdNak10TURVdE16RWdNVFk2TlRrNk5UZ2dRVzFsY21sallTOU1iM05mUVc1blpXeGxjeUk3Q24wPSI7CgkicG9kIiA9ICI0NSI7Cgkic2lnbmluZy1zdGF0dXMiID0gIjAiOwp9";
//            String password = "fbefbfbcca374f42ad1f4fab50975a44";
//            Map<String, Object> receiptMap = new HashMap<>();
//            receiptMap.put("receipt-data", receipt);
////            receiptMap.put("password", password);
////            receiptMap.put("exclude-old-transactions", false);
//            String str = JsonUtils.toString(receiptMap);
////            System.out.println(str);
//            URL u = new URL("https://buy.itunes.apple.com/verifyReceipt");
//            String resStr = appstoreVerificationV2(u, str);
//            System.out.println(resStr);
//            Map<String, Object> resMap = JsonUtils.fromStringToMap(resStr);
//            String latestReceipt = (String) resMap.get("latest_receipt");
//            System.out.println(latestReceipt);
//            String latestReceiptInfo = new String(Base64.decode(latestReceipt), "utf-8");
//            System.out.println(latestReceiptInfo);
        } catch (Exception e) {
            e.printStackTrace();
        }
//        String originalInput = "{\"d_rep\":\"{\\\"orderId\\\":\\\"GPA.3332-3352-1122-10508\\\",\\\"packageName\\\":\\\"com.camelgames.aoz\\\",\\\"productId\\\":\\\"com.camelgames.aoz.pack10\\\",\\\"purchaseTime\\\":1670288604761,\\\"purchaseState\\\":0,\\\"purchaseToken\\\":\\\"bebdchkkdjnadicncfempjcc.AO-J1OwOZT_ypc7SQO_ijHcp6h__wluxnm1t0KNYFAIrCzl783YWlfzfcRNU6ihPUcc2qfpCqTCDeuOo1RwlvhKO1WlPeXHmJA\\\",\\\"obfuscatedAccountId\\\":\\\"ec9eaf759db99330681a1984a94bf30c7bfbfaaf06ad291a32b0f0548d39724f\\\",\\\"obfuscatedProfileId\\\":\\\"5120d6cd2c0aaf99643287eb323608a4549342246830ceab5d885726e805db1d\\\",\\\"quantity\\\":1,\\\"acknowledged\\\":false}\",\"d_sig\":\"FCqK5MfVDcAuxgsSgLQgiMf+NanwNHTZcf6+AC9UN5oj4gNidlmrBAZfnv+qz9NdfEOw0TE6HvCz7fgLk6d7wTEd8M8T\\/4JLH0rdeotFZZh2rkzTeSY9tH3cKfXu5gSr6xA+NlpKbte1aGImF4PqLJFHapyin4nfwtGHet5nzzNnmsCXwe1sfMAsAI2mLXZjHSej76BCpNQe5WdhNKP\\/OiTfseBArZnd5Mkp1ZWY0ubosN7y+wTiLFZOIfAWK0nmNmbF\\/xlJ5E2zw1G8+\\/ttPjskHSOvD5WKAsQAqqqbBniUybNDjDW0bciFqs+5KZweBkuigeTShCkFcdRHm8nLmw==\",\"orderid\":\"GPA.3332-3352-1122-10508\",\"purchaseState\":1,\"purchaseTime\":1670288604761,\"developerPayload\":\"\",\"packageName\":\"com.camelgames.aoz\",\"purchaseToken\":\"bebdchkkdjnadicncfempjcc.AO-J1OwOZT_ypc7SQO_ijHcp6h__wluxnm1t0KNYFAIrCzl783YWlfzfcRNU6ihPUcc2qfpCqTCDeuOo1RwlvhKO1WlPeXHmJA\",\"sku\":\"com.camelgames.aoz.pack10\",\"autoRenewing\":false,\"userIdSha256\":\"ec9eaf759db99330681a1984a94bf30c7bfbfaaf06ad291a32b0f0548d39724f\",\"orderIdSha256\":\"5120d6cd2c0aaf99643287eb323608a4549342246830ceab5d885726e805db1d\"}";
//        Map m = JsonUtils.fromStringToMap(originalInput);
//        System.out.println(m.get("userIdSha256"));

    }

    public ProductPurchase getPurchaseFromGoogle(Purchase receiptPurchase) {
        com.camelgames.PaymentDelivery.requireExternal();

        ProductPurchase purchase = GooglePublisher.instance.getProductPurchase(receiptPurchase.getPackageName(), receiptPurchase.getSku(), receiptPurchase.getToken());
        return purchase;
    }

    public boolean consumePurchase(Purchase receiptPurchase) {
        com.camelgames.PaymentDelivery.requireExternal();
        return consumePurchase(receiptPurchase.getPackageName(), receiptPurchase.getSku(), receiptPurchase.getToken());
    }

    public boolean consumePurchase(String packageName, String productId, String purchaseToken) {
        com.camelgames.PaymentDelivery.requireExternal();
        try {
            GooglePayInfoConf googlePayInfo = GooglePayInfoConf.getPayInfoByPackageName(packageName);
            googlePayInfo.getPublisher().purchases().products().consume(googlePayInfo.getPackageName(), productId, purchaseToken).execute();
            LoggerService.debug("GoogleService consume packageName=" + packageName + " productId=" + productId + " purchaseToken=" + purchaseToken);
            return true;
        } catch (Exception e) {
            LoggerService.error("GoogleService consume  packageName=" + packageName + " productId=" + productId + " purchaseToken=" + purchaseToken, e);
        }
        return false;
    }

    public boolean verifPurchaseFromGoogle(Long userId, Purchase receiptPurchase, ProductPurchase purchase) {
        if (purchase == null) {
            LoggerService.debug("paymentCheckout failed receipt verify from google purchase is null,uid={} orderid={}, receipt={}", userId, receiptPurchase.getOrderId(), receiptPurchase.toString());
            return false;
        }
        if (receiptPurchase.getPurchaseState() != purchase.getPurchaseState()) {
            LoggerService.debug("paymentCheckout failed receipt verify from google purchase status is not match,uid={}, receipt={},Purchase={}", userId, receiptPurchase.toString(), purchase
                    .toString());
            return false;
        }
        if (!StringUtils.equals(purchase.getOrderId(), receiptPurchase.getOrderId())) {
            LoggerService.debug("paymentCheckout failed receipt verify from google purchase orderId is not match,uid={}, receipt={},Purchase={}", userId, receiptPurchase.toString(), purchase
                    .toString());
            return false;
        }
        // purchase.getProductId() is null
        // if(!StringUtils.equals(purchase.getProductId(),
        // receiptPurchase.getSku())) {
        // LoggerService.debug("paymentCheckout failed receipt verify from
        // google purchase productId is not match, receipt={},Purchase={}",
        // receiptPurchase.toString(), purchase.toString());
        // return false;
        // }
        return true;

    }



    public ReceiptResult paymentCheckoutV2(String receiptData, long userId, String userChannel) throws IOException {
        com.camelgames.PaymentDelivery.requireExternal();
        ReceiptResult receiptResult = new ReceiptResult();
        String originalJson = null;
        try {
            String originalInput = new String(Base64.decode(receiptData), "utf-8");
            LoggerService.debug("paymentCheckoutV2 step0 base 64 userId {} decode {}", userId, originalInput);
            Map m = JsonUtils.fromStringToMap(originalInput);
            originalJson = m.get("d_rep").toString();
            String signature = m.get("d_sig").toString();
            String userIdSha256 = m.get("userIdSha256").toString();
            boolean autoRenewing = m.containsKey("autoRenewing") ? (Boolean) m.get("autoRenewing") : false;
            if (autoRenewing) {
                LoggerService.debug("paymentCheckoutV2 receipt is subscription uid:{} reciipt:", userId, originalInput);
                receiptResult.setStatus(payment_retry_call_game_server_subscription_order);
                return receiptResult;
            }
            if (verifyGooglePurchase(originalJson, signature, userChannel)) {
                Purchase purchase = new Purchase(null, originalJson, signature);
                String productid = purchase.getSku();
                String id = purchase.getOrderId();
                String gameOrderId = purchase.getDeveloperPayload();
                // 先检查支付库中的状态，再调用Google server api
                switch (purchase.getPurchaseState()) {
                    case 0:
                        receiptResult.setItemId(productid);
                        receiptResult.setSourceOrderId(id);
                        receiptResult.setGameOrderId(gameOrderId);
                        receiptResult.setUserIdSha256(userIdSha256);
                        if (StringUtils.isEmpty(id) || StringUtils.isEmpty(purchase.getToken())) {
                            LoggerService.debug("paymentCheckout failed source_order_id is null or token is null,uid={}, productId={} token={} ", userId, productid, purchase.getToken());
                            receiptResult.setStatus(payment_failed_status);
                            return receiptResult;
                        } else if (checkPaymentOrderExist(id)) {
                            if (checkPaymentOrderAndUserIdExist(id, userId)) {
                                receiptResult.setStatus(payment_already_exist_status);
                            } else {
                                receiptResult.setStatus(payment_alread_exist_and_not_the_same_user);
                            }
                            return receiptResult;
                        } else {
                            long refundTime = getGoogleRefundTime(purchase.getToken());
                            if ((id != null || purchase.getToken() != null) && refundTime > 0) {
                                LoggerService.debug("paymentCheckout failed find refund before payment order,uid={} source_order_id={} token={} ", userId, id, purchase.getToken());
                                addGoogleReceiptRefundError(id, purchase.getToken(), refundTime);
                                receiptResult.setStatus(payment_failed_status);
                                return receiptResult;
                            }
                        }
                        break;
                    case 1:
                    case 2:
                        if (!StringUtils.isEmpty(id)) {
                            PaymentService.instance.refundWithSourceOrderId(id, System.currentTimeMillis());
                        }
                        receiptResult.setStatus(payment_alread_exist_and_not_the_same_user);
                        return receiptResult;
                    default:
                        LoggerService.debug("paymentCheckout failed default error,uid={} source_order_id={} token={} ", userId, id, purchase.getToken());
                        receiptResult.setStatus(payment_failed_status);
                        return receiptResult;
                }

                // BILLING_RESPONSE_RESULT_OK 0 成功
                // BILLING_RESPONSE_RESULT_USER_CANCELED 1 用户按上一步或取消对话框
                // BILLING_RESPONSE_RESULT_SERVICE_UNAVAILABLE 2 网络连接断开
                // BILLING_RESPONSE_RESULT_BILLING_UNAVAILABLE 3 所请求的类型不支持
                // Google Play 结算服务API 版本
                // BILLING_RESPONSE_RESULT_ITEM_UNAVAILABLE 4 请求的商品已不再出售
                // BILLING_RESPONSE_RESULT_DEVELOPER_ERROR 5 提供给 API
                // 的参数无效。此错误也可能说明应用未针对结算服务正确签名或设置，或者在其清单中缺少必要的权限
                // BILLING_RESPONSE_RESULT_ERROR 6 API 操作期间出现严重错误
                // BILLING_RESPONSE_RESULT_ITEM_ALREADY_OWNED 7 未能购买，因为已经拥有此商品
                // BILLING_RESPONSE_RESULT_ITEM_NOT_OWNED 8 未能消费，因为尚未拥有此商品
                // BILLING_RESPONSE_RESULT_SERVICE_TIMEOUT -3 连接超时，且自动重连超过最大值
                // BILLING_RESPONSE_RESULT_FEATURE_NOT_SUPPORTED -2 当前设备上的 Play
                // 商店不支持请求的功能
                // BILLING_RESPONSE_RESULT_SERVICE_DISCONNECTED -1 Play
                // 商店服务现在未连接，需要开启加速器或play商店正在更新

                // 只有支付成功的订单去google验证订单
                if (purchase.getPurchaseState() == 0) {
                    ProductPurchase googleProductPurchase = getPurchaseFromGoogle(purchase);
                    LoggerService.debug("paymentCheckout payment receipt get order from google service uid={}, orderid={} status={} google purchase= {}", userId, purchase.getOrderId(), purchase
                            .getPurchaseState(), googleProductPurchase.toString());
                    if (verifPurchaseFromGoogle(userId, purchase, googleProductPurchase)) {
                        if (isGoogleSandBoxOrder(userId, googleProductPurchase)) {
                            receiptResult.setStatus(payment_sadbox_success_status);
                        } else {
                            receiptResult.setStatus(payment_success_status);
                        }
                        // Verification never consumes an order before the game has committed.
                        if (StringUtils.isEmpty(gameOrderId)) {
                            saveGooglePurchaseInfoWithSourceId(id, purchase.getToken(), productid);
                        } else {
                            saveGooglePurchaseInfo(gameOrderId, purchase.getToken());
                        }
                    } else {
                        // LoggerService.debug("paymentCheckout failed receipt
                        // verify from google uid={}, receipt={} google order={}",
                        // userId, originalJson, googleProductPurchase.toString());
                        receiptResult.setStatus(payment_failed_status);
                    }
                }
            } else {
                LoggerService.debug("paymentCheckout failed receipt verify from Security3v uid={}, receipt={} ", userId, originalJson);
                receiptResult.setStatus(payment_failed_status);
            }
        } catch (Exception e) {
            receiptResult.setStatus(payment_failed_status);
            LoggerService.error("paymentCheckout error, uid:" + userId + " json:" + originalJson + " receipt:" + receiptData, e);
        }

        return receiptResult;
    }

    public ReceiptResult paymentCheckout(String receiptData, long userId, boolean isSubscripon, float amount, String userChannel) throws IOException {
        com.camelgames.PaymentDelivery.requireExternal();
        ReceiptResult receiptResult = new ReceiptResult();
        try {
            String originalInput = new String(Base64.decode(receiptData), "utf-8");
            LoggerService.debug("google checkout step0 base 64 decode {}", originalInput);
            Map m = JsonUtils.fromStringToMap(originalInput);
            String originalJson = m.get("d_rep").toString();
            String signature = m.get("d_sig").toString();
            String userIdSha256 = m.get("userIdSha256").toString();

            if (verifyGooglePurchase(originalJson, signature, userChannel)) {
                Purchase purchase = new Purchase(null, originalJson, signature);
                String gameOrderId = purchase.getDeveloperPayload();

                switch (purchase.getPurchaseState()) {
                case 0:
                    String productid = purchase.getSku();
                    String id = purchase.getOrderId();
                    if (StringUtils.isEmpty(id)) {
                        id = purchase.getToken();
                    }
                    receiptResult.setItemId(productid);
                    receiptResult.setSourceOrderId(id);
                    receiptResult.setGameOrderId(gameOrderId);
                    receiptResult.setUserIdSha256(userIdSha256);
                    if (StringUtils.isEmpty(id) || StringUtils.isEmpty(purchase.getToken())) {
                        LoggerService.error("paymentCheckout source_order_id is null or token is null,productId={} token={} ", productid, purchase.getToken());
                        receiptResult.setStatus(payment_failed_status);
                    } else if (checkPaymentOrderExist(id)) {
                        if (checkPaymentOrderAndUserIdExist(id, userId)) {
                            receiptResult.setStatus(payment_already_exist_status);
                        } else {
                            receiptResult.setStatus(payment_alread_exist_and_not_the_same_user);
                        }
                    } else {
                        long refundTime = getGoogleRefundTime(purchase.getToken());
                        if (purchase.getToken() != null && refundTime > 0) {
                            LoggerService.debug("paymentCheckout find refund before payment order,user_id={} source_order_id={} token={} ", userId, id, purchase.getToken());
                            addGoogleReceiptRefundError(id,purchase.getToken(),refundTime);
                            receiptResult.setStatus(payment_failed_status);
                        } else {
                            receiptResult.setStatus(payment_success_status);
                        }
                    }
                    if (StringUtils.isEmpty(gameOrderId)) {
                        saveGooglePurchaseInfoWithSourceId(id, purchase.getToken(), productid);
                    } else {
                        saveGooglePurchaseInfo(gameOrderId, purchase.getToken());
                    }
                    if (isSubscripon) {
                        SubscriptionService.instance.createSubscription(userId, purchase,amount);
                    }
                    break;
                case 2:
                    if (!StringUtils.isEmpty(gameOrderId)) {
                        recordRefund(gameOrderId);
                    }
                    receiptResult.setStatus(payment_alread_exist_and_not_the_same_user);
                    break;
                default:
                    receiptResult.setStatus(payment_failed_status);
                    break;
                }
            } else {
                LoggerService.error("verify google purchase error!user={}, input={}", userId, originalInput);
            }
        } catch (Exception e) {
            receiptResult.setStatus(payment_failed_status);
            LoggerService.error("appstore receiption parse error", e);
        }

        return receiptResult;
    }

    private void saveGooglePurchaseInfo(String gameOrderId, String token) {
        try {
            dbTool.getJdbcTemplate().update("delete from google_purchase_info where game_order_id = ? ", new Object[] { gameOrderId });
            dbTool.getJdbcTemplate().update("insert into google_purchase_info(game_order_id, purchase_token) value(?,?) ", new Object[] { gameOrderId, token });
        } catch (Exception e) {
            LoggerService.error("saveGooglePurchaseInfo error", e);
        }
    }

    private void saveGooglePurchaseInfoWithSourceId(String sourceOrderId, String token, String productId) {
        try {
            dbTool.getJdbcTemplate().update("delete from google_purchase_info_source where source_order_id = ? ", new Object[] { sourceOrderId });
            dbTool.getJdbcTemplate().update("insert into google_purchase_info_source(source_order_id, purchase_token,product_id) value(?,?,?) ",
                    new Object[] { sourceOrderId, token, productId });
        } catch (Exception e) {
            LoggerService.error("saveGooglePurchaseInfo sourceid error", e);
        }
    }

    private void recordRefund(String gameOrderId) {
        dbTool.getJdbcTemplate().update(" update success_record set refund=1, refund_time=? where game_order_id = ? ", new Object[] { System.currentTimeMillis() / 1000, gameOrderId });
    }

    private void recordRefundBySourceOrderId(String sourceOrderId) {
        dbTool.getJdbcTemplate().update(" update success_record set refund=1, refund_time=? where source_order_id = ? ", new Object[] { System.currentTimeMillis() / 1000, sourceOrderId });
    }

    private static boolean identifier(String value, int max) {
        return StringUtils.isNotBlank(value) && value.length() <= max && value.equals(value.trim())
                && java.nio.charset.StandardCharsets.ISO_8859_1.newEncoder().canEncode(value);
    }

    // The latin1 prefix index is not a proof of equality. Reject all ambiguous aliases.
    private List<Map<String,Object>> candidates(String receipt, String order) {
        return dbTool.getJdbcTemplate().queryForList(
                "SELECT server_id,payment_channel,source_order_id,game_order_id,user_id,gid,source,refund,free_mojo FROM success_record"
                + " WHERE source_order_id=? OR game_order_id=? FOR UPDATE", new Object[]{receipt,order});
    }

    private static String kind(Map<String,Object> row) {

        Object marker=row.get("free_mojo");
        if (marker==null) return null;
        int n=((Number)marker).intValue();
        if ("giftcard".equals(row.get("source"))) return n==-2 ? "gift" : null;
        if ("sandbox_test".equals(row.get("source"))) return n==-1 ? "local" : null;
        return n==-1 ? "store-test" : n==-3 ? "gm" : n>=0 ? "store" : null;
    }

    public void bindReceiptKind(String source, long uid, com.camelgames.messages.view.ViewReceiptResult receipt) {
        if (receipt==null) return;
        if (receipt.status!=2) {
            receipt.purchaseKind=receipt.status==3 ? "store-test" : "store";
            return;
        }
        if (!identifier(receipt.sourceOrderId,1000)) { receipt.status=0; return; }
        List<Map<String,Object>> rows=dbTool.getJdbcTemplate().queryForList(
                "SELECT source_order_id,game_order_id,source,user_id,refund,free_mojo FROM success_record WHERE source_order_id=?",
                new Object[]{receipt.sourceOrderId});
        if (rows.size()!=1) { receipt.status=0; return; }
        Map<String,Object> row=rows.get(0);
        if (!receipt.sourceOrderId.equals(row.get("source_order_id")) || !source.equals(row.get("source"))
                || !Long.valueOf(uid).equals(row.get("user_id")) || !"0".equals(String.valueOf(row.get("refund")))
                || (!StringUtils.isBlank(receipt.gameOrderId) && !receipt.gameOrderId.equals(row.get("game_order_id")))
                || !identifier((String)row.get("game_order_id"),45) || kind(row)==null) {
            receipt.status=0;
            return;
        }
        receipt.gameOrderId=(String)row.get("game_order_id");
        receipt.purchaseKind=kind(row);
    }

    public int addPaymentSuccessRecordInternal(ViewPaymentResult paymentResult) {
        com.camelgames.PaymentDelivery.requireExternal();
        if (paymentResult == null || paymentResult.verifyFundOnly==null
                || !identifier(paymentResult.sourceOrderId,1000) || !identifier(paymentResult.gameOrderId,45)
                || !identifier(paymentResult.source,45) || paymentResult.userId==null || paymentResult.userId<=0
                || paymentResult.gid==null || paymentResult.gid<=0 || paymentResult.freeMojo==null
                || paymentResult.serverId==null || !identifier(paymentResult.paymentChannel,45)
                || StringUtils.isBlank(paymentResult.purchaseKind)) return payment_failed_status;
        Map<String,Object> expected=new java.util.HashMap<>();
        expected.put("source",paymentResult.source);
        expected.put("free_mojo",paymentResult.freeMojo);
        if (!paymentResult.purchaseKind.equals(kind(expected))) return payment_failed_status;
        // The legacy indexes are non-unique. Use InnoDB next-key locks for this RPC,
        // including an absent receipt. A deadlock aborts the RPC and the caller retries.
        javax.sql.DataSource dataSource = dbTool.getJdbcTemplate().getDataSource();
        if (!org.springframework.transaction.support.TransactionSynchronizationManager.hasResource(dataSource))
            return payment_failed_status;
        dbTool.getJdbcTemplate().execute("SET TRANSACTION ISOLATION LEVEL REPEATABLE READ");
        int serverId=ConstantConfig.isTestServer(paymentResult.serverId) ? 0 : paymentResult.serverId;
        List<Map<String,Object>> rows=candidates(paymentResult.sourceOrderId,paymentResult.gameOrderId);
        if (!rows.isEmpty() || paymentResult.verifyFundOnly) {
            if (rows.size()!=1) return payment_failed_status;
            Map<String,Object> row=rows.get(0);
            boolean exact=Integer.valueOf(serverId).equals(row.get("server_id"))
                    && paymentResult.paymentChannel.equals(row.get("payment_channel"))
                    && paymentResult.sourceOrderId.equals(row.get("source_order_id"))
                    && paymentResult.gameOrderId.equals(row.get("game_order_id"))
                    && paymentResult.source.equals(row.get("source"))
                    && paymentResult.userId.equals(row.get("user_id"))
                    && paymentResult.gid.equals(row.get("gid"))
                    && paymentResult.purchaseKind.equals(kind(row)) && "0".equals(String.valueOf(row.get("refund")));
            return exact ? payment_success_status : payment_failed_status;
        } else {
            dbTool.getJdbcTemplate()
                    .update(" insert into success_record(server_id,payment_channel,source_order_id,game_order_id,gid,amount,user_id,mojo,"
                            + "free_mojo,total_mojo,total_free_mojo,create_time,user_name,level,city_level,country_code,user_channel,rewards,source,redeem,item_mojo) value (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                            new Object[] { serverId, paymentResult.paymentChannel, paymentResult.sourceOrderId,
                                    paymentResult.gameOrderId, paymentResult.gid, paymentResult.currencyAmount, paymentResult.userId, paymentResult.mojo,
                                    paymentResult.freeMojo, paymentResult.totalMojo, paymentResult.totalFreeMojo, paymentResult.createTime,
                                    paymentResult.userName, paymentResult.level, paymentResult.cityLevel, paymentResult.countryCode, paymentResult.userChannel,
                                    JsonUtils.toString(paymentResult.rewards), paymentResult.source, paymentResult.redeem, paymentResult.itemMojo });
            // The optional legacy Taiqi extension is absent in payment-server/sql/create.sql.
            if (StringUtils.isNotBlank(paymentResult.paymentChannelTaiqi)) {
                dbTool.getJdbcTemplate().update("UPDATE success_record SET payment_channel_taiqi=? WHERE id=LAST_INSERT_ID()",
                        new Object[]{paymentResult.paymentChannelTaiqi});
            }
            addPaymentSuccessDevice(paymentResult);
            addFlame(paymentResult);
            TransactionExpire.remove(paymentResult.sourceOrderId);
            return payment_success_status;
        }
    }
    
    public void addFlame(ViewPaymentResult paymentResult) {
        try {
            int recordFlame = paymentResult.recordAOZCoin == null ? 0 : paymentResult.recordAOZCoin;
            int recordFreeFlame = paymentResult.recordFreeAOZCoin == null ? 0 : paymentResult.recordFreeAOZCoin;
            int recordGmFlame = paymentResult.recordGmAOZCoin == null ? 0 : paymentResult.recordGmAOZCoin;
            if (recordFlame == 0 && recordFreeFlame == 0 && recordGmFlame == 0) {
                return;
            }
            int userFlame = paymentResult.userAOZCoin == null ? 0 : paymentResult.userAOZCoin;
            int userFreeFlame = paymentResult.userFreeAOZCoin == null ? 0 : paymentResult.userFreeAOZCoin;
            int userGmFlame = paymentResult.userGmAOZCoin == null ? 0 : paymentResult.userGmAOZCoin;
            float amountNew = paymentResult.currencyAmountNew == null ? 0 : paymentResult.currencyAmountNew;

            dbTool.getJdbcTemplate().update(
                    " INSERT INTO `success_record_flame` (`user_id`, `payment_channel`, `user_channel`, `source_order_id`, `create_time`, `record_flame`, `record_free_flame`, `record_gm_flame`, `user_flame`, `user_free_flame`, `user_gm_flame`, `amount_new`, `server_id`, `gid`, `game_order_id`) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);", new Object[] { paymentResult.userId, paymentResult.paymentChannel, paymentResult.userChannel,
                                    paymentResult.sourceOrderId, paymentResult.createTime, recordFlame, recordFreeFlame, recordGmFlame, userFlame, userFreeFlame, userGmFlame, amountNew,
                                    paymentResult.serverId, paymentResult.gid, paymentResult.gameOrderId });
        } catch (Exception e) {
            LoggerService.error("addDisplayCurrency user=" + paymentResult.userId + " game_order =" + paymentResult.gameOrderId, e);
        }
    }

    public void addPaymentSuccessDevice(ViewPaymentResult paymentResult) {
        try {
            String idfa = getUserAccountIdfa(paymentResult.userId);
            String deviceId = getUserAccountDeviceId(paymentResult.userId);
            String ip = getUserIp(paymentResult.userId);
            if (!StringUtils.isEmpty(idfa) || !StringUtils.isEmpty(deviceId) || !StringUtils.isEmpty(ip)) {
                dbTool.getJdbcTemplate().update(" insert into record_device(game_order_id,device_id,idfa, ip)  value (?,?,?,?)", new Object[] { paymentResult.gameOrderId, deviceId, idfa, ip });
            }
        } catch (Exception e) {
            LoggerService.error("addPaymentSuccessDevice user=" + paymentResult.userId + " game_order =" + paymentResult.gameOrderId, e);
        }
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public JdbcDBTool getReadDBTool() {
        return readDBTool;
    }

    public void setReadDBTool(JdbcDBTool readDBTool) {
        this.readDBTool = readDBTool;
    }

    public String getUserAccountIdfa(long userId) {
        try {
            String channel = (String) ssoDBTool.getJdbcTemplate().query("select channel from user_account where id= ? ", new Object[] { userId },
                    new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    if (rs.next()) {
                        return rs.getString("channel");
                    } else {
                        return null;
                    }
                }
            });
            if (channel != null && channel.contains("ios")) {
                return (String) ssoDBTool.getJdbcTemplate().query("select idfa from user_idfa where user_id= ? ", new Object[] { userId },
                        new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        if (rs.next()) {
                            return rs.getString("idfa");
                        } else {
                            return null;
                        }
                    }
                });
            }
        } catch (Exception e) {

        }
        return null;
    }

    public String getUserAccountDeviceId(long userId) {
        try {
            String deviceId = (String) ssoDBTool.getJdbcTemplate().query("select device_id from user_account where id= ? ", new Object[] { userId },
                    new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    if (rs.next()) {
                        return rs.getString("device_id");
                    } else {
                        return null;
                    }
                }
            });
            return deviceId;
        } catch (Exception e) {

        }
        return null;
    }

    public String getUserIp(long userId) {
        try {
            String ip = (String) ssoDBTool.getJdbcTemplate().query("select ip from ip_count where user_id = ? order by time desc limit 1",
                    new Object[] { userId },
                    new ResultSetExtractor() {

                        @Override
                        public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                            if (rs.next()) {
                                return rs.getString("ip");
                            } else {
                                return null;
                            }
                        }

                    });
            return ip;
        } catch (Exception e) {
            LoggerService.error("get user ip error. user=" + userId, e);
        }
        return null;
    }

    public String getGooglePurchaseToken(String gameOrderId) {
        return (String) dbTool.getJdbcTemplate().query("select purchase_token from google_purchase_info where game_order_id = ? limit 1", new Object[] { gameOrderId }, new ResultSetExtractor() {

            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    return rs.getString("google_purchase_info");
                } else {
                    return null;
                }
            }

        });
    }

    public boolean verifyGooglePurchase(String originalJson, String signature, String userChannel) {
        LoggerService.debug("verify google purchase!originalJson={}, signature={}, userChannel={}", originalJson, signature, userChannel);
        if (originalJson.contains("camel_google_arabc")) {
            GooglePayInfoConf info = GooglePayInfoConf.getPayInfo("camel_google_arabc");
            PublicKey key = Security.generatePublicKey(info.getSecurity3vKey());
            return Security3v.verifyPurchase(key, originalJson, signature);
        } else if (originalJson.contains("camel_google_arab")) {
            GooglePayInfoConf info = GooglePayInfoConf.getPayInfo("camel_google_arab");
            PublicKey key = Security.generatePublicKey(info.getSecurity3vKey());
            return Security3v.verifyPurchase(key, originalJson, signature);
        } else if (originalJson.contains("camel_google_zhaoz")) {
            GooglePayInfoConf info = GooglePayInfoConf.getPayInfo("camel_google_zhaoz");
            PublicKey key = Security.generatePublicKey(info.getSecurity3vKey());
            return Security3v.verifyPurchase(key, originalJson, signature);
        } else if (originalJson.contains("camel_google_vn")) {
            GooglePayInfoConf info = GooglePayInfoConf.getPayInfo("camel_google_vn");
            PublicKey key = Security.generatePublicKey(info.getSecurity3vKey());
            return Security3v.verifyPurchase(key, originalJson, signature);
        } else if (originalJson.contains("camel_google_arabic")) {
            GooglePayInfoConf info = GooglePayInfoConf.getPayInfo("camel_google_arabic");
            PublicKey key = Security.generatePublicKey(info.getSecurity3vKey());
            return Security3v.verifyPurchase(key, originalJson, signature);
        } else {
            GooglePayInfoConf info = GooglePayInfoConf.getPayInfo(userChannel);
            if (info != null) {
                PublicKey key = Security.generatePublicKey(info.getSecurity3vKey());
                return Security3v.verifyPurchase(key, originalJson, signature);
            } else {
                return Security3v.verifyPurchase(originalJson, signature);
            }
        }
    }
    
    public boolean checkPaymentGameOrderOrderExist(String gameOrderId) {
        int count = dbTool.getJdbcTemplate().queryForInt("select count(*) from success_record where game_order_id = ?", new Object[] { gameOrderId });
        return count > 0;
    }
    public int updateOrderRefundStatus(String gameOrderId) {
        com.camelgames.PaymentDelivery.requireExternal();
      return  dbTool.getJdbcTemplate()
        .update("update success_record set refund =1, refund_time = ? where game_order_id = ? and refund = 0", new Object[] { System.currentTimeMillis() / 1000, gameOrderId });
        
        
    }
    
    public UserData getUserInfo(long userId) {
        UserData userData = (UserData) ssoDBTool.getJdbcTemplate().query(
                "select user.*, host.ip,host.http_port from (select id,name,server_id from user_account where id=?) user,server_info,host_info host where user.server_id=server_info.id and server_info.host_id=host.id;",
                new Object[] { userId }, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        if (rs.next()) {
                            UserData userData = new UserData();
                            userData.id = rs.getLong("id");
                            userData.name = rs.getString("name");
                            userData.httpPort = rs.getInt("http_port");
                            userData.serverHost = rs.getString("ip");
                            userData.serverId = rs.getInt("server_id");
                            return userData;
                        } else {
                            return null;
                        }
                    }
                });
        return userData;
    }
    
    public String getIOSGameORderIdBySourceOrderId(String sourceOrderId) {
        String gameOrder = (String) dbTool.getJdbcTemplate().query(
                "select game_order_id from success_record where source_order_id = ? and payment_channel like '%ios%' order by id desc limit 1",
                new Object[] { sourceOrderId }, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        if (rs.next()) {                         
                            return rs.getString("game_order_id");                      
                        } else {
                            return null;
                        }
                    }
                });
        return gameOrder;
    }
    public void saveAppstoreCallback(String environment, String auto_renew_product_id,String notification_type, String original_transaction_id, String auto_renew_status, String expiration_intent, String receiptData, boolean isUpdateOrder) {
        boolean status = Boolean.valueOf(auto_renew_status);
        dbTool.getJdbcTemplate().update(" insert into appstore_callback(time,environment,notification_type,original_transaction_id,auto_renew_status,expiration_intent,receipt_data,auto_renew_product_id, is_update_order)" + "  value (?,?,?,?,?,?,?,?,?)",
                new Object[] { System.currentTimeMillis(), environment, notification_type, original_transaction_id, status, expiration_intent, receiptData,auto_renew_product_id,isUpdateOrder });

    }
    
    /********************************************************************
     * 执行退款相关
     * ****************************************************************/
    public void autoCheckAndRefund() throws Exception {
        com.camelgames.PaymentDelivery.requireExternal();
        List<RefundConfig> refundConfigs = getRefundConfigs();    
        for(RefundConfig config:refundConfigs) {
            LoggerService.debug("payment auto refund get record  channel="+config.getPaymentChannel());
            List<SuccessRecord> recordList = getRefundRecordByTime(config);
            if(recordList.size() >0) {
                long startTime = System.currentTimeMillis();
                sendRefundRequest(recordList);
                LoggerService.debug("payment auto refund finished. chanel={} size={} time={} ",config.getPaymentChannel(),recordList.size(),(System.currentTimeMillis() - startTime));

            }
        }
        
       


        
    }
    private int getLastRefundTime(String channel) throws Exception {
        Integer maxTime = (Integer) dbTool.getJdbcTemplate().query("select max(record_refund_time) as time from refund_record sr where source=? ", new Object[] {channel}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                if (rs.next()) {
                    return rs.getInt("time");
                }
                return 0;
            }
        });
        return maxTime;
    }
    private List<RefundConfig> getRefundConfigs() throws Exception {
          @SuppressWarnings("unchecked")
        List<RefundConfig> configs = (List<RefundConfig>) dbTool.getJdbcTemplate().query("select * from refund_config", new Object[] { }, new ResultSetExtractor() {
              @Override
              public List<RefundConfig> extractData(ResultSet rs) throws SQLException, DataAccessException {
                  List<RefundConfig> configs = new ArrayList<>();
                  while (rs.next()) {
                      RefundConfig config =  new RefundConfig();
                      config.processRow(rs);
                      configs.add(config);
                  }
                  return configs;
              }
          });
          return configs;
      }
    private List<SuccessRecord> getRefundRecordByTime(RefundConfig refundConfig) throws Exception {
        long startTime = System.currentTimeMillis();
          int lastTime = getLastRefundTime(refundConfig.getPaymentChannel());
          String sql = "select * from success_record sr where sr.payment_channel=? and sr.refund>0 and sr.refund_time>? and sr.create_time>=?";
           @SuppressWarnings("unchecked")
        List<SuccessRecord> orders = (List<SuccessRecord>) readDBTool.getJdbcTemplate().query(sql, new Object[] { refundConfig.getPaymentChannel(), lastTime, refundConfig.getRefundStartTime() }, new ResultSetExtractor() {
              @Override
              public List<SuccessRecord> extractData(ResultSet rs) throws SQLException, DataAccessException {
                  List<SuccessRecord> orders = new ArrayList<>();
                  while (rs.next()) {
                      SuccessRecord order =  new SuccessRecord();
                      order.processRow(rs);
                      orders.add(order);
                  }
                  return orders;
              }
          });
           LoggerService.debug("payment auto refund get new record list success. chanel={} size={} time={} ",refundConfig.getPaymentChannel(),orders.size(),(System.currentTimeMillis() - startTime));

            sql = "select * from success_record sr where sr.payment_channel=? and sr.refund>0 and sr.game_order_id in (select game_order_id from refund_record where status=0 and source=?)";
           @SuppressWarnings("unchecked")
        List<SuccessRecord> orders2 = (List<SuccessRecord>) readDBTool.getJdbcTemplate().query(sql, new Object[] { refundConfig.getPaymentChannel(), refundConfig.getPaymentChannel() }, new ResultSetExtractor() {
              @Override
              public List<SuccessRecord> extractData(ResultSet rs) throws SQLException, DataAccessException {
                  List<SuccessRecord> orders = new ArrayList<>();
                  while (rs.next()) {
                      SuccessRecord order =  new SuccessRecord();
                      order.processRow(rs);
                      orders.add(order);
                  }
                  return orders;
              }
          });
           orders.addAll(orders2);
           LoggerService.debug("payment auto refund get failed record list success. chanel={} size={} time={} ",refundConfig.getPaymentChannel(),orders2.size(),(System.currentTimeMillis() - startTime));
          return orders;
          
      }
    
      public void sendRefundRequest(List<SuccessRecord> orders) throws Exception {
          for(SuccessRecord order :orders) {
              UserData userData = PaymentService.instance.getUserInfo(order.getUserId());
              int resultStatus = 0;//0请求失败和214错误，1是请求成功，2请求报错，
              String result = null;
              if (userData == null) {           
                LoggerService.error("payment auto refund user not exist orderId={} channel={} userId={}",order.getGameOrderId(),order.getPaymentChannel(), order.getUserId());
                result = "payment auto refund user not exist orderId="+order.getGameOrderId()+" channel="+order.getPaymentChannel()+" userId="+order.getUserId();
            } else {
                RPCGmPaymentRefund.Request request = new RPCGmPaymentRefund.Request();
                request.refundTime = 1000L * order.getRefundTime();
                request.refundUid = userData.id;
                request.sourceOrderId = order.getSourceOrderId();

                try {
                    Long lastServerRefundTime = serverRefundTime.get(userData.serverHost);
                    if (lastServerRefundTime != null) {
                        long delay = lastServerRefundTime + 500 - Time.nowLong();
                        if (delay > 0) {
                            Thread.sleep(delay); //这个保证对同一个服务器的请求间隔500毫秒以上，不至于触发服务器的并发限制
                        }
                    }
                    RPCGmPaymentRefund.Response response = ServerUtility.call(userData.serverHost + ":" + userData.httpPort, request,
                            RPCGmPaymentRefund.Response.class);
                    serverRefundTime.put(userData.serverHost, Time.nowLong());
                    LoggerService.debug("payment auto refund from server server={},url={} user={} gameOrderId={} result:{}", userData.serverId,
                            userData.serverHost + ":" + userData.httpPort, userData.id, order.getGameOrderId(), response);
                    if (response == null || response.error == 214) {
                        resultStatus = 0;
                    } else if (response.success) {
                        resultStatus = 1;
                    } else {
                        resultStatus = 2;
                    }
                    result = response.toString();
                  } catch (Exception e) {
                      LoggerService.error("payment auto refund from server server=" + userData.serverId + ",url=" + userData.serverHost + ":" + userData.httpPort + " user=" + userData.id +" gameOrderId="+order.getGameOrderId(), e);          
                      resultStatus = 0;
                      result = "payment auto refund from server server=" + userData.serverId + ",url=" + userData.serverHost + ":" + userData.httpPort + " user=" + userData.id +" gameOrderId="+order.getGameOrderId()+"  "+e.getMessage();
                  }
                  
              }
              int isExist = dbTool.getJdbcTemplate().queryForInt("select count(id) from refund_record where game_order_id=? and user_id=?",new Object[] {order.getGameOrderId(), order.getUserId()});
              if(isExist>0) {
                  dbTool.getJdbcTemplate().update(
                          "update refund_record set source_order_id=?, total_mojo_value=?, time=?,record_refund_time=?,refund_source=?,status=?,data_input=?,source=?,server_id=? where game_order_id=? and user_id=?",
                          new Object[] { order.getSourceOrderId(), order.getMojo(), System.currentTimeMillis(),order.getRefundTime(), 1, resultStatus, result,order.getPaymentChannel(),userData.serverId, order.getGameOrderId(), order.getUserId()});
                LoggerService.debug("payment auto refund update refund_record user={} gameOrderId={} status:{}", userData.id, order.getGameOrderId(), resultStatus);

              }else {
                  dbTool.getJdbcTemplate().update(
                          "insert into refund_record (`source_order_id`,`game_order_id`,`total_mojo_value`,`time`,`record_refund_time`,`refund_source`,`status`,`data_input`,`source`,`user_id`,`server_id`) values (?,?,?,?,?,?,?,?,?,?,?)",
                          new Object[] { order.getSourceOrderId(), order.getGameOrderId(),order.getMojo(), System.currentTimeMillis(),order.getRefundTime(), 1, resultStatus,result, order.getPaymentChannel(),order.getUserId(), userData.serverId });
                  LoggerService.debug("payment auto refund insert refund_record user={} gameOrderId={} status:{}", userData.id, order.getGameOrderId(), resultStatus);
     
              }
             
              }
              
              
          }

    public ReceiptResult paymentAppGallery(String receiptData, long userId) throws IOException {
        com.camelgames.PaymentDelivery.requireExternal();
        ReceiptResult receiptResult = new ReceiptResult();
        try {
            // https://developer.huawei.com/consumer/cn/doc/development/HMSCore-References-V5/json-inapppurchasedata-0000001050986125-V5
            LoggerService.debug("appGallery paymentAppGallery uid={}, receipt {}", userId, receiptData);
            Map resMap = paymentAppGallery(receiptData);

            // 购买类型。0：沙盒环境 1：促销，暂不支持。 正式购买不会返回该参数。
            Boolean isSandBox = false;
            if (resMap.containsKey("purchaseType")) {
                if ((Integer) resMap.get("purchaseType") == 0) {
                    isSandBox = true;
                } else {
                    receiptResult.setStatus(payment_failed_status);
                    LoggerService.error("appGallery receiption purchase Type error {}", receiptData);
                    return receiptResult;
                }
            } else {
                isSandBox = false;
            }

            LoggerService.debug("appGallery paymentAppGallery uid={}, receipt result {}", userId, JsonUtils.toString(resMap));
            // 非订阅
            if (resMap.containsKey("kind") && ((Integer) resMap.get("kind") == 0 || (Integer) resMap.get("kind") == 1)) {
                if ((Integer) resMap.get("purchaseState") != 0) {
                    receiptResult.setStatus(payment_failed_status);
                } else {
                    String productid = (String) resMap.get("productId");
                    String id = (String) resMap.get("orderId");
                    String payOrderId = (String) resMap.get("payOrderId");
                    receiptResult.setItemId(productid);
                    receiptResult.setSourceOrderId(id);
                    if (checkPaymentOrderExist(id)) {
                        if (checkPaymentOrderAndUserIdExist(id, userId)) {
                            receiptResult.setStatus(payment_already_exist_status);
                        } else {
                            receiptResult.setStatus(payment_alread_exist_and_not_the_same_user);
                        }
                    } else {
                        if (isSandBox) {
                            receiptResult.setStatus(payment_sadbox_success_status);
                        } else {
                            receiptResult.setStatus(payment_success_status);
                        }
                    }
                    saveAppGalleryReceipt(userId, id, productid, 0, receiptData, System.currentTimeMillis(), null, payOrderId);
                }
                return receiptResult;
            } else {
                receiptResult.setStatus(payment_failed_status);
                LoggerService.error("appGallery process subscription error {}", receiptData);
            }
        } catch (Exception e) {
            receiptResult.setStatus(payment_failed_status);
            LoggerService.error("appGallery receiption parse error", e);
        }
        return receiptResult;
    }

    public Map paymentAppGallery(String receiptData) throws Exception {
        com.camelgames.PaymentDelivery.requireExternal();
        LoggerService.debug("appgallery pay step0 receipt data {}", receiptData);
        Map m3 = JsonUtils.fromStringToMap(receiptData);

        Map m4 = JsonUtils.fromStringToMap(m3.get("d_rep").toString());
        return m4;
    }

    private void saveAppGalleryReceipt(long userId, String sourceOrderId, String procudId, float amount, String receipt, long time, String rootSourceOrder, String payOrderId) {
        try {
            int count = dbTool.getJdbcTemplate().queryForInt("select count(user_id) from appgallery_receipt where user_id=? and source_order_id=?", new Object[] { userId, sourceOrderId });
            if (count == 0) {
                dbTool.getJdbcTemplate().update("insert into  appgallery_receipt (`user_id`,`source_order_id`,`product_id`,`amount`,`receipt`,`time`,`root_source_order`, `pay_order_id`) " +
                                "values(?,?,?,?,?,?,?,?)", new Object[] { userId, sourceOrderId, procudId, amount, receipt, time, rootSourceOrder, payOrderId });
            }
        } catch (Exception e) {
            LoggerService.error("save appstoreReceipt error", e);
        }
    }
         

    public AndroidPublisher getPublisher(String  channel) throws FileNotFoundException, IOException {
        GooglePayInfoConf googlePayInfo = GooglePayInfoConf.getPayInfo(channel);
        GoogleCredential credential = GoogleCredential.fromStream(new FileInputStream(googlePayInfo.getJsonFile())).createScoped(
                Collections.singleton("https://www.googleapis.com/auth/androidpublisher"));
        AndroidPublisher publisher = new AndroidPublisher.Builder(Utils.getDefaultTransport(), Utils.getDefaultJsonFactory(), credential).setApplicationName(googlePayInfo.getPackageName()).build();
        return publisher;

    }
    
    private ProductPurchase checkGoogleReceiptFromGoogle(long userId, String gameOrderId, String sourceOrderId, String productId, String userChannel,
            String purchaseToken) {
        try {
            AndroidPublisher publisher = getPublisher(userChannel);
            GooglePayInfoConf googlePayInfo = GooglePayInfoConf.getPayInfo(userChannel);
            ProductPurchase productPurchase = publisher.purchases().products().get(googlePayInfo.getPackageName(), productId, purchaseToken).execute();
            if (productPurchase != null) {
                LoggerService.debug("check google receipt from google service, user=" + userId + " gameOrder=" + gameOrderId + " sourceOrderId=" + sourceOrderId
                        + " result:" + productPurchase.toPrettyString());
            } else {
                LoggerService.debug("check google receipt from google service, user=" + userId + " gameOrder=" + gameOrderId + " sourceOrderId=" + sourceOrderId
                        + " result: null");
            }
            return productPurchase;
        } catch (Exception e) {
            LoggerService.error("check google receipt from google service error user=" + userId + " sourceOrderId=" + sourceOrderId, e);
        }
        return null;
    }

    private boolean isGoogleSandBoxOrder(long userId, ProductPurchase productPurchase) {
        String productPurchaseStr = null;
        try {
            if (productPurchase != null) {
                productPurchaseStr = productPurchase.toPrettyString();
                //0测试，1促销购买，2.奖励（非购买）
                if (productPurchase.containsKey("purchaseType")) {
                    if (productPurchase.get("purchaseType") != null && productPurchase.get("purchaseType") instanceof Integer
                            && ((Integer) productPurchase.get("purchaseType")).intValue() == 0) {
                        return true;
                    } else if (productPurchase.get("purchaseType") != null && productPurchase.get("purchaseType") instanceof BigDecimal
                            && ((BigDecimal) productPurchase.get("purchaseType")).intValue() == 0) {
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.error("check google receipt sandbox isGoogleSandBoxOrder error user=" + userId + " productPurchase=" + productPurchaseStr, e);
        }
        return false;
    }

    /**
     * <p>
     * 因为google支付不推荐远程验证(采用本地验证)，这个沙盒数据采用后台任务跑
     */
    private void checkGoogleOrderSandBox() {
        @SuppressWarnings("unchecked")
        List<ChannelOrderCheckConfig> configs = (List<ChannelOrderCheckConfig>) dbTool.getJdbcTemplate().query(
                "select * from channel_order_check_config where type=?", new Object[] { ChannelOrderCheckType.check_google_sandbox.name() },
                new ResultSetExtractor() {
                    @Override
                    public List<ChannelOrderCheckConfig> extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<ChannelOrderCheckConfig> configs = new ArrayList<>();
                        while (rs.next()) {
                            ChannelOrderCheckConfig config = new ChannelOrderCheckConfig();
                            config.processRow(rs);
                            configs.add(config);
                        }
                        return configs;
                    }
                });
        for (ChannelOrderCheckConfig checkConfig : configs) {
            long maxId = checkConfig.getStartId();
            String sql = "select * from success_record where payment_channel='" + checkConfig.getPaymentChannel()
                    + "' and user_id in (select id from sand_box_user) and create_time >" + (System.currentTimeMillis() - 7 * 24 * 3600 * 1000);
            if (maxId > 0) {
                sql = "select * from success_record where id>" + maxId + " and payment_channel='" + checkConfig.getPaymentChannel()
                        + "' and user_id in (select id from sand_box_user) ";
            }
            @SuppressWarnings("unchecked")
            List<SuccessRecord> orders = (List<SuccessRecord>) dbTool.getJdbcTemplate().query(sql, new Object[] {}, new ResultSetExtractor() {
                @Override
                public List<SuccessRecord> extractData(ResultSet rs) throws SQLException, DataAccessException {
                    List<SuccessRecord> orders = new ArrayList<>();
                    while (rs.next()) {
                        SuccessRecord order = new SuccessRecord();
                        order.processRow(rs);
                        orders.add(order);
                    }
                    return orders;
                }
            });
            LoggerService.debug("check google receipt sandbox, get check list size=" + orders.size());

            for (SuccessRecord record : orders) {
                if (record.getFreeMojo() == -1) {
                    continue;
                }

                String[] token = (String[]) dbTool.getJdbcTemplate().query(
                        "select purchase_token,product_id from google_purchase_info_source where source_order_id=?", new Object[] { record.getSourceOrderId() },
                        new ResultSetExtractor() {
                            @Override
                            public String[] extractData(ResultSet rs) throws SQLException, DataAccessException {
                                if (rs.next()) {
                                    return new String[] { rs.getString("purchase_token"), rs.getString("product_id") };
                                }
                                return null;
                            }
                        });
                if (token == null || StringUtils.isEmpty(token[1])) {
                    LoggerService.debug(
                            "check google receipt sandbox, get token is null  user=" + record.getUserId() + " sourceOrderId=" + record.getSourceOrderId());
                } else {
                    ProductPurchase productPurchase = checkGoogleReceiptFromGoogle(record.getUserId(), record.getGameOrderId(), record.getSourceOrderId(),
                            token[1], record.getPaymentChannel(), token[0]);
                    boolean isSandBox = isGoogleSandBoxOrder(record.getUserId(), productPurchase);
                    if (isSandBox) {
                        dbTool.getJdbcTemplate().update("update success_record set free_mojo=? where id=? ", new Object[] { -1, record.getId() });
                        LoggerService
                                .debug("check google receipt sandbox, set sandbox user=" + record.getUserId() + " sourceOrderId=" + record.getSourceOrderId());
                    }
                }
            }
            if (maxId > 0) {
                dbTool.getJdbcTemplate().update("update channel_order_check_config set start_id=? where id=? ", new Object[] { 0, checkConfig.getId() });
            }
        }
    }

    protected RPCDouyinPaymentReceipt.Response sendDouyin(UserData userData, RPCDouyinPaymentReceipt.Request request) throws Exception {
        return ServerUtility.call(userData.serverHost + ":" + userData.httpPort,request,RPCDouyinPaymentReceipt.Response.class);
    }

    public String douyinPayToGameServer(DouyinPaymentOrder order) {
        com.camelgames.PaymentDelivery.requireExternal();
        UserData userData = PaymentService.instance.getUserInfo(Long.valueOf(order.extra));
        if (userData == null) {
            LoggerService.error("douyin payment user is not exist id=" + order.extra);
            return "FAIL";
        }
        RPCDouyinPaymentReceipt.Request request = new RPCDouyinPaymentReceipt.Request();
        request.userId = userData.id;
        request.source = "douyin_pay";
        request.gameOrderId = order.gameOrderId;
        request.sourceOrderId = order.sourceOrderId;
        request.paymentType = order.payType;
        request.currency = "RMB";
        request.currencyAmount = order.orderAmount / 100.0d;
        request.sandBox = !order.isOnline;
        try {
            RPCDouyinPaymentReceipt.Response response = sendDouyin(userData,request);
            LoggerService.debug("douyin payment from server server=" + userData.serverId + ",url=" + userData.serverHost + ":" + userData.httpPort + " user=" + userData.id
                    + "result:" + response);
            if(response == null) {
                LoggerService.error("douyin payment from server server=" + userData.serverId + ",url=" + userData.serverHost + ":" + userData.httpPort + " user="
                        + userData.id + " result is null");
                return "FAIL";
            } else if(!response.success) {
                LoggerService.error("douyin payment from server server=" + userData.serverId + ",url=" + userData.serverHost + ":" + userData.httpPort + " user="
                        + userData.id + " result ="+response);
                return "FAIL";
            } else {
                if (response.status == 1) {
                    LoggerService.debug("douyin payment from server server=" + userData.serverId + ",url=" + userData.serverHost + ":" + userData.httpPort + " user="
                            + userData.id + " result ="+response.status+" success");
                    return "SUCCESS";
                } else {
                    LoggerService.debug("douyin payment errror, server=" + userData.serverId + ",url=" + userData.serverHost + ":" + userData.httpPort + " user="
                            + userData.id + " res:" + response.status);
                    return "FAIL";
                }
            }
        } catch (Exception e) {
            LoggerService.error("douyin payment error, user=" + userData.id, e);
            return "FAIL";
        }
    }
    
    public CamelOrderStatus camelpayToGameServer(CamelPaymentOrder  order) {
        com.camelgames.PaymentDelivery.requireExternal();
        UserData userData = PaymentService.instance.getUserInfo(order.userId);
        if (userData == null) {           
          
            LoggerService.error("camel payment user is not exist id="+order.userId);
            return CamelOrderStatus.USER_NOT_FOUND;
        }
        RPCCamelPaymentReceipt.Request request = new RPCCamelPaymentReceipt.Request();
        request.userId = userData.id;
        request.source = order.source;
        request.sourceOrderId = order.transaction_id;
        request.currency = order.currency;
        request.amount = order.amount;
        request.currencyAmount = order.currencyAmount;
        request.flame = order.flame;
        request.freeFlame = order.freeFlame;
        request.paymentType =order.paymentType;
        request.gId =Integer.parseInt(order.itemId);
        request.source = order.source;
        request.sandBox = order.sandBox;
        request.status = order.notificationType;
        request.timestamp = order.timestamp;
        request.recordAmount = order.recordAmount;
        request.invitationCode = order.invitationCode;
        try {
            RPCCamelPaymentReceipt.Response response = ServerUtility.call(userData.serverHost + ":" + userData.httpPort, request, RPCCamelPaymentReceipt.Response.class);
            LoggerService.debug("camel payment from server server=" + userData.serverId + ",url=" + userData.serverHost + ":" + userData.httpPort + " user=" + userData.id + " result:"
                    + response);
            if(response == null) {
                LoggerService.error("camel payment from server server=" + userData.serverId + ",url=" + userData.serverHost + ":" + userData.httpPort + " user=" + userData.id + " result is null");
                return CamelOrderStatus.INTERNAL_ERROR;
            }else if(!response.success) {
                LoggerService.error("camel payment from server server=" + userData.serverId + ",url=" + userData.serverHost + ":" + userData.httpPort + " user=" + userData.id + " result ="+response);
                return CamelOrderStatus.NOTIFICATION_SERVER_ERROR;   
            } else {
                if (response.status == 1) {
                    LoggerService.debug("camel payment from server server=" + userData.serverId + ",url=" + userData.serverHost + ":" + userData.httpPort + " user=" + userData.id + " result ="+response.status+" success");
                    return CamelOrderStatus.SUCCESS;
                } else {
                    LoggerService.debug("camel payment errror, server=" + userData.serverId + ",url=" + userData.serverHost + ":" + userData.httpPort + " user=" + userData.id+ " res:"+response.status);
                    return CamelOrderStatus.GAMESERVER_ERROR;           
                }         
            }
        } catch (Exception e) {
            LoggerService.error("paypal payment error, user=" + userData.id, e); 
            return CamelOrderStatus.INTERNAL_ERROR;
        }
    }
    
    public String getGameOrderIdBySourceOrderId(String source, String sourceOrderId) {
        String gameOrder = (String) dbTool.getJdbcTemplate().query(
                "select game_order_id from success_record where source = ? and  source_order_id = ?  order by id desc limit 1",
                new Object[] { source, sourceOrderId }, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        if (rs.next()) {                         
                            return rs.getString("game_order_id");                      
                        } else {
                            return null;
                        }
                    }
                });
        return gameOrder;
    }
    
    public void saveAppstoreNotifyData(String nodifyId, long time, String notifyType, String orderIds, String data, boolean isUpdate) {
        dbTool.getJdbcTemplate().update(" insert into appstore_notify(nodify_id, notification_type, time, order_ids, receipt_data, is_update)" + "  value (?,?,?,?,?,?)", new Object[] { nodifyId,
                notifyType, time, orderIds, data, isUpdate });

    }

    public void saveAppstoreNotifyOrderData(String nodifyId, long time, String notifyType, boolean autoRenew, String originalTransactionId, String gameOrderId, int autoRenewStatus, long userId,
            long originalTime) {
        dbTool.getJdbcTemplate().update(" insert into appstore_notify_order(nodify_id,time,notification_type,original_transaction_id,game_order_id,auto_renew,auto_renew_status,user_id,original_time)"
                + "  value (?,?,?,?,?,?,?,?,?)", new Object[] { nodifyId, time, notifyType, originalTransactionId, gameOrderId, autoRenew, autoRenewStatus, userId, originalTime });
    }

    public long getGoogleRefundTime(String purchaseToken) {
        long refundTime = (Long) dbTool.getJdbcTemplate().query(
                "select voided_time from google_voided_purchase where purchase_token = ? ",
                new Object[] { purchaseToken }, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        if (rs.next()) {
                            return rs.getLong("voided_time");
                        } else {
                            return 0L;
                        }
                    }
                });
        return refundTime;
    }

    /**
     * ============================================================================================================
     * 退款部分
     * ============================================================================================================
     */
    /**
     * 后期再做修改，增加source_order_id处理
     **/
    public long getGoogleRefundTime(String purchaseToken, String sourceOrderId) {
        long refundTime = (Long) dbTool.getJdbcTemplate().query("select voided_time from google_voided_purchase where purchase_token = ? or source_order_id=?", new Object[] { purchaseToken,
                StringUtils.isEmpty(sourceOrderId) ? "-" : sourceOrderId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    return rs.getLong("voided_time");
                } else {
                    return 0L;
                }
            }
        });
        return refundTime;
    }

    /**
     * <p>
     * 根據sourceOrderId 在successRecord记录里打上退款标记
     *
     * @param sourceOrderId
     * @param refundTime
     * @return boolean
     *
     */
    public boolean refundWithSourceOrderId(String sourceOrderId, long refundTime) {
        com.camelgames.PaymentDelivery.requireExternal();
        if (refundTime > Integer.MAX_VALUE) {
            refundTime = refundTime / 1000;
        }
        int count = dbTool.getJdbcTemplate().update("update success_record set refund =1, refund_time = ? where source_order_id = ?", new Object[] { refundTime, sourceOrderId });
        return count > 0;
    }

    public void addGoogleReceiptRefundError(String sourceOrderId,String purchaseToken,long voidedTime) {
        try {
            boolean isExist = (Boolean) dbTool.getJdbcTemplate().query(
                    "select id from google_refund_error where purchase_token = ? ",
                    new Object[] { purchaseToken }, new ResultSetExtractor() {
                        @Override
                        public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                            if (rs.next()) {
                                return true;
                            } else {
                                return false;
                            }
                        }
                    });
            if(!isExist) {
                PaymentService.instance.getDbTool().getJdbcTemplate().update(" INSERT INTO `google_refund_error` (`source_order_id`, `purchase_token`, `voided_time`, `refund_time`) "
                        + "VALUES (?, ?, ?, ?);", new Object[] { sourceOrderId, purchaseToken, voidedTime, System.currentTimeMillis() });
            }
        } catch(Exception e) {
            LoggerService.error("google Receipt add refund error, soid="+sourceOrderId+" token="+purchaseToken, e);
        }
    }

    /**
     * 根据sourceOrderId查订单
     *
     * **/
    public List<SuccessRecord> getSuccessRecordBySourceOrderId(String sourceOrderId) throws Exception {
        @SuppressWarnings("unchecked")
        List<SuccessRecord> orders2 = (List<SuccessRecord>) dbTool.getJdbcTemplate().query("select * from success_record where source_order_id=?", new Object[] { sourceOrderId },
                new ResultSetExtractor() {
                    @Override
                    public List<SuccessRecord> extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<SuccessRecord> orders = new ArrayList<SuccessRecord>();
                        while (rs.next()) {
                            SuccessRecord order = new SuccessRecord();
                            order.processRow(rs);
                            orders.add(order);
                        }
                        return orders;
                    }
                });

        return orders2;

    }
}
