package com.camelgames.doomsdayserver.race.callback;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.mail.AlliVsKickMail;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsKick;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;

public class AlliVsKickCallbackEvent extends AlliVsServerCallbackEvent {

    public static Class<RPCAlliVsKick.Response> clazz = RPCAlliVsKick.Response.class;

    private RPCAlliVsKick.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCAlliVsKick.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCAlliVsKick-res:" + response);
        if (response.success) {
            AlliVsKickMail mail = new AlliVsKickMail();
            mail.setUserId(response.innerReq.kickUserId);
            mail.setReceiver(response.innerReq.kickUserId);
            mail.setMailType(MailType.AlliVsKick);
            mail.setWarIndex(response.warIndex);
            mail.setWarGroup(response.warGroup);
            mail.setMaxServer(response.maxServer);
            mail.setMinServer(response.minServer);
            MailService.instance.createNewMail(mail);
        }
        this.commitToSend(response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
