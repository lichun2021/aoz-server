package com.camelgames.activityserver.configs;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.io.IOUtil;
import org.apache.commons.lang.StringUtils;

import com.camelgames.activityserver.GameError;
import com.camelgames.activityserver.service.LoggerService;
import com.camelgames.tools.FileConfig;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.MD5;

public class UQMobileConfManager {
    public final static String order_uri_suffix = "pay/changty/order";
    public final static String get_mobile_suffix = "channel/UQ/getMobile";
    public final static String query_uri_suffix = "pay/changty/query";
    
    public static String server_url;
    public static String uq_access_key = "";
    public static String uq_request_prefix = "";
    public static String uq_request_key = "";
    public static String uq_resource_value = "Camel";
    public static String taiqi_cpid = "12";
    public static String taiqi_appid = "12";
    public static String uq_channel_id = "";
 

    public static void init() {
        FileConfig config = new FileConfig();
        config.setConfigFileName("system.conf");
        config.init();
        uq_request_prefix = config.getProperty("uq_request_prefix");
        uq_access_key = config.getProperty("uq_access_key");
        uq_request_key = config.getProperty("uq_request_key");
        uq_resource_value = config.getProperty("uq_resource_value");
        uq_channel_id = config.getProperty("uq_channel_id");
        taiqi_cpid = config.getProperty("taiqi_cpid");
        taiqi_appid = config.getProperty("taiqi_appid");
        server_url = config.getProperty("server_url");
    }
    
    public static String getOrderSign(Map params, String requestKey) {
        // MD5规则：amount + channel_trans_id + mobile + payTime +resource +
        // requestKey
        String orgStr = String.valueOf(params.get("amount")) + String.valueOf(params.get("channel_trans_id")) + String.valueOf(params.get("mobile")) + String.valueOf(params.get("payTime"))
                + String.valueOf(params.get("resource")) + requestKey;
        String sign = MD5.Encoder(orgStr);
        LoggerService.debug("orderOrg:" + orgStr + ",sign:" + sign);
        return sign;
    }
      
    public static String callWithTimeout(String url, byte[] data, int timeout) {
        HttpURLConnection conn = null;
        String request = url;
        int maxTimeout = 15000;
        if (maxTimeout < timeout || timeout == 0) {
            timeout = maxTimeout;
        }
        try {
            conn = (HttpURLConnection) (new URL(request)).openConnection();
            conn.setConnectTimeout(timeout);
            conn.setReadTimeout(timeout);
            conn.setDoInput(true);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-type", "text/plain;charset=UTF-8");
            conn.setRequestMethod("POST");
            conn.connect();
            OutputStream outputStream = conn.getOutputStream();
            if (data != null) {
                outputStream.write(data);
            }
            outputStream.flush();
            outputStream.close();

            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                String responseStr = IOUtil.toString(conn.getInputStream());
                LoggerService.debug("http call successed, url {}, response {}", request, responseStr);
                return responseStr;
            } else {
                LoggerService.logError("http call failed, url=" + request + ", code=" + responseCode);
            }

        } catch (Exception e) {
            LoggerService.logError("http call failed, url=" + request, e);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
        return null;
    }
    
    private static String call(String url, Map<Object, Object> uriParamMap) {
        StringBuilder uriBuilder = new StringBuilder();
        uriBuilder.append(url);
        uriBuilder.append("?");
        for (Entry entry : uriParamMap.entrySet()) {
            uriBuilder.append(String.valueOf(entry.getKey()));
            uriBuilder.append("=");
            uriBuilder.append(String.valueOf(entry.getValue()));
            uriBuilder.append("&");
        }
        return callWithTimeout(uriBuilder.toString(), null, 15000);
    }    

    public static Map callOrder(String mobile, int amount, String channelTransId, String inputReturnUrl) {
        Map params = new HashMap();
        
        params.put("mobile", mobile);
        params.put("amount", new Integer(amount).toString());
        params.put("channel_trans_id", channelTransId);

        String returnUrl = StringUtils.isEmpty(inputReturnUrl)?"http://" + server_url + "/activity_node/uq_callback":inputReturnUrl;
        params.put("returnUrl", returnUrl);
        
        
        params.put("resource", uq_resource_value);
        params.put("payTime", System.currentTimeMillis());
        String sign = getOrderSign(params, uq_request_key);
        params.put("sign", sign);
        params.put("orderSource", "1");

        String url = uq_request_prefix + order_uri_suffix;
        String result = call(url,params);
        if (result == null) {
            throw new GameError(ErrorConstants.error_need_login, "url:" + url + " no response :" + JsonUtils.toString(params));
        }

        Map retMap = JsonUtils.fromStringToMap(result);
        if (retMap == null) {
            throw new GameError(ErrorConstants.error_need_login, "url:" + url + " error response :" + result + ",params:" + JsonUtils.toString(params));
        }

        if (retMap.containsKey("success") && Boolean.parseBoolean(String.valueOf(retMap.get("success")))) {
            LoggerService.debug("uq call url response=" + JsonUtils.toString(retMap));
            return retMap;
        } else {
            throw new GameError(ErrorConstants.error_need_login, "url:" + url + " error response :" + result + ",params:" + JsonUtils.toString(params));
        }        
    }
    
    public static String callGetMobile(String channelUserId, String taiqiToken) {
        Map params = new HashMap();
        params.put("userId", channelUserId);
        params.put("token", taiqiToken);
        params.put("channelId", uq_channel_id);
        params.put("cpId", taiqi_cpid);
        params.put("appId", taiqi_appid);
        String url = uq_request_prefix + get_mobile_suffix;
        String result = call(url, params);
        if (result == null) {
            throw new GameError(ErrorConstants.error_need_login, "url:" + url + " no response :" + JsonUtils.toString(params));
        }

        Map retMap = JsonUtils.fromStringToMap(result);
        if (retMap == null) {
            throw new GameError(ErrorConstants.error_need_login, "url:" + url + " error response :" + result + ",params:" + JsonUtils.toString(params));
        }

        if (retMap.containsKey("success")) {
            boolean success = Boolean.parseBoolean(String.valueOf(retMap.get("success")));
            if (success) {
                String mobile = retMap.get("mobile").toString();
                return mobile;
            } else {
                return null;
            }
        } else {
            throw new GameError(ErrorConstants.error_need_login, "url:" + url + " error response :" + result + ",params:" + JsonUtils.toString(params));
        }
    }
    
    public static Map queryOrder(String mobile, String channelTransId) {
        Map params = new HashMap();
        params.put("resource", uq_resource_value);
        params.put("mobile", mobile);
        params.put("channel_trans_id", channelTransId);
        String url = uq_request_prefix + query_uri_suffix;
        String sign = MD5.Encoder(channelTransId + mobile + uq_resource_value + uq_request_key);
        params.put("sign", sign);
 
        String result = call(url, params);
        if (result == null) {
            throw new GameError(ErrorConstants.error_need_login, "url:" + url + " no response :" + JsonUtils.toString(params));
        }
        Map retMap = JsonUtils.fromStringToMap(result);
        if (retMap == null) {
            throw new GameError(ErrorConstants.error_need_login, "url:" + url + " error response :" + result + ",params:" + JsonUtils.toString(params));
        }
        return retMap;
    }
}
