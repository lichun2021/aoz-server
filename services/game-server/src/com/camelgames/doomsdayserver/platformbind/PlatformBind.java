package com.camelgames.doomsdayserver.platformbind;

import com.alibaba.fastjson.JSONObject;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.JsonUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.client.auth.oauth2.BearerToken;
import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeTokenRequest;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import com.google.api.client.http.HttpExecuteInterceptor;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.common.base.Strings;
import com.squareup.okhttp.OkHttpClient;
import com.squareup.okhttp.Request;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwsHeader;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SigningKeyResolver;

import java.io.IOException;
import java.math.BigInteger;
import java.net.URL;
import java.security.Key;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/***
 * 
阿语安卓：camel_google_arabic
主包安卓：camel_google
主包ios：camel_ios
越南安卓：camel_google_vn
越南ios：camel_ios_arab

 facebook = "fb",  -- facebook
  googleplus = "ggplus", -- google plus
  applegamec = "appgc",  -- apple game center
  vk = "vk",                --俄罗斯语
  applesign = "appsi", -- apple signin

 * @author wyy
 *
 */
public class PlatformBind {

    private static OkHttpClient client = new OkHttpClient();
    private static NetHttpTransport HTTPTransport = new NetHttpTransport();

    static {
        client.setConnectTimeout(5000l, TimeUnit.MILLISECONDS);
        client.setReadTimeout(5000l, TimeUnit.MILLISECONDS);
        client.setWriteTimeout(5000l, TimeUnit.MILLISECONDS);
        client.setRetryOnConnectionFailure(false);
    }

    public static void main(String[] args) throws Exception {
        // String fbToken =
        // "REDACTED_FACEBOOK_ACCESS_TOKEN";
        // fb(fbToken);
        //
//         String ggplusIdToken =
//         "eyJhbGciOiJSUzI1NiIsImtpZCI6IjYzMWZhZTliNTk0MGEyZDFmYmZmYjAwNDAzZDRjZjgwYTIxYmUwNGUiLCJ0eXAiOiJKV1QifQ.eyJpc3MiOiJodHRwczovL2FjY291bnRzLmdvb2dsZS5jb20iLCJhenAiOiIzMjM2ODI0MDg1OTAtMjlmOHJiamFsc3ZwbWxlYzBlbWY4ZXJvcnVwMmJ0aGouYXBwcy5nb29nbGV1c2VyY29udGVudC5jb20iLCJhdWQiOiIzMjM2ODI0MDg1OTAtOW9kNjhoaWdkN2l2Y3Ezb2doMGc0Mm41a3MzbWZocnMuYXBwcy5nb29nbGV1c2VyY29udGVudC5jb20iLCJzdWIiOiIxMTQ1MTQ0OTI3ODkyMzMzNTgwNzgiLCJlbWFpbCI6ImNnYW1lc3Rlc3QxQGdtYWlsLmNvbSIsImVtYWlsX3ZlcmlmaWVkIjp0cnVlLCJuYW1lIjoiSmlheGluIENoZW4iLCJwaWN0dXJlIjoiaHR0cHM6Ly9saDMuZ29vZ2xldXNlcmNvbnRlbnQuY29tL2EvQUl0YnZtbkxNN3pnUk1za01oTXF5VEx6SURyTFBDMS00NXJLbldIRUZkWlc9czk2LWMiLCJnaXZlbl9uYW1lIjoiSmlheGluIiwiZmFtaWx5X25hbWUiOiJDaGVuIiwibG9jYWxlIjoiemgtQ04iLCJpYXQiOjE2NTg0ODM4NzQsImV4cCI6MTY1ODQ4NzQ3NH0.gr85vFWgMTRmE2GRQ4YgWkrXGrEMwPaN0mBblFpf1rH95q9kGE9-1DoEFwMP3_zNZQ-Tv4qVcLoWmvsjI_UyPWeZXvXD7XGr8e6iFoYj5IQVXAXZdn7AkbaS9i5pnFDrS_DibJYmjtEYx0cJfX3ne2qB_cbd5M_GAdTEVmn4gizGHCLQnCIPU1M8zdF3LDHbPaAy5GVZhkOwsd54aXgIpujenKcbw1lK4daDOf-0ZnB9BPAkNp0Ylq943CVOx2MF4bMolgb5B4GWLUms3k1KSXp55PU1TFtM74SVzxUNEnhCpJktvujfQzLSrJX1rGpKpnQDxhGehLUvVu_GurIjBg";
//         ggplus(ggplusIdToken);
        //
        // String appsiIdentityToken =
        // "eyJraWQiOiJmaDZCczhDIiwiYWxnIjoiUlMyNTYifQ.eyJpc3MiOiJodHRwczovL2FwcGxlaWQuYXBwbGUuY29tIiwiYXVkIjoiY29tLmNhbWVsZ2FtZXMuYW96LWRlYnVnbHo0IiwiZXhwIjoxNjU4NDcyNTUyLCJpYXQiOjE2NTgzODYxNTIsInN1YiI6IjAwMTI2Ni43MTUxNDc4Y2Q5NzY0OWZiOWNmN2YwMzUxYjgxODAxYi4xNTUzIiwibm9uY2UiOiIyMjMzMDI0NzQ9PTIwMjIwNzIxMDY0OSIsImNfaGFzaCI6IjE5WG15aXJsWnNuWnBiSzEzMUxsS2ciLCJlbWFpbCI6Im1vb29waGlAZ21haWwuY29tIiwiZW1haWxfdmVyaWZpZWQiOiJ0cnVlIiwiYXV0aF90aW1lIjoxNjU4Mzg2MTUyLCJub25jZV9zdXBwb3J0ZWQiOnRydWV9.PdSToJFJ7K4Tsq2pyq2bx7Kj5Oe8DWfvWe3oloXSUKfN8vCjo4B84qRDp93KC9J9sc9RoJU9r-q31uusWHlYWWGY1i-SGJIOiOQ8PMxiKJ-ZHnPtUCMqvntx_p7EDyxtjKny19y0pO0jYv1mGclxReHxhAlh8dnFiSlcM96y6rcytu96anF8yEUXU0p-44V6vOKyxgO4oxmO4NpEK8Y_DEZaCOxAElaaXr4YO__M9Dhg38y0zW1XrFcQ31Ft14nmvSH7wjqo6wbKqhgzQJVcZYQZMO0tYIh-sPO0l3NAgsS40uWvtAmlg1Gc15URNKveT5Y5ZSkZeF8CvZbXDdFM-A";
        // appsi(appsiIdentityToken);
        //
        // String hmsToken = "";
        // hms(hmsToken);
        //
//        String vkTokenIos = "REDACTED_VK_TOKEN";
//        vk(vkTokenIos);
//
//        String vkTokenAndroid = "REDACTED_VK_TOKEN";
//        vk(vkTokenAndroid);
    	
    	exchangeAuthCode("1111111111");
    }

