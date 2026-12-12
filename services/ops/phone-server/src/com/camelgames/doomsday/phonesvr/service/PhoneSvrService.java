package com.camelgames.doomsday.phonesvr.service;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsday.phonesvr.bean.Phone;
import com.camelgames.doomsday.phonesvr.bean.DouyinUser;
import com.camelgames.doomsday.phonesvr.bean.Verified_code_log;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.MD5;
import com.camelgames.tools.Time;
import org.apache.commons.io.IOUtil;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PhoneSvrService {

    public static PhoneSvrService instance;

    public PhoneSvrService() {
        instance = this;
    }

    private JdbcDBTool dbTool;

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public void createPhone(Phone phone) {
        this.getDbTool().save(phone);
    }

    public void updatePhone(Phone phone) {
        this.getDbTool().update(phone);
    }

    public Phone findPhoneByPhoneNumber(String phone) {
        List<Phone> list = this.getDbTool().queryList("select * from " + Phone.EntryTableName + " where phone='" + phone + "'", Phone.class, new Object[] {});
        return list.isEmpty() ? null : list.get(0);
    }

    public Phone findPhoneByChannelUserId(String channelUserId) {
        List<Phone> list = this.getDbTool().queryList("select * from " + Phone.EntryTableName + " where channel_user_id='" + channelUserId + "'", Phone.class, new Object[] {});
        return list.isEmpty() ? null : list.get(0);
    }

    public void createVerified_code_log(Verified_code_log log) {
        this.getDbTool().save(log);
    }

    public static void main(String[] args) {
        PhoneSvrService s = new PhoneSvrService();
        s.getDouyinMobile("rQAmQsQXCYYvwXLAuD4m097VMzIAcoQ7YsyOP0e9l04yYCl5G2A92xuS2M2b964TzE9vE4Yt" +
                "l4ExLKl147LhEOlecC4wctZZkQ2IiI\\/ZyKiHTUbJPGvXMb3HTH8QRtRUYLMWBEU8fpPQrr1bJvMlDLfjCtjnCb1E0yehPGQhJeEGlit" +
                "s4QItC9YkDWH770RsNQuWTAn\\/iF\\/ADNGTAADhY MsiHqKAE6u0BMC9d\\/hLbn7XgMf1NqJH5HBqkLLztbNgy6YBzzGLeOkBRK4H8w==");
    }

    public String getDouyinMobile(String token) {
        String remoteUrl = "https://cgp.snssdk.com/";
        String rest = "open/api/v1/user/query";

        String appId = "15006";
        String packageName = "com.yungame.aoz.tt";
        String secret = "3bae0b9d4ac8d9d5d6773f8b6f601c87";
        long time = Time.nowLong();

        String params = "app_id=" + appId + "&package_name=" + packageName + "&timestamp=" + time + "&token=" + token + "&secret=" + secret;
        String sign = MD5.Encoder(params);

        Map<String, Object> data = new HashMap<>();
        data.put("app_id", appId);
        data.put("package_name", packageName);
        data.put("token", token);
        data.put("timestamp", time);
        data.put("sign", sign);
        String json = JSON.toJSONString(data);

        try {
            URL url = new URL(remoteUrl + rest);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setDoOutput(true);
            conn.setConnectTimeout(30000);
            conn.setReadTimeout(30000);
            conn.setRequestProperty("Connection", "close");
            conn.setRequestMethod("POST");
            LoggerService.debug("douyin login, param {} sign {}", params, sign);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Accept", "application/json");
            conn.connect();
            OutputStream out = conn.getOutputStream();
            byte[] input = json.getBytes("UTF-8");
            out.write(input);
            out.close();
            InputStream is = conn.getInputStream();
            byte[] buff = IOUtil.toByteArray(is);
            is.close();
            String response = new String(buff, StandardCharsets.UTF_8);
            LoggerService.debug("douyin login resp {}", response);
            conn.disconnect();
            Map map = JsonUtils.fromStringToMap(response);
            int respCode = (int) map.get("code");
            if (respCode == 0) {
                Map respData = (Map) map.get("data");
                return respData.get("mobile").toString();
            } else {
                return null;
            }
        } catch (Exception e) {
            LoggerService.error("douyin login error, param {} sign {} e {}", params, sign, e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public DouyinUser findDouyinUserByMobile(String mobile) {
        List<DouyinUser> list = this.getDbTool().queryList("select * from " + DouyinUser.EntryTableName + " where mobile=?", DouyinUser.class, new Object[] { mobile });
        return list.isEmpty() ? null : list.get(0);
    }

    public DouyinUser findDouyinUserById(long userId) {
        List<DouyinUser> list = this.getDbTool().queryList("select * from " + DouyinUser.EntryTableName + " where user_id=" + userId, DouyinUser.class, new Object[] {});
        return list.isEmpty() ? null : list.get(0);
    }

    public void create(DouyinUser user) {
        this.getDbTool().save(user);
    }

    public void update(DouyinUser user) {
        this.getDbTool().update(user);
    }

}
