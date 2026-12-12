package com.camelgames.robot.player.tcp;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.robot.player.PlayerInfo;
import com.camelgames.robot.player.reqmsg.ServerTcpMsg;
import com.camelgames.robot.player.reqmsg.SessionClosed;
import com.camelgames.robot.player.reqmsg.SessionException;
import org.apache.mina.core.service.IoHandlerAdapter;
import org.apache.mina.core.session.IoSession;

public class PlayerTcpHandler extends IoHandlerAdapter {
    private IoSession session;
    private PlayerInfo player;

    public PlayerTcpHandler(PlayerInfo player) {
        this.player = player;
    }

    @Override
    public void sessionOpened(IoSession session) throws Exception {
        this.session = session;
    }

    @Override
    public void messageReceived(IoSession session, Object message) throws Exception {
        this.player.getActor().getContext().getSelf().tell(new ServerTcpMsg((ResponseMessage) message));
    }

    @Override
    public void sessionClosed(IoSession session) throws Exception {
        session.close(true);
        this.player.getActor().getContext().getSelf().tell(new SessionClosed("sessionClosed", null));
    }

    @Override
    public void exceptionCaught(IoSession session, Throwable cause) throws Exception {
        super.exceptionCaught(session, cause);

        this.player.getActor().getContext().getSelf().tell(new SessionException("exceptionCaught", cause));
    }

}
