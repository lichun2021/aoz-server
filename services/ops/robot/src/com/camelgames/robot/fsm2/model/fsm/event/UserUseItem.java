package com.camelgames.robot.fsm2.model.fsm.event;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;

import java.util.Optional;

public class UserUseItem extends UserCommand {
    @Override
    public void exec() {

    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(UserData user) {
        long troopId = 0L;
        if (user.getViewUser().troops != null && !user.getViewUser().troops.isEmpty()) {
            Optional<ViewTroop> troop = user.getViewUser().troops.stream()
                    .filter(t -> t.scene == GameEnums.TroopScene.SurvivalWar.id() && t.status == GameEnums.TroopStatus.marching.id() && t.marchType == GameEnums.MarchType.attack.id())
                    .findFirst();
            if (troop.isPresent()) {
                troopId = troop.get().id;
            }
        } else if (user.getSwTroop() != null && !user.getSwTroop().isEmpty()) {
            Optional<ViewTroop> troop = user.getSwTroop().stream().findFirst();
            if (troop.isPresent()) {
                troopId = troop.get().id;
            }
        }
        RPCUseItem.Request request = new RPCUseItem.Request();
        request.gid = 67239999;
        request.count = 1;
        request.extData = Long.toString(troopId);
        request.useMojo = true;
        request.level = 1;
        user.getTcp().sendMessage(this, request);
    }
}
