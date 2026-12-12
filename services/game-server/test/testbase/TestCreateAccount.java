package testbase;

import java.io.File;
import java.util.Map;

import org.apache.log4j.PropertyConfigurator;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.MathUtils;

public class TestCreateAccount {

    public static void main(String[] args) throws Exception {
        File logFile = new File("conf/log4j.properties");
        PropertyConfigurator.configureAndWatch(logFile.getAbsolutePath(), 1000 * 60);
        addNewUser();
    }

    private static void addNewUser() throws Exception {
//        String ssoHost = "106.75.53.116:10801/";
//        String gameHost = "106.75.52.178:10811/";

        String ssoHost = "localhost:9621/";
        String gameHost = "localhost:9721/";

        String devcieString = "%s-e8f5-4a8c-a984-f58718e8136b";

        String getServerList = "api2/ssoGetServerList?v=1.0.37&au_k=bb93b5b81-2ea4-4d2f-8e1b-69f116308bf6&dev_id=%s&action=1000&bd_t=2&ch=camel_google_dev";
        String loginUrl = "/login?au_k=%s&lang=1";

        String newDeviceId = String.format(devcieString, GameUtility.getRandomStr(9));
        String newUrl = String.format(getServerList, newDeviceId);
        // System.out.println(newUrl);
        String res = GameUtility.call(ssoHost, newUrl, new byte[0]);
        Map map = JsonUtils.fromStringToMap(res);
        if (map == null) {
            System.out.println("res:" + res);
        } else {
            long userId = MathUtils.parseLong(String.valueOf(map.get("uid")));
            String authKey = String.valueOf(map.get("au_k"));
            System.out.println(userId + "\t" + authKey);
            Thread.sleep(2000);
            // 登陆游戏服初始化账号
            String newLoginUrl = String.format(loginUrl, authKey);
            String serverUrl = (String) map.get("s_h_url");
            if (serverUrl.startsWith("http://")) {
                serverUrl = serverUrl.substring("http://".length());
            }
            res = GameUtility.call(serverUrl, newLoginUrl);
            Map loginMap = JsonUtils.fromStringToMap(res);
            String serverId = ((Map) ((Map) ((Map) loginMap.get("commResp")).get("all")).get("user")).get("server_id").toString();
            LoggerService.debug("create user:{} server： {}", userId, serverId);
            System.out.println(res);
        }
    }

}
