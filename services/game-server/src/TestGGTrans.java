import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.List;

import org.apache.commons.io.IOUtil;
import org.dom4j.DocumentException;

import com.camelgames.tools.JsonUtils;
import com.camelgames.doomsdayserver.service.LoggerService;

public class TestGGTrans {

    public static void main(String[] args) throws IOException, DocumentException {
        for (int i = 1; i < 100; i++) {
            HttpURLConnection conn = null;
            String request = "https://translate.google.com/translate_a/single?client=gtx&sl=auto&tl=zh-CN&hl=en&&dt=qca&dt=rw&dt=rm&dt=ss&dt=t&ie=UTF-8&oe=UTF-8&tk=12-3ds2&q="
                    + URLEncoder
                            .encode("hello world, \n fuck you \n cómo el \n *+- Erbärmlicher Dreck Als Neuling hat man nicht den Hauch einer Chance sich aufzubauen. Man hat kein Schild was einen für ein paar Tage schützt um erstmal stärker zu werden. Ich wurde sofort nach spielstart angegriffen. Und das hat sich die ganze Zeit hingezogen. Nicht empfehlenswert. Habe es wieder deinstalliert. \n 中国人",
                                    "utf8");
            int maxTimeout = 15000;

            try {
                conn = (HttpURLConnection) (new URL(request)).openConnection();
                conn.setConnectTimeout(maxTimeout);
                conn.setReadTimeout(maxTimeout);
                conn.setDoInput(true);
                conn.setDoOutput(true);
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:45.0) Gecko/20100101 Firefox/45.0");

                conn.setRequestMethod("GET");
                conn.connect();
                OutputStream outputStream = conn.getOutputStream();

                outputStream.flush();
                outputStream.close();

                int responseCode = conn.getResponseCode();
                if (responseCode == 200) {
                    String responseStr = IOUtil.toString(conn.getInputStream(), "utf-8");
                    LoggerService.trace("http call successed, url {}, response {}", request, responseStr);
                    List result = JsonUtils.fromStringToList(responseStr);
                    StringBuilder sb = new StringBuilder();
                    try {
                        List<List<String>> list2 = (List<List<String>>) result.get(0);
                        for (List<String> list3 : list2) {
                            sb.append(list3.get(0));
                        }
                    } catch (Exception e) {

                    }
                    System.out.println(sb.toString());
                } else {
                    LoggerService.trace("http call failed, url {}, code {}", request, responseCode);
                }

            } catch (Exception e) {
                LoggerService.debug("http call failed, url {}, message  {}", request, e.getMessage());
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }
    }
}