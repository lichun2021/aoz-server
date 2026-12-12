package com.camelgames.activityserver.api;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.camelgames.tools.ApplicationBeanFactory;

public class RequestGateway extends HttpServlet {
    private static final long serialVersionUID = 4419295109628634306L;

    Logger log = LoggerFactory.getLogger(RequestGateway.class);
    JSONRPCHandler rpcHandler = null;

    public void doPost(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {
        doGet(pRequest, pResponse);
    }

    public void doGet(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {
        pRequest.getContextPath();
        if (rpcHandler == null) {
            rpcHandler = (JSONRPCHandler) ApplicationBeanFactory.getBean("rpcHandler");
        }
        rpcHandler.execute(pRequest, pResponse);
    }

}
