package com.camelgames.robot.fsm2.model.fsm.event;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.robot.configs.WarriorConfManager;
import com.camelgames.robot.fsm2.model.fsm.data.Reply;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

public abstract class UserCommand extends Controller implements Command {

    public abstract void exec(UserData user);

    public Reply reply(String message) {
        return new Reply(this.getClass(), message);
    }

    public List<Integer> prepareTroopSoldiers(List<Integer> soldiers, int limit) {
        Map<Integer, Integer> autoSoldiers = Maps.newHashMap();
        int popu = 0;
        for (int i = 0; i < soldiers.size(); i += 2) {
            Integer gid = soldiers.get(i);
            Integer cnt = soldiers.get(i + 1);
            int warriorPopulation = WarriorConfManager.getInstance().getWarriorPopulation(gid);
            int c0 = 0;
            for (c0 = 0; c0 < cnt; c0++) {
                popu += warriorPopulation;
                if (popu >= limit) {
                    break;
                }
            }
            autoSoldiers.put(gid, c0);
            if (popu >= limit) {
                break;
            }
        }
        return GameUtility.convertMapToIntList(autoSoldiers);
    }
}
