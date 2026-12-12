import com.alibaba.fastjson.JSONObject;
import com.camelgames.doomsdayserver.utils.ExcelUtil;
import com.google.common.collect.Maps;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CountDownLatch;

public class HMSTransferCompany {
    private static final String clientId = "103102923";
    private static final String clientSecret = "5e67ef6e062e759848d28a126a7c2a3c048206d7450bd3b16d893592249f2250";

    private static void convert(final String accessToken) throws Exception {
        InputStream in = new FileInputStream(new File("aoz_sso_user_bind_channel.xlsx"));
        List<Map<String,Object>> datas = ExcelUtil.readeExcelData(in, 0, 0,1);
        Map<Integer, Map<Long, String>> oldUnionIds = Maps.newHashMap();
        for (int i = 0; i < datas.size(); i++) {
            Map<String, Object> data = datas.get(i);
            long userId = ((Number) data.get("user_id")).longValue();
            String oldUnionId = data.get("ch_uid").toString();
            int idx = i % 10;
            Map<Long, String> unions = oldUnionIds.computeIfAbsent(idx, u -> Maps.newHashMap());
            unions.put(userId, oldUnionId);
        }
        final CountDownLatch cdl = new CountDownLatch(oldUnionIds.size());
        Map<Integer, Map<Long, String>> newUnionIds = Maps.newConcurrentMap();
        Map<Integer, Map<Long, String>> failedIds = Maps.newConcurrentMap();
        for (final Entry<Integer, Map<Long, String>> ent : oldUnionIds.entrySet()) {
            Map<Long, String> unions = Maps.newHashMap();
            newUnionIds.put(ent.getKey(), unions);
            Map<Long, String> fids = Maps.newHashMap();
            failedIds.put(ent.getKey(), fids);
            Thread thread = new Thread(new Runnable() {
                @Override
                public void run() {
                    getNewUnionIds(accessToken, ent.getValue(), unions, fids);
                    cdl.countDown();
                }
            });
            thread.setName("CD_thread_" + ent.getKey());
            thread.start();
        }
        cdl.await();

        System.out.println("start to write file");
        PrintWriter out = new PrintWriter(Files.newBufferedWriter(Paths.get("newUnionIds.txt")));
        for (Map<Long, String> unions : newUnionIds.values()) {
            for (long userId : unions.keySet()) {
                String uid = unions.get(userId);
                String sth = "update user_bind_channel set ch_uid = '" + uid + "' where user_id=" + userId + " and channel='hms';";
                out.println(sth);
            }
        }
        out.close();
        Map<Long, String> fails = Maps.newHashMap();
        for (Map<Long, String> f : failedIds.values()) {
            fails.putAll(f);
        }
        System.out.println("fail count:" + fails.size());
        String fs = fails.toString();
        OutputStream os = new FileOutputStream(new File("failIds.txt"));
        os.write(fs.getBytes(), 0, fs.length());
        os.close();
    }

    public static void main(String[] args) throws Exception {
        // 第一步:获取应用级AccessToken
//         String accessToken = getAppAccessToken();
        String accessToken = "DAEBAKKqQny8smIfi1p9Tq0wmY0izQRee5UovQZ1suUWHJ0eZoi7koUCYOfbjgmFzoIRVI2IVxI1Qud+4dybE3/A0s8kBnMmO1+1cw==";
        System.out.println(accessToken);

        // 第二步:通过accessToken, oldUnionId 拿到 newUnionId
//        String oldUnionId = "MDEAbSSvvdRdkYC8iaBDMORywR3JNvmIqSOy6CeyeicogY5w";
//        String newUnionId = getNewUnionId(accessToken, oldUnionId);
//        System.out.println(newUnionId.replace("\"", ""));
        long time = System.currentTimeMillis();
        convert(accessToken);
        System.out.println("用时：" + (System.currentTimeMillis() - time) + "ms");
    }

    private static void getNewUnionIds(String accessToken, Map<Long, String> oldUnionIds, Map<Long, String> newUnionIds, Map<Long, String> fids) {
        System.out.println("getNewUnionIds " + Thread.currentThread().getName() + " start oldUnionIds:" + oldUnionIds.size() + " newUnionIds:"+newUnionIds.size() + " fids:" + fids.size());
        for (long userId : oldUnionIds.keySet()) {
            System.out.println("getNewUnionIds " + Thread.currentThread().getName() + " userId:" + userId);
            String oldUid = oldUnionIds.get(userId);
            try {
                String newUnionId = getNewUnionId(accessToken, oldUid);
                System.out.println(newUnionId);
                if (newUnionId.contains("error")) {
                    fids.put(userId, oldUid);
                } else {
                    newUnionIds.put(userId, newUnionId.replace("\"", ""));
                }
            } catch (Exception e) {
                System.out.println(e.getMessage());
                fids.put(userId, oldUid);
            }
        }
        System.out.println("getNewUnionIds " + Thread.currentThread().getName() + " end oldUnionIds:" + oldUnionIds.size() + " newUnionIds:"+newUnionIds.size() + " fids:" + fids.size());
    }

