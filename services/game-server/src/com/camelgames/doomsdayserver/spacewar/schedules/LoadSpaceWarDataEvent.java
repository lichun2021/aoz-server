package com.camelgames.doomsdayserver.spacewar.schedules;

import java.util.List;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarDataManager;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.spacewar.SpaceWarDataManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarDbToolManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarOpenServerManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarTickerService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarTimeManager;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServer;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServerExt;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.storage.mysql.JdbcDBTool;

public class LoadSpaceWarDataEvent extends ScheduleEvent {

    @Override
    public void exec() {
        LoggerService.debug("LoadCrossKingdomWarDataEvent load server conf in space war data event!");
        CrossKingdomWarDataManager.instance.loadServerConf();

        LoggerService.debug("LoadSpaceWarDataEvent load server");
        SpaceWarDataManager.instance.loadServer();
        LoggerService.debug("LoadSpaceWarDataEvent load server ext");
        SpaceWarDataManager.instance.loadServerExt();
        LoggerService.debug("LoadSpaceWarDataEvent load war server");
        SpaceWarOpenServerManager.instance.loadWarServer();
        LoggerService.debug("LoadSpaceWarDataEvent check war");
        SpaceWarTickerService.instance.checkWar();
        LoggerService.debug("LoadSpaceWarDataEvent update server");
        updateSpaceServer();
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    private void updateSpaceServer() {
        if (!Bootstrap.isStarted())
            return;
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

        long top100Power = SpaceWarService.instance.getTop100UserPower();

        JdbcDBTool spaceDbTool = SpaceWarDbToolManager.instance.getDbTool();

        SpaceServer svr = SpaceWarDataManager.instance.findServer(ConstantConfig.server_id);
        if (svr == null) {
            svr = new SpaceServer();
            svr.setId(ConstantConfig.server_id);
            svr.setKingdomName(serverInfo.kingdomName);
            svr.setKingdomFlag(serverInfo.flagIcon);
            svr.setKingName(serverInfo.kingName);
            svr.setKingAlliPower(top10Power);
            svr.setTop100(top100Power);
            spaceDbTool.save(svr);
        } else {
            SpaceServer newSvr = new SpaceServer();
            newSvr.setId(ConstantConfig.server_id);
            newSvr.setKingdomName(serverInfo.kingdomName);
            newSvr.setKingdomFlag(serverInfo.flagIcon);
            newSvr.setKingName(serverInfo.kingName);
            newSvr.setKingAlliPower(top10Power);
            newSvr.setTop100(top100Power);

            if (!svr.equals(newSvr)) {
                svr.setKingdomName(newSvr.getKingdomName());
                svr.setKingdomFlag(newSvr.getKingdomFlag());
                svr.setKingName(newSvr.getKingName());
                svr.setKingAlliPower(newSvr.getKingAlliPower());
                svr.setTop100(top100Power);
                spaceDbTool.update(svr);
            }
        }

        long loopStartTime = SpaceWarTimeManager.getInitLoopStartTime();
        boolean openCrossWar = SpaceWarOpenServerManager.instance.getServers().contains(ConstantConfig.server_id);
        SpaceServerExt svrExt = SpaceWarDataManager.instance.findServerExt(ConstantConfig.server_id);
        if (svrExt == null) {
            svrExt = new SpaceServerExt();
            svrExt.setId(ConstantConfig.server_id);
            svrExt.setOpen(false);
            svrExt.setLoopStartTime(loopStartTime);
            spaceDbTool.save(svrExt);
        }
        if (!svrExt.isOpen() && openCrossWar) {
            svrExt.setOpen(openCrossWar);
            spaceDbTool.update(svrExt);
        }
    }

}
