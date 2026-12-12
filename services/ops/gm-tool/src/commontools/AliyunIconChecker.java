package commontools;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.util.EntityUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.green.model.v20180509.ImageSyncScanRequest;
import com.aliyuncs.http.FormatType;
import com.aliyuncs.http.MethodType;
import com.aliyuncs.http.ProtocolType;
import com.aliyuncs.profile.DefaultProfile;
import com.aliyuncs.profile.IClientProfile;
import com.camelgames.slg.gmtools.Constants;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.LoggerService;

public class AliyunIconChecker {
    private String HMAC_SHA1_ALGORITHM = "HmacSHA1";
    private String AccessKeyId = "REDACTED_ALIYUN_ACCESS_KEY_ID";
    private String AccessKeySecret = "REDACTED_ALIYUN_ACCESS_KEY_SECRET";
    private String check_uri = "/green/image/scan";
    private String check_host = "http://green.cn-shanghai.aliyuncs.com/green/image/scan";
    private AliyunIconChecker instance;

    public AliyunIconChecker getInstance() {
        if (instance == null) {
            instance = new AliyunIconChecker();
            instance.AccessKeyId = Constants.getSystemConfigStringValue("aliyun_access_key_id");
            instance.AccessKeySecret = Constants.getSystemConfigStringValue("aliyun_access_key_secret");
            instance.check_uri = Constants.getSystemConfigStringValue("aliyun_image_check_uri");
            instance.check_host = Constants.getSystemConfigStringValue("aliyun_image_check_host");
        }

        return instance;
    }

    public AliyunIconChecker() {
    }

    @SuppressWarnings("deprecation")
    public boolean appChecker(List<ImageScan> imageList) {
        try {
            IClientProfile profile = DefaultProfile.getProfile("cn-shanghai", AccessKeyId, AccessKeySecret);
            DefaultProfile.addEndpoint("cn-shanghai", "cn-shanghai", "Green", "green.cn-shanghai.aliyuncs.com");
            IAcsClient client = new DefaultAcsClient(profile);
            ImageSyncScanRequest imageSyncScanRequest = new ImageSyncScanRequest();
            // 指定api返回格式
            imageSyncScanRequest.setAcceptFormat(FormatType.JSON);
            // 指定请求方法
            imageSyncScanRequest.setMethod(MethodType.POST);
            imageSyncScanRequest.setEncoding("utf-8");
            // 支持http和https
            imageSyncScanRequest.setProtocol(ProtocolType.HTTP);
            JSONObject httpBody = new JSONObject();
            /**
             * 设置要检测的场景, 计费是按照该处传递的场景进行
             * 一次请求中可以同时检测多张图片，每张图片可以同时检测多个风险场景，计费按照场景计算
             * 例如：检测2张图片，场景传递porn,terrorism，计费会按照2张图片鉴黄，2张图片暴恐检测计算 porn:
             * porn表示色情场景检测
             */
            httpBody.put("scenes", Arrays.asList("porn"));
            /**
             * 设置待检测图片， 一张图片一个task， 多张图片同时检测时，处理的时间由最后一个处理完的图片决定。
             * 通常情况下批量检测的平均rt比单张检测的要长, 一次批量提交的图片数越多，rt被拉长的概率越高 这里以单张图片检测作为示例,
             * 如果是批量图片检测，请自行构建多个task
             */

            List<JSONObject> tasks = new ArrayList<JSONObject>();
            for (int i = 0; i < imageList.size(); i++) {
                JSONObject task = new JSONObject();
                task.put("dataId", imageList.get(i).imageName);
                // 设置图片链接
                task.put("url", imageList.get(i).getImageUrl());
                task.put("time", new Date());
                tasks.add(task);
            }

            httpBody.put("tasks", tasks);
            imageSyncScanRequest.setHttpContent(org.apache.commons.codec.binary.StringUtils.getBytesUtf8(httpBody.toJSONString()), "UTF-8", FormatType.JSON);
            /**
             * 请设置超时时间, 服务端全链路处理超时时间为10秒，请做相应设置 如果您设置的ReadTimeout
             * 小于服务端处理的时间，程序中会获得一个read timeout 异常
             */
            imageSyncScanRequest.setConnectTimeout(3000);
            imageSyncScanRequest.setReadTimeout(10000);
            com.aliyuncs.http.HttpResponse httpResponse = null;

            httpResponse = client.doAction(imageSyncScanRequest);
            if (httpResponse.isSuccess()) {
                JSONObject scrResponse = JSON.parseObject(org.apache.commons.codec.binary.StringUtils.newStringUtf8(httpResponse.getHttpContent()));
                LoggerService.debug("aliyun check image result code:" + " result:" + scrResponse);
                System.out.println("aliyun check image result code:" + " result:" + scrResponse);
                int requestCode = scrResponse.getIntValue("code");
                // 每一张图片的检测结果
                JSONArray taskResults = scrResponse.getJSONArray("data");
                if (200 == requestCode) {
                    for (Object taskResult : taskResults) {
                        String dataId = ((JSONObject) taskResult).getString("dataId");
                        for (ImageScan scan : imageList) {
                            if (StringUtils.equals(scan.id, dataId)) {
                                scan.fromResultMap((Map) taskResult);
                            }
                        }
                    }
                    return true;
                } else {
                    LoggerService.error("query for aliyun image checker error. request result code ={}", requestCode);

                }
            } else {
                LoggerService.error("query for aliyun image checker error. response is={}", httpResponse.isSuccess());
            }

        } catch (Exception e) {
            LoggerService.error("query for aliyun image checker error.", e);
        }
        return false;

    }

