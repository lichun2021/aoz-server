package com.camelgames.doomsdayserver.cross;

import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceExt;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;

public class AlliBattleRankBoardManager {

    public static AlliBattleRankBoardManager instance = new AlliBattleRankBoardManager();

    private List<Long> orders = Lists.newArrayList();
    private List<ViewAlliance> top100 = Lists.newArrayList();

    public void load() {
        List<Long> newOrders = AlliBattleDBToolManager.instance.getReadDbTool().getJdbcTemplate().queryForList("select id from " + CrossAllianceExt.EntryTableName + " order by score desc , id asc",
                Long.class);

        List<ViewAlliance> newTop100 = Lists.newArrayList();
        int rank = 1;
        List<Map> resultMap = AlliBattleDBToolManager.instance.getReadDbTool().getList(
                "select a.id as id, a.name n, a.short_name as sn, a.flag as f, a.custom_flag as cf, a.custom_flag_effect as cfe, a.server_id as sv, e.score as s from " + CrossAlliance.EntryTableName
                        + " a, " + CrossAllianceExt.EntryTableName + " e where a.id=e.id order by e.score desc , e.id asc limit 100;", new Object[] {});
        for (Map row : resultMap) {
            ViewAlliance view = new ViewAlliance();
            view.id = ((Number) row.get("id")).longValue();
            view.shortName = row.get("sn").toString();
            view.name = row.get("n").toString();
            view.flag = getAllianceCustomFlagStr(row.get("f").toString(), ((Number) row.get("cf")).longValue(), ((Number) row.get("cfe")).intValue());
            view.serverId = ((Number) row.get("sv")).intValue();
            view.crossWarRank = rank;
            view.crossWarScore = ((Number) row.get("s")).intValue();

            newTop100.add(view);
            rank++;
        }

        orders = newOrders;
        top100 = newTop100;
    }

    public String getAllianceCustomFlagStr(String flag, long customFlag, int customFlagEffect) {
        if (customFlag != AllianceInfo.NoCustomFlag) {
            int flagEffect = customFlagEffect == AllianceInfo.NoCustomFlagEffect ? AllianceInfo.DefaultFlagEffect : customFlagEffect;
            return flag + ";" + customFlag + "," + flagEffect;
        }
        return flag;
    }

    public int getAlliRank(long allianceId) {
        if (orders.contains(allianceId)) {
            return orders.indexOf(allianceId) + 1;
        }
        return -1;
    }

    public List<ViewAlliance> top100() {
        return this.top100;
    }

    public List<Long> getOrders() {
        return orders;
    }


}
