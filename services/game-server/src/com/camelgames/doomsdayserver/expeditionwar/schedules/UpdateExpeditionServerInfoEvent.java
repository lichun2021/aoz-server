package com.camelgames.doomsdayserver.expeditionwar.schedules;

import java.util.List;

import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarDbToolManager;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionServerInfo;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class UpdateExpeditionServerInfoEvent extends ScheduleEvent {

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

        long kingId = KingdomService.instance.getCurrentKingId();
        String kingAlli = "";
        if (kingId != UserInfo.NO_USER) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(kingId);
            if (wu != null && wu.hasAlliance()) {
                WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(wu.getAllianceId());
                if (wa != null) {
                    kingAlli = wa.getShortName();
                }
            }
        }

        ExpeditionServerInfo svr = ExpeditionWarDbToolManager.instance.getWriteDbTool().get(ExpeditionServerInfo.class, ConstantConfig.server_id);
        if (svr == null) {
            svr = new ExpeditionServerInfo();
            svr.setId(ConstantConfig.server_id);
            svr.setKingdomName(serverInfo.kingdomName);
            svr.setKingdomFlag(serverInfo.flagIcon);
            svr.setKingName(serverInfo.kingName);
            svr.setKingAlliPower(top10Power);
            svr.setShortName(kingAlli);
            ExpeditionWarDbToolManager.instance.getWriteDbTool().save(svr);
        } else {
            svr.setKingdomName(serverInfo.kingdomName);
            svr.setKingdomFlag(serverInfo.flagIcon);
            svr.setKingName(serverInfo.kingName);
            svr.setKingAlliPower(top10Power);
            svr.setShortName(kingAlli);
            ExpeditionWarDbToolManager.instance.getWriteDbTool().update(svr);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
