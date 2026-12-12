package com.camelgames.doomsdayserver.sso.servlet;

import com.camelgames.doomsdayserver.sso.ConstantConfig;
import com.camelgames.doomsdayserver.sso.rpc.RequestContext;
import com.camelgames.doomsdayserver.sso.service.AccountService;
import com.camelgames.doomsdayserver.sso.service.LoggerService;
import com.camelgames.doomsdayserver.sso.utils.RestApiUtil;
import com.camelgames.tools.JsonUtils;
import org.apache.commons.lang.StringUtils;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

public class FacebookSignInPC extends HttpServlet {

    private static final String APP_ID = "608495662880177";
    private static final String APP_SECRET = "b95cbba26fa861c2cee6c85a31aca7c7";
    private static final String REDIRECT_URI = "https://test.doomsdaysso.luoluosoftware.cn/facebookSign";
    private static final String FB_GRAPH_URI = "https://graph.facebook.com";

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        RequestContext context = RequestContext.newInstance();
        req.setAttribute("logName", "FacebookSignInPC");
        context.setHttpRequest(req);
        String userId = "";
        String code = "";
        String accessToken = "";
        Map<String, String> params = new HashMap<>();
        PrintWriter out = resp.getWriter();
        try {
            context.begin();
            userId = req.getParameter("state");
            code = req.getParameter("code");
            if (StringUtils.isNotBlank(code)) {
                // 获取访问口令
                params.put("client_id", APP_ID);
                params.put("client_secret", APP_SECRET);
                params.put("code", code);
                params.put("redirect_uri", ConstantConfig.fbRedirectUrl);
                String str = RestApiUtil.send(FB_GRAPH_URI + "/v15.0/oauth/access_token", params);
                Map map = JsonUtils.fromStringToMap(str);
                accessToken = (String) map.get("access_token");
            }
            if (StringUtils.isNotBlank(accessToken)) {
                AccountService.instance.addUserPCToken(Long.parseLong(userId), "fb", accessToken);
                out.print("Login Success");
            } else {
                out.print("Login Failed");
            }
            LoggerService.debug("FacebookSignInPC state {} , code {} , params {} , accessToken {}", userId, code, accessToken, JsonUtils.toString(params));
            context.end();
        } catch (Exception e) {
            LoggerService.error("FacebookSignInPC error. state " + userId + ", code " + code + ", accessToken " + accessToken + " , params :" + JsonUtils.toString(params), e);
            out.print("Login Failed");
        } finally {
            out.flush();
        }
    }

    public static void main(String[] args) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("client_id", APP_ID);
        params.put("client_secret", APP_SECRET);
        params.put("code", "AQCMwimscqj31TIbAFIgS5UVzMd0KH0fLcwjfGH4Z9W1zcQVY6Gsy1OXSMD2l2DBjUxxR0MCvQxcMcHetzVkyjBm34Ga2RD9uXOHw6YkEndEbyGWxWiDSHg0UGwRL9S1gyYsPL4LbS9XyEVjTQonCrKkcaxssvtJTXD31YtFAZu2wu7ZFVA6UpH-gonsCglH8EYWVPJaSfW5rYHzNF0CWu9NiPHmsRm0a_cb4gMZot0s9YkS4ppKVJq52wlZlGuv-0KnFRqEr1v3fJYYPZyM_ks-P_qyTMfMPmCOWa4SDMz_edlq3W6g-ILEb8Xt12TmYLsMOPUrlZ4gUYC31syRXS_oGDR8DcGwS-tHlaxsJ30f4QkgWMz2gD0fLHhxxG6iY7Q");
        params.put("redirect_uri", REDIRECT_URI);
        String str = RestApiUtil.send(FB_GRAPH_URI + "/v15.0/oauth/access_token", params);
        Map map = JsonUtils.fromStringToMap(str);
        System.out.println(str);
        String accessToken = (String) map.get("access_token");
        System.out.println(accessToken);
    }
}
