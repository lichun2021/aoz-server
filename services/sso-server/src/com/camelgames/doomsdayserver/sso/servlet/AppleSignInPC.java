package com.camelgames.doomsdayserver.sso.servlet;

import com.camelgames.doomsdayserver.sso.rpc.RequestContext;
import com.camelgames.doomsdayserver.sso.service.AccountService;
import com.camelgames.doomsdayserver.sso.service.LoggerService;
import com.camelgames.doomsdayserver.sso.utils.AppleRestApiUtil;
import com.google.common.collect.Maps;
import org.apache.commons.io.IOUtil;
import org.apache.commons.lang.StringUtils;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.Map;

public class AppleSignInPC extends HttpServlet {

    private static final long serialVersionUID = -6245240334626096677L;

    private static final String KEY_ID = "KYXUUZPBYT";
    private static final String TEAM_ID = "L3HCLJTRG7";
    private static final String CLIENT_ID = "com.camelgames.aoz.ios.web";
    private static final String KEY_VALUE = "MIGTAgEAMBMGByqGSM49AgEGCCqGSM49AwEHBHkwdwIBAQQgBwiXi0aE9LLNcKVvanT+1LMhKwTYr31HpU6pQI8Q1XSgCgYIKoZIzj0DAQehRANCAAS6hauNrHl1BO3U4dD29t50x5yofsHfkn3xEoj74m6NgEqcAct+Bg3bTamZoYWaSdGDgt2NbrTDodKi3ca7V9Ns";


    public void doPost(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {
        doGet(pRequest, pResponse);
    }

    public void doGet(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {
        RequestContext context = RequestContext.newInstance();
        pRequest.setAttribute("logName", "AppleSignIn_pc");
        context.setHttpRequest(pRequest);
        InputStream is = null;
        String contentStr = null;
        PrintWriter out = pResponse.getWriter();
        try {
            context.begin();
            is = pRequest.getInputStream();
            contentStr = IOUtil.toString(is, "utf-8");
            LoggerService.debug("AppleSignInPC contentStr : {}", contentStr);
            Map<String, String> params = getParams(contentStr);
            LoggerService.debug("AppleSignInPC : {}", params.toString());
            AppleRestApiUtil util = new AppleRestApiUtil(CLIENT_ID, TEAM_ID, KEY_ID, KEY_VALUE);
            String idToken = "";
            if (params.containsKey("id_token")) {
                idToken = params.get("id_token");
                LoggerService.debug("AppleSignInPC refreshToken {}", idToken);
            } else if (params.containsKey("code")) {
                String code = params.get("code");
                idToken = util.generateToken(code);
                LoggerService.debug("AppleSignInPC generateToken {}", idToken);
            }
            if (!StringUtils.isEmpty(idToken)) {
                LoggerService.debug("AppleSignInPC idToken : " + idToken);

                String nonce = util.phaseNonce(idToken);
                LoggerService.debug("AppleSignInPC phaseNonce : " + nonce);
                AccountService.instance.addUserPCToken(Long.valueOf(nonce), "appsi", idToken);
                out.print("Login Success");
            } else {
                out.print("Login Failed");
            }
            context.end();
        } catch (Exception e) {
            LoggerService.error("AppleSignInPC error " + contentStr, e);
            out.print("Login Failed");
        } finally {
            out.flush();
        }
    }

    private Map<String, String> getParams(String content) {
        Map<String, String> map = Maps.newHashMap();
        String[] cts = content.split("&");
        for (String ct : cts) {
            String[] params = ct.split("=");
            if (params.length == 2) {
                map.put(params[0], params[1]);
            }
        }
        return map;
    }
}
