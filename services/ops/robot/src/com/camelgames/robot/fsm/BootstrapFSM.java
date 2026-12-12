package com.camelgames.robot.fsm;

import akka.actor.AbstractFSM;
import com.camelgames.robot.fsm.message.system.StartLogin;

public class BootstrapFSM extends AbstractFSM<BootstrapFSM.ClientState, BootstrapFSM.Data> {

    public enum ClientState {
        idle,
        run
    }

    public class Data {
        
    }

    {
        startWith(ClientState.idle, new Data());
        when(ClientState.idle, matchEvent(StartLogin.class, (msg, data) -> {
            return goTo(ClientState.run);
        }));
        when(ClientState.run, matchEvent(StartLogin.class, (msg, data) -> {
            return goTo(ClientState.run);
        }));
        initialize();
    }
}
