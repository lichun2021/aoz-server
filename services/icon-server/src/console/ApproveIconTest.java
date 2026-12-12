package console;

import java.util.Map;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.iconserver.HttpUtility;
import com.google.common.collect.Maps;

public class ApproveIconTest {

    public static void main(String[] args) {
//        String url = "http://127.0.0.1:9800/api2/approveIcon";
        String url = "http://42.62.79.61:9800/api2/approveIcon";
        Map<String, Object> map = Maps.newHashMap();

        Map<Long, Integer> data = Maps.newHashMap();
        data.put(10006L, 2);
        map.put("status", JSON.toJSONString(data));
        JSONObject ret = HttpUtility.httpPost(url, new JSONObject(map));

        System.out.println(JSON.toJSONString(ret));
    }

}
