package com.camelgames.doomsdayserver.payment.utils;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import org.apache.commons.io.IOUtil;

import com.camelgames.doomsdayserver.payment.service.LoggerService;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;

public class OnestoreTools {
    private static final String sandboxServerHost = "sbpp.onestore.co.kr";
    private static final String productServerHost = "apis.onestore.co.kr";
    //    private static final String clientId = "com.camelgames.aoz.onestroe";
    private static final String clientId = "com.camelgames.aoz";
    public static final String packageName = clientId; //文档就是这样定义的
    //private static final String clientSecret = "Wpf9KLVkAMImaGdBV3NkzTKYwQhUSOfUbK/7MvZ8iK8=";
    private static final String clientSecret = "9J03WCNlDpWndm5wm1m4D8E+jiVJaaUCNkzIIoWbKf0=";

    public static String getAccessToken(boolean isSandbox) {
        String serverHost = isSandbox ? sandboxServerHost : productServerHost;
        HttpURLConnection conn = null;
        String request = String.format("https://%s/v2/oauth/token", serverHost);
        int timeout = 10000;
        try {
            conn = (HttpURLConnection) (new URL(request)).openConnection();
            conn.setConnectTimeout(timeout);
            conn.setReadTimeout(timeout);
            conn.setDoInput(true);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-type", "application/x-www-form-urlencoded;charset=UTF-8");
            conn.setRequestMethod("POST");
            conn.connect();
            OutputStream outputStream = conn.getOutputStream();
            String requestBody = String.format("grant_type=client_credentials&client_id=%s&client_secret=%s", clientId, clientSecret);
            outputStream.write(requestBody.getBytes(StandardCharsets.UTF_8));
            outputStream.flush();
            outputStream.close();

            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                String responseStr = IOUtil.toString(conn.getInputStream(), "utf-8");
                LoggerService.debug("get onestore accesstoken, response={}", responseStr);
                Map m = JsonUtils.fromStringToMap(responseStr);
                if (m.containsKey("status") && m.containsKey("access_token") && "SUCCESS".equals(m.get("status"))) {
                    return m.get("access_token").toString();
                } else {
                    throw RPCExceptions.unknow("get onestore accesstoken error! result not success! result=%s", responseStr);
                }
            } else {
                String responseStr = IOUtil.toString(conn.getErrorStream(), "utf-8");
                throw RPCExceptions.unknow("get onestore accesstoken error! code=%d, response=%s", responseCode, responseStr);
            }

        } catch (Exception e) {
            throw RPCExceptions.unknow(e);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static HttpURLConnection createGetUrlConnection(String request, String accessToken, int timeout) throws MalformedURLException, IOException {
        HttpURLConnection conn = null;
        conn = (HttpURLConnection) (new URL(request)).openConnection();
        conn.setConnectTimeout(timeout);
        conn.setReadTimeout(timeout);

        conn.setRequestProperty("Content-type", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + accessToken);
        conn.setRequestMethod("GET");
        return conn;
    }

    public static String getPurchaseDetailsByProductId(boolean isSandbox, String accessToken, String purchaseId, String productId) {
        String serverHost = isSandbox ? sandboxServerHost : productServerHost;
        String request = String.format("https://%s/v2/purchase/details-by-productid/%s/%s/%s", serverHost, purchaseId, packageName, productId);
        HttpURLConnection conn = null;
        try {
            conn = createGetUrlConnection(request, accessToken, 10000);

            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                String responseStr = IOUtil.toString(conn.getInputStream(), "utf-8");
                return responseStr;
            } else {
                String responseStr = IOUtil.toString(conn.getErrorStream(), "utf-8");
                throw RPCExceptions.unknow("get onestore developerPayload error! code=%d, response=%s", responseCode, responseStr);
            }
        } catch (Exception e) {
            throw RPCExceptions.unknow(e);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    public static List<OnestoreVoidRecord> getVoidedPurchases(boolean isSandbox, long startTime, long endTime) {
        Map<String, OnestoreVoidRecord> resultMap = new TreeMap<String, OnestoreVoidRecord>();
        String serverHost = isSandbox ? sandboxServerHost : productServerHost;        
        String accessToken = getAccessToken(isSandbox);
       
        if (accessToken != null) {
            String continuetionKey = null;
            for (int i = 0; i < 100; ++i) { //正常情况下应该不会循环这么多次,这个只是保险
                String voidedResponse = getVoidedPurchases(serverHost, accessToken, packageName, continuetionKey, 100, startTime, endTime);
                Map m = JsonUtils.fromStringToMap(voidedResponse);
                if (m.containsKey("voidedPurchaseList")) {
                    List<Map> list = (List<Map>) m.get("voidedPurchaseList");
                    for (Map recordData : list) {
                        OnestoreVoidRecord r = new OnestoreVoidRecord(recordData);
                        resultMap.put(r.purchaseId, r);
                    }
                    if (m.containsKey("continuationKey") && m.get("continuationKey") != null) {
                        continuetionKey = m.get("continuationKey").toString();
                    } else {
                        break;
                    }
                } else { //这个时候一般是返回没有找到结果之类的
                    break;
                }
            }
        }
        return new ArrayList<>(resultMap.values());
    }

    private static String toQueryStr(String continuetionKey, int maxResults, long startTime, long endTime) {
        Map<String, String> paramMap = new TreeMap<String, String>();
        if (continuetionKey != null) {
            paramMap.put("continuationKey", continuetionKey);
        }
        paramMap.put("maxResults", new Integer(maxResults).toString());
        paramMap.put("startTime", new Long(startTime).toString());
        paramMap.put("endTime", new Long(endTime).toString());

        try {
            if (paramMap.size() > 0) {
                StringBuilder sb = new StringBuilder();
                for (Entry<String, String> entry : paramMap.entrySet()) {
                    sb.append(entry.getKey()).append("=").append(URLEncoder.encode(entry.getValue(), "utf-8")).append("&");
                }
                return sb.substring(0, sb.length() - 1);
            } else {
                return "";
            }
        } catch (Exception e) {
            throw RPCExceptions.unknow(e);
        }

    }
    private static String getVoidedPurchases(String host, String accessToken, String packageName, String continuetionKey, int maxResults, long startTime,
            long endTime) {
        String request = String.format("https://%s/v2/purchase/voided-purchases/%s?%s", host, packageName,
                toQueryStr(continuetionKey, maxResults, startTime, endTime));
        HttpURLConnection conn = null;
        try {
            conn = createGetUrlConnection(request, accessToken, 15000);

            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                String responseStr = IOUtil.toString(conn.getInputStream(), "utf-8");
                LoggerService.debug("get onestore voided purchase success! url {}, response {}", request, responseStr);
                return responseStr;
            } else {
                String responseStr = IOUtil.toString(conn.getErrorStream(), "utf-8");
                throw RPCExceptions.unknow("get onestore voided purchase error! code=%d, response=%s", responseCode, responseStr);
            }
        } catch (Exception e) {
            throw RPCExceptions.unknow(e);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

}
