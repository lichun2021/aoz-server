package com.camelgames.doomsdayserver.service.aliyunimg;

import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base64;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.util.EntityUtils;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.JsonUtils;
import com.google.common.base.Strings;

public class HttpSenderImageCheck {

    private static final String HMAC_SHA1_ALGORITHM = "HmacSHA1";
  ////  private static final String AccessKeyId = "REDACTED_ALIYUN_ACCESS_KEY_ID";
 //   private static final String AccessKeySecret = "REDACTED_ALIYUN_ACCESS_KEY_SECRET";
    private static final String uri = "/green/image/scan";
    private static final String host = "http://green.cn-shanghai.aliyuncs.com";

    public static void main(String[] args) {
        checkImage("http://d34x6rjlaea5pb.cloudfront.net", "610633.jpg");
        checkImage("https://gss1.bdstatic.com/-vo3dSag_xI4khGkpoWK1HF6hhy/baike/pic/item", "54fbb2fb43166d22ca0c87944a2309f79052d2b3.jpg");
        checkImage("http://www.wzrynyx.cn/wp-content/uploads/2018/06", "20180620112228_89155.jpg");
    }

    public static int checkImage(String imageHost, String imageName) {
        if (Strings.isNullOrEmpty(imageHost)) {
            return 0;
        }
        int pornPass = 0;
        int terrorsimPass = 0;

        String body = getPostBody(imageHost, imageName);
        String Md5Body = new String(MD5Encoder(body));
        try {
            String query = host + "/green/image/scan";
            HttpPost httpPost = new HttpPost(query);
            HttpClient httpClient = new DefaultHttpClient();
            httpPost.setHeader("Accept", "application/json"); // 当前请求body的数据类型，目前只支持JSON：application/json
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("Content-MD5", Md5Body);// 根据请求body计算所得，算法如下：对body做md5（返回二进制格式），然后做base64编码。
            httpPost.setHeader("Date", new Date().toGMTString()); // GMT日期格式，例如：Tue,
                                                                  // 17 Jan 2017
                                                                  // 10:16:36
                                                                  // GMT
            httpPost.setHeader("x-acs-version", "2018-05-09");// 内容安全接口版本，当前版本为：2018-05-09
            httpPost.setHeader("x-acs-signature-nonce", UUID.randomUUID().toString());// 随机字符串，用来避免回放攻击。
            httpPost.setHeader("x-acs-signature-version", "1.0"); // 签名版本，目前取值：1.0
            httpPost.setHeader("x-acs-signature-method", "HMAC-SHA1"); // 签名方法，目前只支持：HMAC-SHA1
            // httpPost.setHeader("Authorization", ""); //取值格式为："acs" + " " +
            // AccessKeyId + ":" + signature

            StringBuffer buffer = new StringBuffer();

            buffer.append("POST").append("\n");
            buffer.append(httpPost.getFirstHeader("Accept").getValue()).append("\n");
            buffer.append(httpPost.getFirstHeader("Content-MD5").getValue()).append("\n");
            buffer.append(httpPost.getFirstHeader("Content-Type").getValue()).append("\n");
            buffer.append(httpPost.getFirstHeader("Date").getValue()).append("\n");
            buffer.append("x-acs-signature-method:").append(httpPost.getFirstHeader("x-acs-signature-method").getValue()).append("\n");
            buffer.append("x-acs-signature-nonce:").append(httpPost.getFirstHeader("x-acs-signature-nonce").getValue()).append("\n");
            buffer.append("x-acs-signature-version:").append(httpPost.getFirstHeader("x-acs-signature-version").getValue()).append("\n");
            buffer.append("x-acs-version:").append(httpPost.getFirstHeader("x-acs-version").getValue()).append("\n");
            buffer.append(uri);// .append("?").append("clientInfo=").append(URLEncoder.encode(JsonUtils.toString(clientInfo)));
            String signature = genHMAC(buffer.toString(), ConstantConfig.AliyunAccessKeySecret);

            httpPost.setHeader("Authorization", "acs" + " " + ConstantConfig.AliyunAccessKeyId + ":" + signature);

            StringEntity entity = new StringEntity(body);
            entity.setContentEncoding("UTF-8");
            // entity.setContentType("application/json");
            httpPost.setEntity(entity);
            HttpResponse response = httpClient.execute(httpPost);

            int code = response.getStatusLine().getStatusCode();
            String jsonStr = null;
            try {
                byte[] content = EntityUtils.toByteArray(response.getEntity());
                jsonStr = new String(content);
            } catch (Exception e) {
                LoggerService.error("aliyun check image error code:" + code + " image=" + imageName);
            }
            LoggerService.debug("=====" + jsonStr);
            if (code == 200) {
                Map map = JsonUtils.fromStringToMap(jsonStr);
                if (map.containsKey("code") && (Integer) map.get("code") == 200) {
                    List<Map> data = (List<Map>) map.get("data");
                    for (Map m1 : data) {
                        List<Map> resultList = (List<Map>) m1.get("results");
                        for (Map m2 : resultList) {
                            String sceneName = (String) m2.get("scene");
                            String suggestion = (String) m2.get("suggestion");
                            if (sceneName.equalsIgnoreCase("porn") && suggestion.equalsIgnoreCase("pass")) {
                                pornPass += 1;
                            }
                            if (sceneName.equalsIgnoreCase("terrorism") && suggestion.equalsIgnoreCase("pass")) {
                                terrorsimPass += 1;
                            }
                        }
                    }
                } else {
                    LoggerService.error("aliyun check image error code:" + code + " image=" + imageName);
                }
            } else {
                LoggerService.error("aliyun check image error code:" + code + " image=" + imageName);
            }
            try {
                response.getEntity().getContent().close();
            } catch (Exception e) {
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return pornPass + terrorsimPass * 2;
    }

    private static String getPostBody(String imageHost, String imageName) {
        ImageScan imagescan = new ImageScan();
        imagescan.imageHost = imageHost;
        imagescan.imageName = imageName;

        Map imageData = new HashMap();
        List<String> scenes = new ArrayList<String>();
        scenes.add("porn");
        scenes.add("terrorism");

        List<Map> tasks = new ArrayList<Map>();
        Map idata = new HashMap();
        idata.put("dataId", imagescan.imageName);
        idata.put("url", imagescan.getImageUrl());
        tasks.add(idata);

        imageData.put("scenes", scenes);
        imageData.put("tasks", tasks);
        return JsonUtils.toString(imageData);
    }

    private static String genHMAC(String data, String key) {
        byte[] result = null;
        try {
            // 根据给定的字节数组构造一个密钥,第二参数指定一个密钥算法的名称
            SecretKeySpec signinKey = new SecretKeySpec(key.getBytes(), HMAC_SHA1_ALGORITHM);
            // 生成一个指定 Mac 算法 的 Mac 对象
            Mac mac = Mac.getInstance(HMAC_SHA1_ALGORITHM);
            // 用给定密钥初始化 Mac 对象
            mac.init(signinKey);
            // 完成 Mac 操作
            byte[] rawHmac = mac.doFinal(data.getBytes());
            return new String(Base64.encodeBase64(rawHmac));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    static public String MD5Encoder(String str) {
        try {
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            md5.update(str.getBytes());
            final byte[] digest = md5.digest();
            return new String(Base64.encodeBase64(digest));
        } catch (Exception e) {

        }
        return null;
    }

    public static class ImageScan {

        public String imageName;
        public int resultCode;
        public String imageHost;
        public ImageScanStatus pornCheck;
        public ImageScanStatus terrorismCheck;

        public ImageScan() {

        }

        public String getImageUrl() {
            return imageHost + "/" + imageName;
        }

        public void fromResultMap(Map map) {
            this.imageName = (String) map.get("dataId");
            this.resultCode = (Integer) map.get("code");
            if (resultCode == 200) {
                List<Map> result = (List<Map>) map.get("results");
                for (Map r : result) {
                    ImageScanStatus status = new ImageScanStatus();
                    status.label = (String) r.get("label");
                    status.rate = (Double) r.get("rate");
                    status.scene = (String) r.get("scene");
                    status.suggestion = (String) r.get("suggestion");
                    if ("porn".equalsIgnoreCase(status.scene)) {
                        pornCheck = status;
                    } else {
                        terrorismCheck = status;
                    }
                }
            }
        }
    }

    public static class ImageScanStatus {
        public String label;
        public double rate;
        public String scene;// porn,terrorism
        public String suggestion;// pass,block
    }

}
