package com.camelgames.robot.fsm2.tcp.handler;

import akka.actor.ActorRef;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.robot.fsm2.model.fsm.User;
import com.camelgames.robot.fsm2.model.fsm.event.Response;
import org.apache.mina.core.service.IoHandlerAdapter;
import org.apache.mina.core.session.IoSession;

public class UserHandler extends IoHandlerAdapter {

    private IoSession session;
    private final ActorRef userRef;
    // private User user;

    public UserHandler(ActorRef userRef) {
        this.userRef = userRef;
    }

    @Override
    public void sessionOpened(IoSession session) throws Exception {
        this.session = session;
    }

    @Override
    public void sessionClosed(IoSession session) throws Exception {
        session.close(true);
    }

    @Override
    public void messageReceived(IoSession session, Object message) throws Exception {
        if (message instanceof RequestMessage) {
            this.userRef.tell(new Response((RequestMessage) message, this.userRef), this.userRef);
        } else {
            this.userRef.tell(new Response((ResponseMessage) message, this.userRef), this.userRef);
        }
    }

    @Override
    public void exceptionCaught(IoSession session, Throwable cause) throws Exception {
        System.err.println(cause.getMessage());
    }
    
}
