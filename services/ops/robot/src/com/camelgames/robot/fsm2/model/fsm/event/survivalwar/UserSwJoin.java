package com.camelgames.robot.fsm2.model.fsm.event.survivalwar;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWJoin;
import com.camelgames.robot.configs.ConfigManager;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import com.camelgames.robot.fsm2.model.fsm.event.UserCommand;

public class UserSwJoin extends UserCommand {
    @Override
    public void exec() {

    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(UserData data) {
        RPCSWJoin.Request request = new RPCSWJoin.Request();
        request.soldiers = prepareTroopSoldiers(data.getViewUser().army.soldiers, ConfigManager.getInstance().getSurvivalWarConstantConf().getSoldierMax());
        System.err.println("@@@UserSwJoin request.soldiers=" + GameUtility.convertListToString(request.soldiers));
        data.getTcp().sendMessage(this, request);
    }

}
