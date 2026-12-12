package com.camelgames.doomsdayserver.platformbind.channel;

import java.security.interfaces.RSAPublicKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.codec.binary.Base64;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.auth0.jwk.Jwk;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.camelgames.Assertion;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.JsonUtils;
import com.google.common.base.Strings;
import com.squareup.okhttp.Request;

public class PlatformBindAppGallery {

    private final static String CLIENT_ID = "103102923";
    private static Map<String, RSAPublicKey> appGalleryMap = new HashMap<String, RSAPublicKey>();

    private static RSAPublicKey getAppGalleryKey(String kid, StringBuilder log) {
        if (!appGalleryMap.containsKey(kid)) {
            loadAppGalleryKey(log);
        }
        return appGalleryMap.get(kid);
    }

    public static String hms(long userId, String idToken, StringBuilder log) {
        String channelUserId = "";
        if (Strings.isNullOrEmpty(idToken)) {
            return channelUserId;
        }
        try {
            DecodedJWT decoder = JWT.decode(idToken);
            RSAPublicKey publicKey = getAppGalleryKey(decoder.getKeyId(), log);
            Algorithm algorithm = Algorithm.RSA256(publicKey, null);
            JWTVerifier verifier = JWT.require(algorithm).build();

            // Verify the value of iss
            Assertion.isTrue(decoder.getIssuer().equals("https://accounts.huawei.com"), RPCErrorType.ErrorDataError, "PlatformBind hms fail userId={} Issuer error", userId);
            // Verify your app’s client ID.
            if (decoder.getAudience().size() > 0 && !decoder.getAudience().get(0).equals(CLIENT_ID)) {
                Assertion.isTrue(decoder.getAudience().get(0).equals(CLIENT_ID), RPCErrorType.ErrorDataError, "PlatformBind hms fail userId={} Audience error", userId);
            }
            // verify signature
            verifier.verify(decoder);

            Map jo = JsonUtils.fromStringToMap(new String(Base64.decodeBase64(decoder.getPayload())));

            channelUserId = (String) jo.get("sub"); // 即用户的UnionId，UnionId的描述信息请参见UnionId简介。同一个开发者下的所有应用，此参数均相同。
            String iss = (String) jo.get("iss"); // 固定值：https://accounts.huawei.com。
            String aud = (String) jo.get("aud");// 应用ID，标识ID Token包含此应用ID的信息。
            Long exp = (Long) jo.get("exp"); // ID Token过期时间。
            Long iat = (Long) jo.get("iat"); // ID Token生成时间。
            String nonce = (String) jo.get("nonce"); // 随机字符串，区分大小写。如果生成AuthorizationCode时入参包含nonce，则与该入参nonce一致。
            String at_hash = (String) jo.get("at_hash"); // Access Token的哈希值。
            String azp = (String) jo.get("azp"); // 应用ID，标识ID Token由此应用ID生成。
            String alg = (String) jo.get("alg");
            String typ = (String) jo.get("typ");
            String kid = (String) jo.get("kid");
            log.append("PlatformBind hms succ userId=" + userId + ", token=" + idToken + ", channelUserId=" + channelUserId + ", iss=" + iss + ", aud=" + aud + ", exp=" + exp + ", iat=" + iat
                    + ", nonce=" + nonce + ", at_hash=" + at_hash + ", azp=" + azp + ", alg=" + alg + ", typ=" + typ + ", kid=" + kid + "\r\n");
        } catch (Exception e) {
            log.append("PlatformBind hms fail userId=" + userId + ", token=" + idToken + ", error=" + e.getMessage() + "\r\n");
        }
        return channelUserId;
    }

    public static void loadAppGalleryKey(StringBuilder log) {
        String url = "https://oauth-login.cloud.huawei.com/oauth2/v3/certs";
        String resp = "";
        try {
            Map<String, RSAPublicKey> newAppGalleryMap = new HashMap<String, RSAPublicKey>();

            Request req = new Request.Builder().get().url(url).build();
            resp = PlatformBindChannel.httpClient.newCall(req).execute().body().string();

            Map respMap = JsonUtils.fromStringToMap(resp);

            JSONArray keys = (JSONArray) respMap.get("keys");
            for (int i = 0; i < keys.size(); i++) {
                JSONObject o1 = (JSONObject) keys.get(i);
                String kid = (String) o1.get("kid");

                String type = (String) o1.get("kty");
                String algorithm = (String) o1.get("alg");
                String usage = (String) o1.get("use");
                List<String> operations = new ArrayList<String>();

                Map<String, Object> additionalAttributes = new HashMap<String, Object>();
                additionalAttributes.put("n", (String) o1.get("n"));
                additionalAttributes.put("e", (String) o1.get("e"));

                Jwk jwk = new Jwk(kid, type, algorithm, usage, operations, null, null, null, additionalAttributes);

                newAppGalleryMap.put(kid, (RSAPublicKey) jwk.getPublicKey());
            }

            appGalleryMap = newAppGalleryMap;
            log.append("PlatformBind loadAppGalleryKey succ (url=" + url + ", new_kids=" + getKids() + ");");
        } catch (Exception e) {
            log.append("PlatformBind loadAppGalleryKey fail (url=" + url + ", old_kids=" + getKids() + ", error=" + e.getMessage() + ");");
        }
    }

    private static String getKids() {
        String kids = "";
        for (String s : appGalleryMap.keySet()) {
            kids += s + ",";
        }
        return kids;
    }

}
