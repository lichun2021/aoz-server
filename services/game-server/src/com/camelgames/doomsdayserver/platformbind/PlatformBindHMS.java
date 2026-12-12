package com.camelgames.doomsdayserver.platformbind;
/*
Copyright 2020. Huawei Technologies Co., Ltd. All rights reserved.

   Licensed under the Apache License, Version 2.0 (the "License");
   you may not use this file except in compliance with the License.
   You may obtain a copy of the License at

     http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
 */
import java.nio.charset.Charset;
import java.security.interfaces.RSAPublicKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.codec.binary.Base64;
import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.auth0.jwk.InvalidPublicKeyException;
import com.auth0.jwk.Jwk;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;

public class PlatformBindHMS {

    private final static String CLIENT_ID = "103106015";
    private final static int MAX_PUBLIC_KEY_SIZE = 4;
    private final static Charset DEFAULT_CHARSET = Charset.forName("UTF-8");
    public static final String ID_TOKEN_ISSUE = "https://accounts.huawei.com";
    private static String CERT_URL = "https://oauth-login.cloud.huawei.com/oauth2/v3/certs";

    private Map<String, RSAPublicKey> keyId2PublicKey = new HashMap<String, RSAPublicKey>();

    public JSONObject verify(String idToken) throws Exception {
        try {
            DecodedJWT decoder = JWT.decode(idToken);
            Algorithm algorithm = Algorithm.RSA256(getRSAPublicKeyByKid(decoder.getKeyId()), null);
            JWTVerifier verifier = JWT.require(algorithm).build();
            JSONObject jsonObject = JSONObject.parseObject(new String(Base64.decodeBase64(decoder.getPayload())));

            // Verify the value of iss
            if (!decoder.getIssuer().equals(ID_TOKEN_ISSUE)) {
                return null;
            }

            // Verify your app’s client ID.
            if (decoder.getAudience().size() > 0) {
                if (!decoder.getAudience().get(0).equals(CLIENT_ID)) {
                    return null;
                }
            }

            // verify signature
            verifier.verify(decoder);
            jsonObject.put("alg", decoder.getAlgorithm());
            jsonObject.put("typ", decoder.getType());
            jsonObject.put("kid", decoder.getKeyId());
            return jsonObject;
        } catch (Exception e) {

        }
        return null;
    }

    private RSAPublicKey getRSAPublicKeyByKid(String keyId) throws InvalidPublicKeyException {
        if (keyId2PublicKey.get(keyId) != null) {
            return keyId2PublicKey.get(keyId);
        }
        JSONArray keys = getJwks();
        if (keys == null)
            return null;
        if (keyId2PublicKey.size() > MAX_PUBLIC_KEY_SIZE) {
            keyId2PublicKey.clear();
        }
        for (int i = 0; i < keys.size(); i++) {
            String kid = keys.getJSONObject(i).getString("kid");
            keyId2PublicKey.put(kid, getRsaPublicKeyByJwk(keys.getJSONObject(i)));
        }
        return keyId2PublicKey.get(keyId);
    }

    /**
     * get jwks from the https://oauth-login.cloud.huawei.com/oauth2/v3/certs
     * endpoint because the jwk update each day, please cache the jwk,here is
     * the example of jwks See more about JWK in
     * http://self-issued.info/docs/draft-ietf-jose-json-web-key.html { "keys":[
     * { "kty":"RSA", "e":"AQAB", "use":"sig",
     * "kid":"670c64e7443941582167f405e0a62a08c6db5becb090f397a45aa572fa000553",
     * "alg":"RS256",
     * "n":"AK4C-h_gWpziPmzo6PEBuwxHHD2F9x_LgiE5zl73fVmzBTo3KzRu8nXURQA-uV857r_qEhfsJQyy0Nr_wIkfAU86JsFHcGwzLlJucN12EHXOFY6nLti9tSWUAWaa2HAZuJytyc-DyguLR_nH5IKmGhmcgI26zUG07UPUB2Xnsn-T-K1npnaNI7K7xlbGQy5UUPFjQPBRiV2R_-iGf5KIqCwebXe24wzhbWMnmfb0lilAZyYO7PiQ8UgJJTuZOMbCD7P0dUJwxitHo81OyoVJUGQZpLBZqHVSsRpC0UZuxMEMBPza4R55yZS3gAKkE1xILabCUV-CJ6Gp4c4J1tiFNcc"
     * }, { "kty":"RSA", "e":"AQAB", "use":"sig",
     * "kid":"1226cda6b82e6aa140ffe2f32515f1929c3048b2cdba267935fb71963fd3e57a",
     * "alg":"RS256",
     * "n":"AMNDMIxlySrGqeV7V3s865ZwzBD0hXVq8ys0H_ZQGMbfWss0WuwHrmIRdq8OQrYoN_o2KZKtUPBsJpJMAZ26JeGqf3dsU_wFEEjNOfrDdyIs86K6gKfQFLewUNycmzMhlqDFlCujAAF33RYn-Xg7UXG3pO_2PdcD1zIrxtawQZ-TQTMgH5mgX_lWO1YfYSuB91xEvUZII1ZYDjLcbkzjZCbvfU4tT2_PV8-gU0UaHI-pcyreUwB1EhleDZUW8MiaIVSr6UIYfHflxBQRrwCcFy-q_u-OeYBS683djmbF-FKZVKlipKim6hGpqIb-PC8pHO_WmM01sNvvMAkF1D5bg0M"
     * } ] }
     * 
     * @return JSONObject
     */
    private static JSONArray getJwks() {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpGet httpGet = new HttpGet(CERT_URL);
        RequestConfig requestConfig = RequestConfig.custom().setConnectTimeout(5000).setConnectionRequestTimeout(5000).setSocketTimeout(5000).build();
        // 为httpGet实例设置配置
        httpGet.setConfig(requestConfig);
        try {
            CloseableHttpResponse response = httpClient.execute(httpGet);
            HttpEntity entity = response.getEntity();
            String result = EntityUtils.toString(entity, DEFAULT_CHARSET);
            return JSONObject.parseObject(result).getJSONArray("keys");
        } catch (Exception e) {
            return null;
        } finally {
            if (null != httpClient) {
                try {
                    httpClient.close();
                } catch (Exception e) {
                    return null;
                }
            }
        }
    }

