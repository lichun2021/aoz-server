package com.camelgames.doomsdayserver.payment.service.google;

import com.camelgames.doomsdayserver.payment.bean.GooglePayInfoConf;
import com.camelgames.doomsdayserver.payment.service.LoggerService;
import com.camelgames.tools.Time;
import com.google.api.client.googleapis.util.Utils;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.services.androidpublisher.AndroidPublisher;
import com.google.api.services.androidpublisher.model.ProductPurchase;
import com.google.api.services.androidpublisher.model.SubscriptionPurchase;
import com.google.api.services.androidpublisher.model.VoidedPurchase;
import com.google.api.services.androidpublisher.model.VoidedPurchasesListResponse;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class GooglePublisher {
    public static GooglePublisher instance;
    public void init() {
        if (!com.camelgames.PaymentDelivery.external()) return;
        instance = this;
    }

    public List<VoidedPurchase> loadVoidedPurchasesList(String channel, long lastLoadedTime) throws Exception {
        com.camelgames.PaymentDelivery.requireExternal();
        GooglePayInfoConf googlePayPackageInfo = GooglePayInfoConf.getPayInfo(channel);
        AndroidPublisher publisher = googlePayPackageInfo.getPublisher();
        com.google.api.services.androidpublisher.AndroidPublisher.Purchases.Voidedpurchases.List list = publisher.purchases().voidedpurchases().list(googlePayPackageInfo.getPackageName()).setStartTime(lastLoadedTime);
        List<VoidedPurchase>  resultList = new ArrayList<>();
        while (true) {
            VoidedPurchasesListResponse response = list.execute();
            LoggerService.debug("GoogleService startTime={} data={}", new Date(lastLoadedTime),response.toString());
            if(response.getVoidedPurchases() == null || response.getVoidedPurchases().size() == 0) {
                break;
            }
            resultList.addAll(response.getVoidedPurchases());
            if (response.getTokenPagination() != null && ! StringUtils.isEmpty(response.getTokenPagination().getNextPageToken())) {
                list.setToken(response.getTokenPagination().getNextPageToken());
            } else {
                break;
            }
            Thread.sleep(Time.Minute);
        }
        LoggerService.debug("GoogleService loadVoidedList size={} startTime={}", resultList.size(), new Date(lastLoadedTime));
        return resultList;
    }

    public ProductPurchase getProductPurchase(String packageName, String productId, String purchaseToken) {
        com.camelgames.PaymentDelivery.requireExternal();
        try {

            GooglePayInfoConf googlePayInfo = GooglePayInfoConf.getPayInfoByPackageName(packageName);
            ProductPurchase productPurchase = googlePayInfo.getPublisher().purchases().products().get(googlePayInfo.getPackageName(), productId, purchaseToken).execute();
            LoggerService.debug("GoogleService getProductPurchase  packageName=" + packageName + " productId=" + productId + " purchaseToken=" + purchaseToken + " result:" + (productPurchase == null ? null
                    : productPurchase.toPrettyString()));
            return productPurchase;
        } catch (Exception e) {
            LoggerService.error("GoogleService getProductPurchase  packageName=" + packageName + " productId=" + productId + " purchaseToken=" + purchaseToken, e);
        }
        return null;
    }

    public SubscriptionPurchase getSubscriptionPurchase(String packageName, String productId, String purchaseToken) {
        com.camelgames.PaymentDelivery.requireExternal();
        try {
            GooglePayInfoConf googlePayInfo = GooglePayInfoConf.getPayInfoByPackageName(packageName);
            SubscriptionPurchase subscriptionPurchase = googlePayInfo.getPublisher().purchases().subscriptions().get(googlePayInfo.getPackageName(), productId, purchaseToken).execute();
            return subscriptionPurchase;
        }catch(Exception e) {
            LoggerService.error("GoogleService getSubscriptionPurchase  packageName=" + packageName + " productId=" + productId + " purchaseToken=" + purchaseToken, e);
        }
        return null;
    }

    public boolean cancelSubscription(String packageName,String productId,String purchaseToken) throws IOException {
        com.camelgames.PaymentDelivery.requireExternal();
        try {
            GooglePayInfoConf googlePayInfo = GooglePayInfoConf.getPayInfoByPackageName(packageName);
            com.google.api.services.androidpublisher.AndroidPublisher.Purchases.Subscriptions.Cancel cancel = googlePayInfo.getPublisher().purchases().subscriptions().cancel(googlePayInfo.getPackageName(), productId, purchaseToken);
            cancel.execute();
            return true;
        }catch(Exception e) {
            LoggerService.error("GoogleService cancelSubscription  packageName=" + packageName + " productId=" + productId + " purchaseToken=" + purchaseToken, e);
        }
        return false;
    }

    public boolean refundSubscription(String packageName,String productId,String purchaseToken) throws IOException {
        com.camelgames.PaymentDelivery.requireExternal();
        try {
            GooglePayInfoConf googlePayInfo = GooglePayInfoConf.getPayInfoByPackageName(packageName);
            com.google.api.services.androidpublisher.AndroidPublisher.Purchases.Subscriptions.Refund refund = googlePayInfo.getPublisher().purchases().subscriptions().refund(googlePayInfo.getPackageName(), productId, purchaseToken);
            refund.execute();
            return true;
        }catch(Exception e) {
            LoggerService.error("GoogleService refundSubscription  packageName=" + packageName + " productId=" + productId + " purchaseToken=" + purchaseToken, e);
        }
        return false;

    }

    public boolean revokeSubscription(String packageName,String productId,String purchaseToken) throws IOException {
        com.camelgames.PaymentDelivery.requireExternal();
        try {
            GooglePayInfoConf googlePayInfo = GooglePayInfoConf.getPayInfoByPackageName(packageName);
            com.google.api.services.androidpublisher.AndroidPublisher.Purchases.Subscriptions.Revoke revoke = googlePayInfo.getPublisher().purchases().subscriptions().revoke(googlePayInfo.getPackageName(), productId, purchaseToken);
            revoke.execute();
            return true;
        }catch(Exception e) {
            LoggerService.error("GoogleService revokeSubscription  packageName=" + packageName + " productId=" + productId + " purchaseToken=" + purchaseToken, e);
        }
        return false;
    }


    public static void main(String[] args) throws FileNotFoundException, IOException {

        GoogleCredentials credentials = GoogleCredentials.fromStream(new FileInputStream("conf/War and Order-efc397e8169b.json")).createScoped(Lists.newArrayList(
                "https://www.googleapis.com/auth/androidpublisher"));
        HttpRequestInitializer requestInitializer = new HttpCredentialsAdapter(credentials);
        AndroidPublisher publisher = new AndroidPublisher.Builder(Utils.getDefaultTransport(), Utils.getDefaultJsonFactory(), requestInitializer).setApplicationName("com.camelgames.superking")
                .build();
        com.google.api.services.androidpublisher.AndroidPublisher.Purchases.Voidedpurchases.List list = publisher.purchases().voidedpurchases().list("com.camelgames.superking").setStartTime(System
                .currentTimeMillis() - 15 * 24 * 3600 * 1000L);
        VoidedPurchasesListResponse response = list.execute();
        System.out.println(response.toString());
        if (response.getVoidedPurchases() != null && response.getVoidedPurchases().size() > 0) {
            for (VoidedPurchase item : response.getVoidedPurchases()) {
                System.out.println(item.toString());

            }
        }
    }
}
