package com.camelgames.crossmineserver.rpc;

import org.apache.mina.core.service.IoHandler;
import org.apache.mina.core.session.IdleStatus;
import org.apache.mina.core.session.IoSession;

import com.camelgames.ServerProtocol;
import com.camelgames.crossmineserver.Bootstrap;
import com.camelgames.crossmineserver.service.CrossMineLoggerService;
import com.camelgames.crossmineserver.service.ServerConnectionManager;

public class TcpRPCHandler implements IoHandler {
    @Override
    public void sessionCreated(IoSession session) throws Exception {

    }

    @Override
    public void sessionOpened(IoSession session) throws Exception {
        if (!Bootstrap.isStarted()) {
            session.close(true);
            CrossMineLoggerService.info("session open failed when not started {} {}", session.getId(), session);
        } else {
            CrossMineLoggerService.info("session opened {} {}", session.getId(), session);
        }
    }

    @Override
    public void sessionClosed(IoSession session) throws Exception {
        Boolean callClosed = (Boolean) session.getAttribute("callClosed");

        if (callClosed == null || !callClosed) {
            session.setAttribute("callClosed", true);
            if (!Bootstrap.isStarted()) {
                return;
            }
            RequestContext context = RequestContext.newInstance();
            try {
                context.begin();
                Integer serverId = (Integer) session.getAttribute(ServerProtocol.key);
                if (serverId != null) {
                    ServerConnectionManager.instance.setOffline(serverId);
                } else {
                    CrossMineLoggerService.info("session close {}", session.getId());
                }
                context.end();
            } catch (Throwable e) {
                e.printStackTrace();
                context.fail();
            } finally {
                context.clear();
            }
        } else {
            CrossMineLoggerService.info("session duplicate closed {} ", session.getId());
        }
    }

    @Override
    public void sessionIdle(IoSession session, IdleStatus status) throws Exception {

    }

    @Override
    public void exceptionCaught(IoSession session, Throwable cause) throws Exception {
        CrossMineLoggerService.error("tcp error ", new RuntimeException(cause));
    }

    @Override
    public void messageReceived(IoSession session, Object message) throws Exception {
        if (!Bootstrap.isStarted()) {
            CrossMineLoggerService.info("message process failed when not started {} {}", session.getId(), session);
        }
        RequestContext context = (RequestContext) message;
        context.setIoSession(session);
        RequestProcessor.getInstance().processRequest(context);
    }

    @Override
    public void messageSent(IoSession session, Object message) throws Exception {

    }

    @Override
    public void inputClosed(IoSession session) throws Exception {

    }
}