    @SuppressWarnings("deprecation")
    public boolean httpCheckImage(List<ImageScan> imageList) {
        String body = getPostBody(imageList);
        String Md5Body = new String(MD5Encoder(body));
        String jsonStr = null;
        try {
            String query = check_host + "/green/image/scan";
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
            buffer.append(check_uri);// .append("?").append("clientInfo=").append(URLEncoder.encode(JsonUtils.toString(clientInfo)));
            String signature = genHMAC(buffer.toString(), AccessKeySecret);

            httpPost.setHeader("Authorization", "acs" + " " + AccessKeyId + ":" + signature);

            StringEntity entity = new StringEntity(body);
            entity.setContentEncoding("UTF-8");
            httpPost.setEntity(entity);
            HttpResponse response = httpClient.execute(httpPost);
            int responseCode = response.getStatusLine().getStatusCode();

            if (responseCode == 200) {
                jsonStr = new String(EntityUtils.toByteArray(response.getEntity()));
                LoggerService.debug("aliyun check image result code:" + responseCode + " result:" + jsonStr);
                System.out.println("aliyun check image result code:" + responseCode + " result:" + jsonStr);
                Map map = JsonUtils.fromStringToMap(jsonStr);
                int requestStatusCode = (Integer) map.get("code");
                if (requestStatusCode == 200) {
                    List<Map> data = (List<Map>) map.get("data");
                    for (Map m : data) {
                        String dataId = (String) m.get("dataId");
                        for (ImageScan scan : imageList) {
                            if (StringUtils.equals(scan.id, dataId)) {
                                scan.fromResultMap(m);
                            }
                        }
                    }
                    return true;
                } else {
                    LoggerService.error("aliyun check image error code:" + responseCode + " message:" + JsonUtils.toString(map));
                }

            } else {
                String names = "";
                for (ImageScan scan : imageList) {
                    names = names + scan.imageName + " ";
                }
                LoggerService.error("aliyun check image error code:" + responseCode + " image=" + names + " result=" + jsonStr);

            }

        } catch (Exception e) {
            LoggerService.error("query for aliyun image checker error. http response=" + jsonStr, e);
        }
        return false;

    }

    private String getPostBody(List<ImageScan> imageList) {
        Map imageData = new HashMap();
        List<String> scenes = new ArrayList<String>();
        scenes.add("porn");
        scenes.add("terrorism");

        List<Map> tasks = new ArrayList<Map>();
        for (ImageScan image : imageList) {
            Map idata = new HashMap();
            idata.put("dataId", image.id);
            idata.put("url", image.getImageUrl());
            tasks.add(idata);

        }

        imageData.put("scenes", scenes);
        imageData.put("tasks", tasks);
        String jsStr = JsonUtils.toString(imageData);
        System.out.println(jsStr);
        return jsStr;

    }

