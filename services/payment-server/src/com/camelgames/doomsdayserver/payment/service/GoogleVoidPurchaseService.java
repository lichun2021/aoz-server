package com.camelgames.doomsdayserver.payment.service;

import com.camelgames.doomsdayserver.payment.ConstantConfig;
import com.camelgames.doomsdayserver.payment.bean.GooglePayInfoConf;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.util.Utils;
import com.google.api.services.androidpublisher.AndroidPublisher;
import com.google.api.services.androidpublisher.model.VoidedPurchase;
import com.google.api.services.androidpublisher.model.VoidedPurchasesListResponse;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.io.FileInputStream;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class GoogleVoidPurchaseService {
    JdbcDBTool dbTool;

    public void init() {
        if (!com.camelgames.PaymentDelivery.external()) return;
        if (ConstantConfig.is_main_server) {
            GooglePayInfoConf.init();
            Executors.newSingleThreadScheduledExecutor().scheduleWithFixedDelay(new Runnable() {
                @Override
                public void run() {
                    List<GooglePayInfoConf> list = GooglePayInfoConf.getPayInfoList();
                    for (GooglePayInfoConf info : list) {
                        try {
                            load(info.getPayChannel());
                        } catch (Throwable e) {
                            LoggerService.error("GoogleVoidPurchaseService load " + info.getPayChannel() + " error", new RuntimeException(e));
                        }
                    }
                }

            }, 15000, Time.Hour / 2, TimeUnit.MILLISECONDS);
        }
    }

    protected void load(String channel) throws Exception {
        GooglePayInfoConf googlePayPackageInfo = GooglePayInfoConf.getPayInfo(channel);
        String jsonFile = googlePayPackageInfo.getJsonFile();
        if (StringUtils.isEmpty(jsonFile)) {
            LoggerService.error("channel {} , json file is empty!", channel);
            return;
        }
        GoogleCredential credential = GoogleCredential.fromStream(new FileInputStream(jsonFile))
                .createScoped(Collections.singleton("https://www.googleapis.com/auth/androidpublisher"));

        String packageName = googlePayPackageInfo.getPackageName();
        AndroidPublisher publisher = new AndroidPublisher.Builder(Utils.getDefaultTransport(), Utils.getDefaultJsonFactory(), credential)
                .setApplicationName(packageName).build();
        long getLastVoidedTime = getLastVoidedTime(packageName) + 1;
        getLastVoidedTime = Math.max(getLastVoidedTime, System.currentTimeMillis() - 28 * 24 * 3600 * 1000L);

        com.google.api.services.androidpublisher.AndroidPublisher.Purchases.Voidedpurchases.List list = publisher.purchases().voidedpurchases()
                .list(packageName).setStartTime(getLastVoidedTime);
        int count = 0;
        while (true) {
            VoidedPurchasesListResponse response = list.execute();
            if (response.getVoidedPurchases() != null && response.getVoidedPurchases().size() > 0) {
                for (VoidedPurchase item : response.getVoidedPurchases()) {
                    LoggerService.debug("find void data!package={} content= {}", packageName, item.toString());
                    count++;
                    dbTool.getJdbcTemplate().update("delete from google_voided_purchase where purchase_token = ?", new Object[] { item.getPurchaseToken() });
                    dbTool.getJdbcTemplate().update("insert into google_voided_purchase(purchase_token,voided_time, package_name) value(?, ?, ?)",
                            new Object[] { item.getPurchaseToken(), item.getVoidedTimeMillis(), packageName });

                    boolean gameOrderIdSuccess = refundWithGameOrderId(item);
                    boolean sourceOrderIdSuccess = false;
                    if (!gameOrderIdSuccess) {
                        sourceOrderIdSuccess = refundWithSourceOrderId(item);
                    }
                    if (!gameOrderIdSuccess && !sourceOrderIdSuccess) {
                        LoggerService.error("void purchase token can not find success record!item={}", item.toString());
                        PaymentService.instance.addGoogleReceiptRefundError(null, item.getPurchaseToken(), System.currentTimeMillis());
                    }
                }

                if (response.getTokenPagination() != null && !StringUtils.isEmpty(response.getTokenPagination().getNextPageToken())) {
                    list.set("token", response.getTokenPagination().getNextPageToken());
                } else {
                    break;
                }
            } else {
                break;
            }
            Thread.sleep(Time.Minute);
        }
        LoggerService
                .error("GoogleVoidPurchaseService load success! lastVoidedTime=" + getLastVoidedTime + " packageName=" + packageName + " void count=" + count);
    }

    private boolean refundWithSourceOrderId(VoidedPurchase item) {
        String sourceOrderId = (String) dbTool.getJdbcTemplate().query("select source_order_id from google_purchase_info_source where purchase_token = ? ",
                new Object[] { item.getPurchaseToken() }, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        if (rs.next()) {
                            return rs.getString(1);
                        }
                        return null;
                    }
                });
        if (sourceOrderId != null) {
            dbTool.getJdbcTemplate().update("update success_record set refund =1, refund_time = ? where source_order_id = ?",
                    new Object[] { item.getVoidedTimeMillis() / 1000, sourceOrderId });
            return true;
        } else {
            return false;
        }
    }

    private boolean refundWithGameOrderId(VoidedPurchase item) {
        String gameOrderId = (String) dbTool.getJdbcTemplate().query("select game_order_id from google_purchase_info where purchase_token = ? ",
                new Object[] { item.getPurchaseToken() }, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        if (rs.next()) {
                            return rs.getString(1);
                        }
                        return null;
                    }
                });
        if (gameOrderId != null) {
            dbTool.getJdbcTemplate().update("update success_record set refund =1, refund_time = ? where game_order_id = ?",
                    new Object[] { item.getVoidedTimeMillis() / 1000, gameOrderId });
            return true;
        } else {
            return false;
        }
    }

    private long getLastVoidedTime(String packageName) {
        long lastVoidedTime = (Long) dbTool.getJdbcTemplate().query("select max(voided_time) from google_voided_purchase where package_name= ?",
                new Object[] { packageName }, new ResultSetExtractor() {

            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    return rs.getLong(1);
                }
                return 0L;
            }
        });
        return lastVoidedTime;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }
}
