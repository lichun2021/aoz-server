package com.camelgames.doomsdayserver.spacewar;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewServerSimple;
import com.camelgames.doomsdayserver.spacewar.bean.RevengeEnemy;
import com.camelgames.doomsdayserver.spacewar.bean.RevengeWar;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class RevengeWarService {

    public static RevengeWarService instance = new RevengeWarService();

    public SpaceWar getRevengeWar() {
        //        long now = Time.nowLong();
        //        for (SpaceWar war : SpaceWarDataManager.instance.getWarMap().values()) {
        //            if (war.getFinishTime() <= now && now <= war.getFinishTime() + GlobalConf.instance.getStRevengeTime() * Time.Second) {
        //                return war;
        //            }
        //        }
        return null;
    }

    public List<ViewServerSimple> queryRevengeEnemyList() {
        Map<Integer, ViewServerSimple> ret = Maps.newHashMap();
        List<RevengeWar> list1 = SpaceWarDbToolManager.instance.findRevengeWars();
        for (RevengeWar l : list1) {
            int svrId = l.getAttackServer() == ConstantConfig.server_id ? l.getDefendServer() : l.getAttackServer();
            ViewServerSimple view = SpaceWarDataManager.instance.createViewServerSimple(svrId);
            if (l.getAttackServer() == ConstantConfig.server_id) {
                view.revengeTime = (int) (l.getStartTime() / Time.Second);
                view.applied = 1;
            }
            ret.put(svrId, view);
        }

        List<RevengeEnemy> list2 = SpaceWarDbToolManager.instance.findRevengeEnemys();
        for (RevengeEnemy l : list2) {
            if (ret.containsKey(l.getDefendServer()))
                continue;
            ViewServerSimple view = SpaceWarDataManager.instance.createViewServerSimple(l.getDefendServer());
            ret.put(l.getDefendServer(), view);
        }
        return Lists.newArrayList(ret.values());
    }

}