    private String genHMAC(String data, String key) {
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
            // return getFormattedText(digest);
        } catch (Exception e) {

        }
        return null;
    }

    public static class ImageScan {
        public String id;
        public String imageName;
        public int resultCode;
        public String imageHost;
        public ImageScanStatus pornCheck;
        public ImageScanStatus terrorismCheck;

        public ImageScan() {
        }

        public ImageScan(String id, String imageName, String imageHost) {
            this.id = id;
            this.imageHost = imageHost;
            this.imageName = imageName;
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

                    status.rate = new BigDecimal(r.get("rate").toString()).doubleValue();
                    status.scene = (String) r.get("scene");
                    status.suggestion = (String) r.get("suggestion");
                    if (StringUtils.equals("porn", status.scene)) {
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

        public boolean isPass() {
            return StringUtils.equals(suggestion, "pass");
        }

        public boolean isBlock() {
            return StringUtils.equals(suggestion, "block");
        }

        public boolean isReview() {
            return StringUtils.equals(suggestion, "review");

        }
    }

    public static void testFile() {
        BufferedReader breader = null;
        BufferedWriter successOut = null;
        BufferedWriter checkOut = null;
        BufferedWriter bloclOut = null;
        BufferedWriter errorOut = null;
        try {
            File f = new File("wao-image-id.txt");
            breader = new BufferedReader(new FileReader(f));
            List<ImageScan> checkImages = new ArrayList<ImageScan>();
            successOut = new BufferedWriter(new OutputStreamWriter(new FileOutputStream("success_images.txt")));
            checkOut = new BufferedWriter(new OutputStreamWriter(new FileOutputStream("check_images.txt")));
            bloclOut = new BufferedWriter(new OutputStreamWriter(new FileOutputStream("block_images.txt")));
            errorOut = new BufferedWriter(new OutputStreamWriter(new FileOutputStream("eror_images.txt")));
            int count = 0;
            while (breader.ready()) {
                count++;
                String line = breader.readLine();
                checkImages.add(new ImageScan(line, line + ".jpg", "https://superking-usericon.s3-ap-northeast-1.amazonaws.com"));
                if (checkImages.size() == 50) {
                    checkAndWrite(checkImages, breader, successOut, checkOut, bloclOut, errorOut);
                    checkImages.clear();
                }
                LoggerService.debug("checker image {}", count);
                System.out.println("check count " + count);

            }
            // checkAndWrite(checkImages, breader,successOut,checkOut,bloclOut);

        } catch (Exception e) {
            LoggerService.error("aliyun checkImage  error: ", e);
        } finally {
            try {
                breader.close();

            } catch (Exception e) {

            }

            try {

                successOut.close();

            } catch (Exception e) {

            }
            try {

                checkOut.close();

            } catch (Exception e) {

            }
            try {

                bloclOut.close();
            } catch (Exception e) {

            }
        }

    }

    private static void checkAndWrite(List<ImageScan> checkImages, BufferedReader breader, BufferedWriter successOut, BufferedWriter checkOut, BufferedWriter bloclOut, BufferedWriter errorOut)
            throws IOException {

        boolean flag = new AliyunIconChecker().httpCheckImage(checkImages);
        for (int i = 0; i < 3 && !flag; i++) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
            flag = new AliyunIconChecker().httpCheckImage(checkImages);

        }
        for (ImageScan scan : checkImages) {

            if (scan.resultCode == 529) {
                errorOut.write(scan.imageName.replaceAll(".jpg", ""));
                errorOut.write("\r\n");
            } else if (scan.resultCode != 200) {
                errorOut.write(scan.imageName.replaceAll(".jpg", ""));
                errorOut.write("\r\n");

            } else {
                if (scan.pornCheck.isPass() && scan.terrorismCheck.isPass()) {
                    successOut.write(scan.imageName.replaceAll(".jpg", ""));
                    successOut.write("\r\n");
                } else if (scan.pornCheck.isBlock() || scan.terrorismCheck.isBlock()) {
                    bloclOut.write(scan.imageName.replaceAll(".jpg", ""));
                    bloclOut.write("\r\n");

                } else if (scan.pornCheck.isReview() || scan.terrorismCheck.isReview()) {
                    checkOut.write(scan.imageName.replaceAll(".jpg", ""));
                    checkOut.write("\r\n");
                }
            }
            checkOut.flush();
            successOut.flush();
            checkOut.flush();
            errorOut.flush();
        }
    }

    public static void main(String[] args) {
        new LoggerService();
        testFile();

        // List<ImageScan> checkImages = new ArrayList<ImageScan>();
        // ImageScan imagescan = new ImageScan();
        // imagescan.imageHost = imageHost;
        // imagescan.imageName = "54fbb2fb43166d22ca0c87944a2309f79052d2b3.jpg";
        // checkImages.add(imagescan);
        // checkImage(checkImages);
        //
        // System.out.println("aaa");
    }
}
