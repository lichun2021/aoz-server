package commontools;

import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;

import org.apache.commons.lang.StringUtils;

import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;



public class OneapmAlert {

    static long number = 1;

   
    public void alert(String name, String entityName, String content,int level) {
        if(StringUtils.isEmpty(Constants.getAlartApiAppId())){
            LoggerService.logError("call api alert error,alert_api_app_id is null",new Object[]{});
        }
        String result = null;
        Map<String, String> params = new HashMap<String, String>();
        try {
            if (content == null || name == null) {
                return;
            }
            if (content.length() > 130) {
                content = content.substring(0, 130);
            }
            params.put("app", Constants.getAlartApiAppId());
            params.put("eventId", String.valueOf(new Random().nextInt(50000)));
            params.put("eventType", "trigger");
            params.put("alarmName", name);
            params.put("alarmContent", content);
            params.put("priority", String.valueOf(level));//提醒 1，警告 2，严重 3
            params.put("entityName", entityName);
            params.put("entityId", entityName);
            result = call("api.110monitor.com", "/alert/api/event", new HashMap<String,String>(), params);
            LoggerService.logError("call api alert ,url=api.110monitor.com/alert/api/event， params" + JsonUtils.toString(params) + " result:" + result, new Object[]{});
        } catch (Exception e) {
            LoggerService.logError("call api alert error,url=api.110monitor.com/alert/api/event， params" + JsonUtils.toString(params), e);
        }

    }

    public static String call(String host, String action, Map<String, String> uriParamMap, Map<String, String> paramMap) {
        StringBuilder uriBuilder = new StringBuilder();
        uriBuilder.append("/");
        uriBuilder.append(action);
        uriBuilder.append("?");
        for (Entry entry : uriParamMap.entrySet()) {
            uriBuilder.append(String.valueOf(entry.getKey()));
            uriBuilder.append("=");
            uriBuilder.append(String.valueOf(entry.getValue()));
            uriBuilder.append("&");
        }
        return ServerUtility.call(host, uriBuilder.toString(), JsonUtils.toString(paramMap).getBytes());
    }

    public static void main(String[] args) {
        System.out.println(new Random().nextInt(Integer.MAX_VALUE));
        
        Map<String, String> params = new HashMap<String, String>();
        params.put("app", "bf3334a3-46ae-09c5-006e-ce83414f6049");
        params.put("eventId", String.valueOf(number));
        params.put("eventType", "trigger");
        params.put("alarmName", URLEncoder.encode("test lhm"));
        params.put("alarmContent", URLEncoder.encode("testContent"));
        params.put("priority", String.valueOf(3));
        params.put("entityName", " ");
        params.put("entityId", " ");
        String result = call("api.110monitor.com", "/alert/api/event", new HashMap<String,String>(), params);
        System.out.println(result); 

    }

}
