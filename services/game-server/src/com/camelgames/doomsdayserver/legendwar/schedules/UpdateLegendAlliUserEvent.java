package com.camelgames.doomsdayserver.legendwar.schedules;

import java.util.List;

import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.legendwar.LegendWarDataManager;
import com.camelgames.doomsdayserver.legendwar.LegendWarDbToolManager;
import com.camelgames.doomsdayserver.legendwar.bean.LegendServerInfo;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;

public class UpdateLegendAlliUserEvent extends ScheduleEvent {

    @Override
    public void exec() {
        if (Bootstrap.isStarted() && ConstantConfig.server_id > 0)
            updateServer();
    }

    private void updateServer() {
        ViewServerInfo serverInfo = GSService.instance.getServerInfo(ConstantConfig.server_id);
        if (serverInfo == null)
            return;
        long top10Power = 0l;
        List<RankUnit> topN = RankingManager.instance.get(RankInfoType.AlliancePower).topN(GlobalConf.instance.getStWarTopNAlli());
        for (RankUnit ru : topN) {
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(ru.getId());
            if (worldAlliance != null) {
                top10Power += worldAlliance.getPower();
            }
        }

        LegendServerInfo svr = LegendWarDataManager.instance.findServerInfo(ConstantConfig.server_id);
        if (svr == null) {
            svr = new LegendServerInfo();
            svr.setId(ConstantConfig.server_id);
            svr.setKingdomName(serverInfo.kingdomName);
            svr.setKingdomFlag(serverInfo.flagIcon);
            svr.setKingName(serverInfo.kingName);
            svr.setKingAlliPower(top10Power);
            LegendWarDbToolManager.instance.saveLegendServerInfo(svr);
        } else {
            svr.setKingdomName(serverInfo.kingdomName);
            svr.setKingdomFlag(serverInfo.flagIcon);
            svr.setKingName(serverInfo.kingName);
            svr.setKingAlliPower(top10Power);
            LegendWarDbToolManager.instance.updateLegendServerInfo(svr);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
