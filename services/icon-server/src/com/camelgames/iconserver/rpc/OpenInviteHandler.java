package com.camelgames.iconserver.rpc;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;

import com.camelgames.iconserver.service.LoggerService;
import com.camelgames.tools.MathUtils;

public class OpenInviteHandler extends HttpServlet {
    private static final long serialVersionUID = -6720899753937067688L;
    private final static String androidUrl = "https://app.appsflyer.com/com.camelgames.superking?pid=91ava_int&c=test &clickid={clickid}";
    private final static String iosUrl = "https://app.appsflyer.com/id1071744151?pid=91ava_int&c=test&clickid={clickid}";

    public void doPost(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {
        doGet(pRequest, pResponse);
    }

    public void doGet(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {
        boolean isIOSdevice = isIOSDevice(pRequest);
        try {
            String invitorIdStr = pRequest.getParameter("camel_u_id");
            long invitorUserId = 0;
            if (!StringUtils.isEmpty(invitorIdStr)) {
                invitorUserId = MathUtils.parseLong(invitorIdStr);
            } else {
                LoggerService.debug("inviteUrl no userId agent:" + pRequest.getHeader("User-Agent"));
            }

            String currentUrl = androidUrl;
            if (isIOSdevice) {
                currentUrl = iosUrl;
            }

            if (invitorUserId > 0) {
                currentUrl = currentUrl + "&camel_u_id=" + invitorUserId;
            }
            pResponse.sendRedirect(currentUrl);
        } catch (Exception e) {
            if (isIOSdevice) {
                pResponse.sendRedirect(iosUrl);
            } else {
                pResponse.sendRedirect(androidUrl);
            }
            e.printStackTrace();
        }
    }

    public boolean isIOSDevice(HttpServletRequest request) {
        boolean isIos = false;
        String[] mobileAgents = { "iPhone", "iPod", "iPad" };
        if (request.getHeader("User-Agent") != null) {
            for (String mobileAgent : mobileAgents) {
                if (request.getHeader("User-Agent").toLowerCase().indexOf(mobileAgent) >= 0) {
                    isIos = true;
                    break;
                }
            }
        }
        return isIos;
    }

}
