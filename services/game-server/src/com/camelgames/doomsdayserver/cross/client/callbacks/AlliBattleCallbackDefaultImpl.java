package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.service.LoggerService;

public abstract class AlliBattleCallbackDefaultImpl extends CrossCallbackEvent {

    protected AlliBattleResponseMessage message;
    protected ResponseMessage errorMessage;

    @Override
    public void init(ResponseMessage message) {
        if (message instanceof AlliBattleResponseMessage) {
            this.message = (AlliBattleResponseMessage) message;
            checkCrossSendTimeSlow(this.message);
        } else {
            this.errorMessage = message;
        }
    }

    @Override
    public void exec() {
        if (message != null) {
            commitToSend(message);
        } else {
            if (errorMessage != null) {
                LoggerService.debug("error response callback :{}", errorMessage);
            }
        }

    }

}
