package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.manager.DeclareMailManager;
import com.camelgames.doomsdayserver.cross.schedule.SendReminderMailEvent;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCGSCrossWarDeclare;
import com.camelgames.doomsdayserver.service.AlliBattleFlagService;
import com.camelgames.doomsdayserver.service.LoggerService;

public class GSCrossWarDeclareCallBack extends CrossCallbackEvent {

    public static Class<RPCGSCrossWarDeclare.Response> clazz = RPCGSCrossWarDeclare.Response.class;

    private RPCGSCrossWarDeclare.Response response;

    @Override
    public void exec() {
        LoggerService.debug("RPCGSCrossWarDeclare-res:" + response);
        try {
            AlliBattle war = AlliBattleDataManager.instance.updateAlliBattle(this.response.declareId);
            if (war != null) {
                AlliBattleFlagService.instance.createAllianceFlag(war);

                DeclareMailManager.sendDeclareMail(war.getId());
                SendReminderMailEvent.submitEvent(war.getId(), war.getDeclareTime());
            } else {
                LoggerService.debug("RPCGSCrossWarDeclare-res: war " + this.response.declareId + " is null");
            }
        } catch (Exception e) {
            LoggerService.error(this.getClass().getSimpleName() + e.getMessage());
        }
    }

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCGSCrossWarDeclare.Response) message;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.declareId;
    }

}
