package com.camelgames.slg.gmtools;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.camelgames.api.RPCServer;
import com.camelgames.tools.ApplicationBeanFactory;

@SuppressWarnings("serial")
public class RPCGateway extends HttpServlet {

    RPCServer rpcServer = null;

    public void doPost(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {
        doGet(pRequest, pResponse);
    }

    public void doGet(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {

        if (rpcServer == null) {
            rpcServer = (RPCServer) ApplicationBeanFactory.getBean("rpcserver");
        }
        rpcServer.execute(pRequest, pResponse);
    }
}