    private static RSAPublicKey getRsaPublicKeyByJwk(JSONObject jwkObject) throws InvalidPublicKeyException {
        Map<String, Object> additionalAttributes = new HashMap<String, Object>();
        additionalAttributes.put("n", jwkObject.getString("n"));
        additionalAttributes.put("e", jwkObject.getString("e"));
        List<String> operations = new ArrayList<String>();
        Jwk jwk = new Jwk(jwkObject.getString("kid"), jwkObject.getString("kty"), jwkObject.getString("alg"), jwkObject.getString("use"), operations, null, null, null, additionalAttributes);
        return (RSAPublicKey) jwk.getPublicKey();
    }

    public static void main(String args[]) throws Exception {
        // 1. The public key is updated within 24 hours. Ensure that the
        // following idToken is generated within 24 hours.
        // 2. Make sure the following idToken generated by CLIENT_ID which is
        // declared as 101484027 in line 63.
        String idToken = "eyJraWQiOiI0MTRhNTkxY2Q5NzY4NTcwZGFmOGNhZmIxMDY2NWEyY2ZmMTNmOThkM2E1ZGI1YTM0OGRiNTA1Mzc3NTdiNzAwIiwidHlwIjoiSldUIiwiYWxnIjoiUlMyNTYifQ.eyJhdF9oYXNoIjoiUjR3ZU8xemJ5Qnl4VXNxdU9ERUh2USIsImF1ZCI6IjEwMTQ4NDAyNyIsInN1YiI6Ik1ERWZTdktHdUM1cTJCaWNuQlA0MmdCeTl2U05yaGJuVWI5VG1YNmpNTlVjbEVRIiwiYXpwIjoiMTAxNDg0MDI3IiwiaXNzIjoiaHR0cHM6Ly9hY2NvdW50cy5odWF3ZWkuY29tIiwiZXhwIjoxNTgzMjk1NTI5LCJkaXNwbGF5X25hbWUiOiLluJDlj7flvIDlj5HmtJ7mtJ7luboiLCJpYXQiOjE1ODMyOTE5MjksInBpY3R1cmUiOiJodHRwczovL3VwZmlsZS1kcmNuLnBsYXRmb3JtLmhpY2xvdWQuY29tL0ZpbGVTZXJ2ZXIvaW1hZ2UvYi4wMDEwMDg2MDAwMzAwMTU5MTg1LjIwMTkwNzE0MTYyNzQzLjM4MzMwOTA4OTE0ODcxMDM2Njc5Mjg3Njk4MTA5MzI2LjEwMDAuQkJBOEQwMDJENTZENEQyNTcxQkEwNzY2QTg1OTg4NTMyQkU0QjU2OEM5NDc5NkU5M0FCQjdBQzI0RTU1OUFBNC5qcGcifQ.Q5BIlNb_NAnZsgrsynZ2qZTEx_fUKsjMZz8EnF0xOyzfv6Ns5OZYR7JPTjV4yzrq-X9-Uaseiugox2pl2CuhuoEmYXQnQ30R2fIYTa3d_uSQtR0NcRpXoDk7IZIdT85BGB5ViOGVaLizkGRNl8tuV8vU5qROe4yiOL0He14yR25c54IAE-IM8NDwML175FR57Gxmet55jqMmU6Qw1czcSiPsFyLUc1RlvXneXrcZsVjC-ccPw7aYkmoYCDSLKymVU4hJhzAJAxWhlTgpAjl2xwO1mu2yzHcagobjwQjW5_yHLA4Rr8oErJTMxTj4_8KAD4B9T1NqugoKmId0gxnL5g";
        PlatformBindHMS idTokenParser = new PlatformBindHMS();
        System.out.println(idTokenParser.verify(idToken).toJSONString());
    }

}
