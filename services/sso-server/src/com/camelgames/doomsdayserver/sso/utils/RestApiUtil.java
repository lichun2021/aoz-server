package com.camelgames.doomsdayserver.sso.utils;

import com.camelgames.doomsdayserver.sso.service.LoggerService;
import com.camelgames.tools.JsonUtils;
import com.google.common.base.Joiner;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.net.URLEncoder;
import java.util.Map;

public class RestApiUtil {

    // 发http-get请求
    public static String send(String url, Map<String, String> params) throws Exception {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        url = url + "?" + toUrlParams(params);
        LoggerService.debug("GET URL {}", url);
        CloseableHttpResponse response = httpClient.execute(new HttpGet(url));
        HttpEntity entity = response.getEntity();
        if (entity != null) {
            String content = EntityUtils.toString(entity, "UTF-8");
            return content;
        }
        return "";
    }

    // map参数转成url参数的格式
    public static String toUrlParams(Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return "";
        }
        Map<String, String> tmpParams = Maps.newHashMap();
        try {
            for (Map.Entry<String, String> param : params.entrySet()) {
                if (StringUtils.isBlank(param.getKey())) {
                    continue;
                }
                tmpParams.put(param.getKey(), URLEncoder.encode(param.getValue(), "utf-8"));
            }
        } catch (Exception e) {
            LoggerService.error("map to url-params error." + JsonUtils.toString(params), e);
        }
        return Joiner.on("&").useForNull("").withKeyValueSeparator("=").join(tmpParams);
    }
}
