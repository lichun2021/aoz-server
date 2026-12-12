package console;

import java.util.Map;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.iconserver.HttpUtility;
import com.google.common.collect.Maps;

public class UploadIconTest {

    public static void main(String[] args) throws Exception {
        String url = "http://127.0.0.1:9800/api2/uploadIcon";
        Map<String, Object> map = Maps.newHashMap();
        map.put("user_id", "234");
        map.put("data", new byte[] { 1, 2, 3, 4, 5, 6 });
        JSONObject obj = new JSONObject(map);
        JSONObject ret = HttpUtility.httpPost(url, obj);

        System.out.println(JSON.toJSONString(ret));
    }

}
