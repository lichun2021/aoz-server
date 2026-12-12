package com.camelgames.doomsdayserver.race.callback;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AlliRaceWarStatus;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsSync;
import com.camelgames.doomsdayserver.race.AlliVsDataManager;
import com.camelgames.doomsdayserver.race.bean.AlliVs;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.AlliVsActivityManager;

public class AlliVsSyncCallbackEvent extends AlliVsServerCallbackEvent {

    public static Class<RPCAlliVsSync.Response> clazz = RPCAlliVsSync.Response.class;

    private RPCAlliVsSync.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCAlliVsSync.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCAlliVsSync-res:" + response);
        if (this.response.success) {
            AlliVs war = AlliVsDataManager.instance.getAllivsMap().get(this.response.warId);
            if (war != null) {
                war.setApplyTime(this.response.applyTime);
                war.setFight32Time(this.response.fight32Time);
                war.setFight16Time(this.response.fight16Time);
                war.setFight8Time(this.response.fight8Time);
                war.setFight4Time(this.response.fight4Time);
                war.setFight2Time(this.response.fight2Time);
                war.setFight1Time(this.response.fight1Time);
                war.setWinAllianceId(this.response.winAllianceId);
                war.setWinFullName(this.response.winFullName);
                war.setWinShortName(this.response.winShortName);
                war.setWinServerId(this.response.winServerId);
                war.setStage(IdEnum.get(AlliRaceWarStatus.class, this.response.warStage));
                war.setFinishedTime(this.response.finishedTime);

                AlliVsActivityManager.instance.syncAct(this.response.warId, war.getStage());
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.warId;
    }

}