    /**
     * 第一步:获取应用级AccessToken.
     *
     * https://developer.huawei.com/consumer/cn/doc/development/HMSCore-References/obtain-application-level-at-0000001051066052
     *
     * 最佳实践：不要在每次调用服务端接口之前都重新申请应用AT，频繁的申请可能触发服务拒绝，导致在一定时间内无法申请新的应用AT。
     *
     * 每个申请的AT均有一个有效期返回，在有效期内该AT可以反复使用。
     *
     * 建议在访问服务端接口并且返回的http结果码为401时，才重新申请应用AT。
     */
    public static String getAppAccessToken() throws Exception {
        String url = "https://oauth-login.cloud.huawei.com/oauth2/v3/token";

        String grant_type = "client_credentials";
        String msgBody = MessageFormat.format("grant_type={0}&client_secret={1}&client_id={2}", grant_type, URLEncoder.encode(clientSecret, "UTF-8"), clientId);
        String response = httpPost(url, "application/x-www-form-urlencoded; charset=UTF-8", msgBody, 5000, 5000, null);
        JSONObject obj = JSONObject.parseObject(response);
        return obj.getString("access_token");
    }

    private static String httpPost(String httpUrl, String contentType, String data, int connectTimeout, int readTimeout, Map<String, String> headers) throws IOException {
        OutputStream output = null;
        InputStream in = null;
        HttpURLConnection urlConnection = null;
        BufferedReader bufferedReader = null;
        InputStreamReader inputStreamReader = null;
        try {
            URL url = new URL(httpUrl);
            urlConnection = (HttpURLConnection) url.openConnection();
            urlConnection.setRequestMethod("POST");
            urlConnection.setDoOutput(true);
            urlConnection.setDoInput(true);
            urlConnection.setRequestProperty("Content-Type", contentType);
            if (headers != null) {
                for (String key : headers.keySet()) {
                    urlConnection.setRequestProperty(key, headers.get(key));
                }
            }
            urlConnection.setConnectTimeout(connectTimeout);
            urlConnection.setReadTimeout(readTimeout);
            urlConnection.connect();
            // 发送数据
            output = urlConnection.getOutputStream();
            output.write(data.getBytes("UTF-8"));
            output.flush();
            // 读取响应
            if (urlConnection.getResponseCode() < 400) {
                in = urlConnection.getInputStream();
            } else {
                in = urlConnection.getErrorStream();
            }
            inputStreamReader = new InputStreamReader(in, "UTF-8");
            bufferedReader = new BufferedReader(inputStreamReader);
            StringBuilder strBuf = new StringBuilder();
            String str;
            while ((str = bufferedReader.readLine()) != null) {
                strBuf.append(str);
            }
            return strBuf.toString();
        } finally {
            if (bufferedReader != null) {
                bufferedReader.close();
            }
            if (inputStreamReader != null) {
                inputStreamReader.close();
            }
            if (in != null) {
                in.close();
            }
            if (urlConnection != null) {
                urlConnection.disconnect();
            }
        }
    }

    /**
     * 第二步:通过accessToken, oldUnionId 拿到 newUnionId
     */
    public static String getNewUnionId(String accessToken, String oldUnionId) throws Exception {
        String url = "https://oauth-api.cloud.huawei.com/rest.php";

        Map<String, String> postParameters = Maps.newHashMap();
        postParameters.put("nsp_svc", "huawei.oauth2.app.getNewUnionID");
        postParameters.put("access_token", accessToken);
        postParameters.put("appId", clientId);
        postParameters.put("unionId", oldUnionId);

        return postMap(url, postParameters);
    }

    private static String postMap(String api_url, Map<String, String> postParameters) {
        try {
            HttpClient client = new DefaultHttpClient();
            HttpPost httpPost = new HttpPost(api_url);
            httpPost.addHeader("Content-Type", "application/x-www-form-urlencoded");
            List<NameValuePair> list = new ArrayList<NameValuePair>();
            Iterator<Entry<String, String>> iterator = postParameters.entrySet().iterator();
            while (iterator.hasNext()) {
                Entry<String, String> elem = (Entry<String, String>) iterator.next();
                list.add(new BasicNameValuePair(elem.getKey(), elem.getValue()));
            }
            if (list.size() > 0) {
                UrlEncodedFormEntity entity = new UrlEncodedFormEntity(list, "utf-8");
                httpPost.setEntity(entity);
            }
            HttpResponse response = client.execute(httpPost);
            return EntityUtils.toString(response.getEntity(), "utf-8");
        } catch (Throwable e) {

        }
        return "";
    }
}