    /***************************************************************************************************************************************************
     * fb
     * 
     * 图谱 API 探索工具 https://developers.facebook.com/tools/explorer/ 访问口令调试器
     * https://developers.facebook.com/tools/debug/accesstoken/
     * accesstoken有效时长是60天,客户端如果分享了fb账号,就可能会泄露这个东西
     ***************************************************************************************************************************************************/
    public static String fb(String accessToken) {
        String channelUserId = "";
        if (Strings.isNullOrEmpty(accessToken)) {
            return channelUserId;
        }
        String resp = "";
        try {
            String url = "https://graph.facebook.com/v14.0/me?fields=id,name&access_token=" + accessToken;
            Request req = new Request.Builder().get().url(url).build();
            resp = client.newCall(req).execute().body().string();

            Map map = JsonUtils.fromStringToMap(resp);

            channelUserId = (String) (map.getOrDefault("id", ""));
        } catch (Exception e) {

        }
        LoggerService.debug("PlatformBind fb token={}, resp={}, channelUserId={}", accessToken, resp, channelUserId);
        return channelUserId;
    }

    /***************************************************************************************************************************************************
     * appgc
     * 
     * 
     ***************************************************************************************************************************************************/
    public static void appgc(String accessToken) {

    }

    /***************************************************************************************************************************************************
     * appsi
     * 
     * 
     ***************************************************************************************************************************************************/
    public static String appsi(String identityToken) {
        String channelUserId = "";
        String audience = "";
        String issuer = "";
        Date expiration = null;
        String nonce = "";
        try {
            SigningKeyResolver resolver = new SigningKeyResolver() {
                @Override
                public Key resolveSigningKey(JwsHeader header, String plaintext) {
                    return applePublicKeyMap.get(header.getKeyId());
                }

                @Override
                public Key resolveSigningKey(JwsHeader header, Claims claims) {
                    return applePublicKeyMap.get(header.getKeyId());
                }
            };
            Jws<Claims> jws = Jwts.parserBuilder().setSigningKeyResolver(resolver).build().parseClaimsJws(identityToken); // 这一步不抛异常就表明是过了苹果的签名校验

            // 返回的是packageName，例如 com.camelgames.aoz-debuglz4，需要做检查
            audience = jws.getBody().getAudience();

            // 固定返回 https://appleid.apple.com,需要做检查
            issuer = jws.getBody().getIssuer();

            // 过期时间
            expiration = jws.getBody().getExpiration();

            // 自定义的nonce，我建议是userId+ "=="+当前utc的秒数
            nonce = jws.getBody().get("nonce").toString();

            // 经过上面若干步骤检验通过以后，获取到的玩家的appleId
            channelUserId = jws.getBody().getSubject();

        } catch (Exception ex) { // (5)

        }
        LoggerService.debug("PlatformBind appsi token={}, audience={}, issuer={}, expiration={}, nonce={}, channelUserId={}", identityToken, audience, issuer, expiration, nonce, channelUserId);
        return channelUserId;
    }

