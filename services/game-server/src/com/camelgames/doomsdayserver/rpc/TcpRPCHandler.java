package com.camelgames.doomsdayserver.rpc;

import org.apache.mina.core.service.IoHandler;
import org.apache.mina.core.session.AbstractIoSession;
import org.apache.mina.core.session.IdleStatus;
import org.apache.mina.core.session.IoSession;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.ServerProtocol;
import com.camelgames.doomsdayserver.nppa.schedule.LoadNppaLogEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class TcpRPCHandler implements IoHandler {
    @Override
    public void sessionCreated(IoSession session) throws Exception {

    }

    @Override
    public void sessionOpened(IoSession session) throws Exception {
        if (!Bootstrap.isStarted()) {
            session.close(true);
            ((AbstractIoSession) session).suspendRead();
            LoggerService.info("session open failed when not started {} {}", session.getId(), session);
        } else {
            LoggerService.info("session opened {} {}", session.getId(), session);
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
                Long userId = (Long) session.getAttribute(ServerProtocol.key);
                if (userId != null && WorldUserManager.getInstance().isLocalUser(userId)) {
                    WorldUserManager.getInstance().setOffline(userId);
                } else {
                    LoggerService.info("session closed {} ", session.getId());
                }
                context.end();
            } catch (Throwable e) {
                LoggerService.error("session close failed!", e);
                context.fail();
            } finally {
                context.clear();
            }
        } else {
            LoggerService.info("session duplicate closed {} ", session.getId());
        }
    }

    @Override
    public void sessionIdle(IoSession session, IdleStatus status) throws Exception {

    }

    @Override
    public void exceptionCaught(IoSession session, Throwable cause) throws Exception {
        LoggerService.tcperror("tcp error ", new RuntimeException(cause));
    }

    @Override
    public void messageReceived(IoSession session, Object message) throws Exception {
        if (!Bootstrap.isStarted()) {
            LoggerService.info("message process failed when not started {} {}", session.getId(), session);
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
    	LoadNppaLogEvent.setOffline(session.getId());
    }
}
