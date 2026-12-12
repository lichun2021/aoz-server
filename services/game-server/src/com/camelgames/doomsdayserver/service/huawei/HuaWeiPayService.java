package com.camelgames.doomsdayserver.service.huawei;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Map;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.JsonUtils;

public class HuaWeiPayService {

    public static boolean doCheck(UserInfo user, String recipt) {
        Map m = JsonUtils.fromStringToMap(recipt);
        String content = m.get("d_rep").toString();
        String sign = m.get("d_sig").toString();

        boolean vertify = false;
        if (sign == null) {
            return vertify;
        }

        String publicKey = ConstantConfig.camel_appgallery_public_key;
        if (publicKey == null) {
            return vertify;
        }

        try {
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            byte[] encodedKey = Base64.getDecoder().decode(publicKey);
            PublicKey pubKey = keyFactory.generatePublic(new X509EncodedKeySpec(encodedKey));
            java.security.Signature signature = null;
            signature = java.security.Signature.getInstance("SHA256WithRSA");
            signature.initVerify(pubKey);
            signature.update(content.getBytes(StandardCharsets.UTF_8));
            byte[] bsign = Base64.getDecoder().decode(sign);
            vertify = signature.verify(bsign);
            LoggerService.debug("payment receipt camel_appgallery user_id {} vertify {} recipt {}", user.getId(), vertify, recipt);
        } catch (Throwable e) {
            LoggerService.error("payment receipt camel_appgallery user_id {} vertify {} recipt {}", user.getId(), vertify, recipt);
        }
        return vertify;
    }

}