    private static Map<String, PublicKey> applePublicKeyMap;

    public static void initApplePublicKey() throws Exception {
        Map<String, Object> mm = new ObjectMapper().readValue(new URL("https://appleid.apple.com/auth/keys"), Map.class);
        List<Map<String, String>> keys = (List<Map<String, String>>) mm.get("keys");

        Map<String, PublicKey> newKeyMap = new HashMap<String, PublicKey>();
        for (Map<String, String> keyConfig : keys) {
            String N = keyConfig.get("n");
            String E = keyConfig.get("e");
            byte[] nBytes = Base64.getUrlDecoder().decode(N);
            byte[] eBytes = Base64.getUrlDecoder().decode(E);

            BigInteger n = new BigInteger(1, nBytes);
            BigInteger e = new BigInteger(1, eBytes);

            RSAPublicKeySpec publicKeySpec = new RSAPublicKeySpec(n, e);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            newKeyMap.put(keyConfig.get("kid"), keyFactory.generatePublic(publicKeySpec));
        }
        applePublicKeyMap = newKeyMap;
    }

    /***************************************************************************************************************************************************
     * ggplus
     * 
     * https://developers.google.com/identity/sign-in/android/backend-auth
     ***************************************************************************************************************************************************/
    public static String ggplus(String idToken) {
        String channelUserId = "";
        if (Strings.isNullOrEmpty(idToken)) {
            return channelUserId;
        }
        String resp = "";
        try {
            String url = "https://oauth2.googleapis.com/tokeninfo?id_token=" + idToken;
            Request req = new Request.Builder().get().url(url).build();
            resp = client.newCall(req).execute().body().string();

            Map map = JsonUtils.fromStringToMap(resp);

            channelUserId = (String) (map.getOrDefault("sub", ""));
        } catch (Exception e) {

        }
        LoggerService.debug("PlatformBind ggplus token={}, resp={}, channelUserId={}", idToken, resp, channelUserId);
        return channelUserId;
    }

    /***************************************************************************************************************************************************
     * hms
     * 
     * https://developer.huawei.com/consumer/cn/doc/development/HMSCore-Guides/open-platform-oauth-0000001053629189#section1991115414569
     * 
     * ID Token验证签名 说明
     * 
     * ID Token验证签名具体Java示例代码：huawei-account-idtoken-server-java-demo.zip。
     * 
     ***************************************************************************************************************************************************/
    public static String hms(String idToken) {
        String channelUserId = "";
        if (Strings.isNullOrEmpty(idToken)) {
            return channelUserId;
        }
        String iss = ""; // 固定值：https://accounts.huawei.com。
        String aud = ""; // 应用ID，标识ID Token包含此应用ID的信息。
        Long exp = 0L; // ID Token过期时间。
        Long iat = 0L; // ID Token生成时间。
        String nonce = ""; // 随机字符串，区分大小写。如果生成AuthorizationCode时入参包含nonce，则与该入参nonce一致。
        String at_hash = ""; // Access Token的哈希值。
        String azp = ""; // 应用ID，标识ID Token由此应用ID生成。
        String alg = "";
        String typ = "";
        String kid = "";
        try {
            JSONObject jo = new PlatformBindHMS().verify(idToken);

            iss = (String) jo.get("iss");
            channelUserId = (String) jo.get("sub"); // 即用户的UnionId，UnionId的描述信息请参见UnionId简介。同一个开发者下的所有应用，此参数均相同。
            aud = (String) jo.get("aud");
            exp = (Long) jo.getLong("exp");
            iat = (Long) jo.getLong("iat");
            nonce = (String) jo.get("nonce");
            at_hash = (String) jo.get("at_hash");
            azp = (String) jo.get("azp");
            alg = (String) jo.get("alg");
            typ = (String) jo.get("typ");
            kid = (String) jo.get("kid");
        } catch (Exception e) {
            e.printStackTrace();
        }
        LoggerService.debug("PlatformBind hms idToken={}, iss={}, channelUserId={}, exp={}, iat={}, nonce={}, at_hash={}, azp={}, alg={}, typ={}, kid={}", idToken, iss, channelUserId, exp, iat, nonce,
                at_hash, azp, alg, typ, kid);
        return channelUserId;
    }

