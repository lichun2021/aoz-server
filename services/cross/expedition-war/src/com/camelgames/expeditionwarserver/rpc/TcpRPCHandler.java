package com.camelgames.expeditionwarserver.rpc;

import org.apache.mina.core.service.IoHandler;
import org.apache.mina.core.session.IdleStatus;
import org.apache.mina.core.session.IoSession;

import com.camelgames.expeditionwarserver.Bootstrap;
import com.camelgames.expeditionwarserver.service.LoggerService;
import com.camelgames.expeditionwarserver.world.WorldServerManager;
import com.camelgames.doomsdayserver.ServerProtocol;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossServerHeartBeat;

public class TcpRPCHandler implements IoHandler {
    @Override
    public void sessionCreated(IoSession session) throws Exception {

    }

    @Override
    public void sessionOpened(IoSession session) throws Exception {
        if (!Bootstrap.isStarted()) {
            session.close(true);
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
                Integer serverId = (Integer) session.getAttribute(ServerProtocol.server_id);
                Integer connectorId = (Integer) session.getAttribute(ServerProtocol.connecter_id);
                if (serverId != null && connectorId != null) {
                    WorldServerManager.getInstance().setOffline(serverId, connectorId);
                } else {
                    LoggerService.info("session close {}", session.getId());
                }
                context.end();
            } catch (Throwable e) {
                e.printStackTrace();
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
        LoggerService.error("tcp error ", new RuntimeException(cause));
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
    	if(message.getClass().getName() == RPCCrossServerHeartBeat.Response.class.getName()) {
        	LoggerService.debug("TcpRPCHandler messageSend calss:{},msg :{}",message.getClass().getName(),message.toString());
        }
    }

    @Override
    public void inputClosed(IoSession session) throws Exception {

    }
}
