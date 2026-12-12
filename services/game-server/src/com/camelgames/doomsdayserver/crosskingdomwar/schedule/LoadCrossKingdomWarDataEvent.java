package com.camelgames.doomsdayserver.crosskingdomwar.schedule;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarDataManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarDbToolManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarMailManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarOpenServerManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarTickerService;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarTimeManager;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServer;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServerExt;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Sets;

public class LoadCrossKingdomWarDataEvent extends ScheduleEvent {

    @Override
    public void exec() {
        LoggerService.debug("LoadCrossKingdomWarDataEvent load war server");
        CrossKingdomWarOpenServerManager.instance.loadWarServer();
        LoggerService.debug("LoadCrossKingdomWarDataEvent load server");
        CrossKingdomWarDataManager.instance.loadServer();
        LoggerService.debug("LoadCrossKingdomWarDataEvent load server conf");
        CrossKingdomWarDataManager.instance.loadServerConf();
        LoggerService.debug("LoadCrossKingdomWarDataEvent load war");
        CrossKingdomWarDataManager.instance.loadWar();
        LoggerService.debug("LoadCrossKingdomWarDataEvent clear alliance map");
        CrossKingdomWarDataManager.instance.clearAllianceMap();
        LoggerService.debug("LoadCrossKingdomWarDataEvent update failys in def svr");
        updateCrossWarFamilysInDefSvr();
        LoggerService.debug("LoadCrossKingdomWarDataEvent update cross server");
        updateCrossServer();
        LoggerService.debug("LoadCrossKingdomWarDataEvent check mail");
        CrossKingdomWarMailManager.instance.checkWar();
        LoggerService.debug("LoadCrossKingdomWarDataEvent check ticker");
        CrossKingdomWarTickerService.instance.checkWar();
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    private void updateCrossWarFamilysInDefSvr() {
        for (CrossKingdomWar war : CrossKingdomWarDataManager.instance.getWarMap().values()) {
            if (war.isDefSvrInWar()) {
                if (ConstantConfig.openCrossKingdomWarDebug || Time.nowLong() <= war.getStartTime() - GlobalConf.instance.getKingdomCrossWarPreviewTime() + 5 * Time.Minute) {
                    List<Long> atks = CrossKingdomWarService.instance.getKingFamilys(war.getAttackServerId());
                    if (!isCollectionEquals(atks, war.getAttackAlliance())) {
                        war.setAttackAlliance(atks);
                        CrossKingdomWarDataManager.instance.updateWar(war);
                    }
                    List<Long> defs = CrossKingdomWarService.instance.getKingFamilys(war.getDefendServerId());
                    if (!isCollectionEquals(defs, war.getDefendAlliance())) {
                        war.setDefendAlliance(defs);
                        CrossKingdomWarDataManager.instance.updateWar(war);
                    }
                }
            }
        }
    }

    private boolean isCollectionEquals(Collection<Long> l1, Collection<Long> l2) {
        Set<Long> s1 = Sets.newHashSet(l1);
        Set<Long> s2 = Sets.newHashSet(l2);
        return Sets.difference(s1, s2).size() == 0 && Sets.difference(s2, s1).size() == 0;
    }

    private void updateCrossServer() {
        JdbcDBTool crossDbTool = CrossKingdomWarDbToolManager.instance.getDbTool();

        CrossKingdomServer svr = CrossKingdomWarDataManager.instance.findServer(ConstantConfig.server_id);
        if (svr == null) {
            svr = new CrossKingdomServer();
            svr.setId(ConstantConfig.server_id);
            KingdomInfo lastKing = CrossKingdomWarService.instance.getLastKingdomInfo(ConstantConfig.server_id);
            if (lastKing != null) {
                svr.setKingdomAllianceId(lastKing.getAllianceId());
                svr.setKingdomName(lastKing.getKingdomName());
                svr.setKingdomFlag(lastKing.getKingdomFlag());
                svr.setKingId(lastKing.getId());
                svr.setKingName(lastKing.getKingName());
            }
            WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(svr.getKingdomAllianceId());
            if (wa != null) {
                svr.setKingAlliPower(wa.getPower());
            }
            crossDbTool.save(svr);
        } else {
            CrossKingdomServer newSvr = new CrossKingdomServer();
            newSvr.setId(ConstantConfig.server_id);
            KingdomInfo lastKing = CrossKingdomWarService.instance.getLastKingdomInfo(ConstantConfig.server_id);
            if (lastKing != null) {
                newSvr.setKingdomAllianceId(lastKing.getAllianceId());
                newSvr.setKingdomName(lastKing.getKingdomName());
                newSvr.setKingdomFlag(lastKing.getKingdomFlag());
                newSvr.setKingId(lastKing.getId());
                newSvr.setKingName(lastKing.getKingName());
                WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(svr.getKingdomAllianceId());
                if (wa != null) {
                    newSvr.setKingAlliPower(wa.getPower());
                }
            }

            if (!svr.equals(newSvr)) {
                svr.setKingdomAllianceId(newSvr.getKingdomAllianceId());
                svr.setKingdomName(newSvr.getKingdomName());
                svr.setKingdomFlag(newSvr.getKingdomFlag());
                svr.setKingId(newSvr.getId());
                svr.setKingName(newSvr.getKingName());
                svr.setKingAlliPower(newSvr.getKingAlliPower());
                crossDbTool.update(svr);
            }
        }
        long serverOpenTime = ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second;
        boolean openCrossWar = serverOpenTime > 0 && Time.nowLong() >= serverOpenTime + GlobalConf.instance.getKingdomCrossWarOpenWeek() * Time.Week
                && CrossKingdomWarOpenServerManager.instance.getServers().contains(ConstantConfig.server_id);
        CrossKingdomServerExt svrExt = CrossKingdomWarDataManager.instance.findServerExt(ConstantConfig.server_id);
        if (svrExt == null) {
            svrExt = new CrossKingdomServerExt();
            svrExt.setId(ConstantConfig.server_id);
            svrExt.setOpenCrossWar(false);
            svrExt.setLoopStartTime(CrossKingdomWarTimeManager.getInitLoopStartTime());
            crossDbTool.save(svrExt);
        } else {
            // 满足远征条件（开服周数）的服务器，在当个周期不参加远征战斗，下一个周期再开始加入参战列表。
            if (openCrossWar && !svrExt.isOpenCrossWar()) {
                svrExt.setOpenCrossWar(openCrossWar);
                svrExt.setXp(CrossKingdomWarService.instance.getXp());
                crossDbTool.update(svrExt);
            }
        }
    }

}