    /***************************************************************************************************************************************************
     * vk
     * 
     * https://dev.vk.com/method/account.getProfileInfo
     * 
     * https://api.vk.com/method/account.getProfileInfo?access_token=51eff86578a3bbbcb5c7043a122a69fd04dca057ac821dd7afd7c2d8e35b60172d45a26599c08034cc40a&v=5.131
     ***************************************************************************************************************************************************/
    public static String vk(String accessToken) {
        String channelUserId = "";
        if (Strings.isNullOrEmpty(accessToken)) {
            return channelUserId;
        }
        String resp = "";
        try {
            String url = "https://api.vk.com/method/account.getProfileInfo?access_token=" + accessToken + "&v=5.131";
            Request req = new Request.Builder().get().url(url).build();
            resp = client.newCall(req).execute().body().string();

            Map m1 = JsonUtils.fromStringToMap(resp);
            Map m2 = (Map) m1.get("response");
            channelUserId = "" + m2.get("id");
        } catch (Exception e) {

        }
        LoggerService.debug("PlatformBind vk token={}, resp={}, channelUserId={}", accessToken, resp, channelUserId);
        return channelUserId;
    }
    
    // googleplayGames https://developers.google.com/games/services/android/offline-access#exchange_the_server_auth_code_for_an_access_token_on_the_server
    public static String exchangeAuthCode(String authCode) {
    	String playerId = "";
    	try {
    		String clientId = "REDACTED_GOOGLE_OAUTH_CLIENT_ID.apps.googleusercontent.com";
    		String clientSecret = "REDACTED_GOOGLE_OAUTH_CLIENT_SECRET";
    		String applicationId = extractApplicationId(clientId);
            String applicationName = "Age of Z Origins";
    	    GoogleTokenResponse tokenResponse =
    	            new GoogleAuthorizationCodeTokenRequest(
    	            		HTTPTransport,
    	            JacksonFactory.getDefaultInstance(),
    	            "https://oauth2.googleapis.com/token",
    	            clientId,
    	            clientSecret,
    	            "4/0AdQt8qhH975HWnWLQNQuUTW32tXpB6pQJHT6ZEQj95GTqHfP-fX9lpFIkL4JKQev-3ApXQ",
    	            "").execute();
    	   
    	    String accessToken = tokenResponse.getAccessToken();
        	String idToken = tokenResponse.getIdToken();
        	
    	    LoggerService.debug("accessToken:{},idToken",accessToken,idToken);
    	    Credential credential = new Credential
    	            .Builder(BearerToken.authorizationHeaderAccessMethod())
    	            .setJsonFactory(JacksonFactory.getDefaultInstance())
    	            .setTransport(HTTPTransport)
    	            .setTokenServerEncodedUrl("https://www.googleapis.com/oauth2/v4/token")
    	            .setClientAuthentication(new HttpExecuteInterceptor() {
    	                @Override
    	                public void intercept(HttpRequest request)
    	                        throws IOException {
    	                        }
    	            })
    	            .build()
    	            .setFromTokenResponse(tokenResponse);
			
    	    // Now that we have a credential, we can access the Games API.
    	    GPGamesAPI api = new GPGamesAPI(credential, applicationId, applicationName,
    	    		HTTPTransport, JacksonFactory.getDefaultInstance());

    	    playerId  = api.verifyPlayer();
    	  } catch (IOException e) {
    	    e.printStackTrace();
    	  }
    	    return playerId;
    	}

    private static String extractApplicationId(String clientId) {
        // Grab the digits before the -.
        int idx = clientId.indexOf("-");
        return (idx > 0) ? clientId.substring(0, idx) : "";
    }
}
