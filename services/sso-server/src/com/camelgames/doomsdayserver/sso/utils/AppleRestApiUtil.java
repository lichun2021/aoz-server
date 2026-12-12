package com.camelgames.doomsdayserver.sso.utils;

import com.camelgames.tools.JsonUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwsHeader;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.SigningKeyResolver;
import org.apache.commons.codec.binary.Base64;
import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;

import java.math.BigInteger;
import java.net.URL;
import java.security.Key;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public class AppleRestApiUtil {
    private final String APPLE_DOMAIN = "https://appleid.apple.com";

    private String client_id;
    private String team_id;
    private String key_id;
    private String key_value;

    public AppleRestApiUtil(String client_id, String team_id, String key_id, String key_value) {
        this.client_id = client_id;
        this.team_id = team_id;
        this.key_id = key_id;
        this.key_value = key_value;
    }

    private String getUrl(String path) {
        return APPLE_DOMAIN + path;
    }

    public String generateClientSecret() {
        String client_secret = null;
        try {
            client_secret = generateClientSecret(client_id, team_id, key_id, key_value);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return client_secret;
    }

    public String generateClientSecret(String client_id, String team_id, String key_id, String key_value) throws Exception {
        Map<String, Object> header = new HashMap<>();
        Map<String, Object> claims = new HashMap<>();
        long now = new Date().getTime() / 1000;
        header.put("kid", key_id);
        claims.put("iss", team_id);
        claims.put("iat", now);
        claims.put("exp", now + 60 * 60 * 24 * 30);
        claims.put("aud", APPLE_DOMAIN);
        claims.put("sub", client_id);
        PKCS8EncodedKeySpec pkcs8EncodedKeySpec = new PKCS8EncodedKeySpec(readKey(key_value));
        KeyFactory keyFactory = KeyFactory.getInstance("EC");
        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8EncodedKeySpec);
        String client_secret = Jwts.builder().setHeader(header).setClaims(claims).signWith(SignatureAlgorithm.ES256, privateKey).compact();
        return client_secret;
    }

    public byte[] readKey(String key_value) throws Exception {
        return Base64.decodeBase64(key_value);
    }

    /**
     * 文档: https://developer.apple.com/documentation/sign_in_with_apple/revoke_tokens
     * 撤销用户token
     * url: https://appleid.apple.com/auth/revoke
     * @param accessToken 通过 refreshToken获取
     * @return
     */
    public String revokeToken(String accessToken) throws Exception {
        String url = getUrl("/auth/revoke");
        Map<String, String> form = new HashMap<String, String>();
        form.put("client_id", client_id);
        form.put("client_secret", generateClientSecret());
        form.put("token_type_hint","access_token");
        form.put("token", accessToken);
        return send(url, form);
    }


    /**
     * 文档: https://developer.apple.com/documentation/sign_in_with_apple/generate_and_validate_tokens
     * 刷新用户 accessToken
     * url: https://appleid.apple.com/auth/token
     * @param refreshToken
     * @return
     */
    public String refreshToken(String refreshToken) throws Exception {
        String url = getUrl("/auth/token");
        Map<String, String> form = new HashMap<String, String>();
        form.put("client_id", client_id);
        form.put("client_secret", generateClientSecret());
        form.put("grant_type","refresh_token");
        form.put("refresh_token", refreshToken);
        return send(url, form);
    }

    /**
     * 文档: https://developer.apple.com/documentation/sign_in_with_apple/generate_and_validate_tokens
     * 生成用户 accessToken
     * url: https://appleid.apple.com/auth/token
     * @param appleCode
     * @return
     */
    public String generateToken(String appleCode) throws Exception {

        String url = getUrl("/auth/token");
        Map<String, String> form = new HashMap<String, String>();
        form.put("client_id", client_id);
        form.put("client_secret", generateClientSecret());
        form.put("grant_type","authorization_code");
        form.put("code", appleCode);
        String str = send(url, form);
        Map map = JsonUtils.fromStringToMap(str);
        String idToken = (String) map.get("id_token");
        return idToken;
    }

    private String send(String url, Map<String, String> form) throws Exception {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPost post = new HttpPost(url);
        post.setHeader("Content-Type", "application/x-www-form-urlencoded");
        List<NameValuePair> nameValuePairs = new ArrayList<>();
        for (Entry<String, String> entrySet : form.entrySet()) {
            nameValuePairs.add(new BasicNameValuePair(entrySet.getKey(), entrySet.getValue()));
        }
        post.setEntity(new UrlEncodedFormEntity(nameValuePairs, "UTF-8"));
        CloseableHttpResponse response = httpClient.execute(post);
        HttpEntity entity = response.getEntity();
        if (entity != null) {
            String content = EntityUtils.toString(entity, "UTF-8");
            return content;
        }
        return null;
    }

    public String phaseNonce(String identityToken) {
        String nonce = "";
        try {
            SigningKeyResolver resolver = new SigningKeyResolver() {
                @Override
                public Key resolveSigningKey(JwsHeader header, String plaintext) {
                    return getAppsiKey(header.getKeyId());
                }

                @Override
                public Key resolveSigningKey(JwsHeader header, Claims claims) {
                    return getAppsiKey(header.getKeyId());
                }
            };
            Jws<Claims> jws = Jwts.parserBuilder().setSigningKeyResolver(resolver).build().parseClaimsJws(identityToken); // 这一步不抛异常就表明是过了苹果的签名校验

            nonce = jws.getBody().get("nonce").toString();
        } catch (Exception e) {

        }
        return nonce;
    }

    private static ConcurrentHashMap<String, PublicKey> appsiMap = new ConcurrentHashMap<String, PublicKey>();

    private static PublicKey getAppsiKey(String kid) {
        if (!appsiMap.containsKey(kid)) {
            loadAppsiKey();
        }
        return appsiMap.get(kid);
    }

    public static void loadAppsiKey() {
        String url = "https://appleid.apple.com/auth/keys";
        try {
            Map<String, Object> mm = new ObjectMapper().readValue(new URL(url), Map.class);
            List<Map<String, String>> keys = (List<Map<String, String>>) mm.get("keys");

            ConcurrentHashMap<String, PublicKey> newAppsiMap = new ConcurrentHashMap<String, PublicKey>();
            for (Map<String, String> keyConfig : keys) {
                String N = keyConfig.get("n");
                String E = keyConfig.get("e");
                byte[] nBytes = java.util.Base64.getUrlDecoder().decode(N);
                byte[] eBytes = java.util.Base64.getUrlDecoder().decode(E);

                BigInteger n = new BigInteger(1, nBytes);
                BigInteger e = new BigInteger(1, eBytes);

                RSAPublicKeySpec publicKeySpec = new RSAPublicKeySpec(n, e);
                KeyFactory keyFactory = KeyFactory.getInstance("RSA");
                newAppsiMap.put(keyConfig.get("kid"), keyFactory.generatePublic(publicKeySpec));
            }
            appsiMap = newAppsiMap;
        } catch (Exception e) {
        }
    }

    private static String getKids() {
        String kids = "";
        for (String s : appsiMap.keySet()) {
            kids += s + ",";
        }
        return kids;
    }

}
