package com.camelgames.doomsdayserver.spacewar;

import java.util.List;
import java.util.concurrent.ConcurrentMap;

import com.alipay.api.internal.util.StringUtils;
import com.camelgames.doomsdayserver.GameEnums.GameCountryFlag;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewServerSimple;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServer;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServerCycleGroup;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServerExt;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.google.common.collect.Maps;

public class SpaceWarDataManager {

    public static SpaceWarDataManager instance = new SpaceWarDataManager();

    private ConcurrentMap<Integer, SpaceServer> serverMap = Maps.newConcurrentMap();
    private ConcurrentMap<Integer, SpaceServerExt> serverExtMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, SpaceWar> warMap = Maps.newConcurrentMap();
    private SpaceServerCycleGroup cycleGroup = null;

    public void loadServer() {
        ConcurrentMap<Integer, SpaceServer> newServerMap = Maps.newConcurrentMap();
        List<SpaceServer> list = SpaceWarDbToolManager.instance.findAllServer();
        for (SpaceServer l : list) {
            newServerMap.put(l.getId(), l);
        }
        this.serverMap = newServerMap;
    }

    public void loadServerExt() {
        ConcurrentMap<Integer, SpaceServerExt> newServerExtMap = Maps.newConcurrentMap();
        List<SpaceServerExt> list = SpaceWarDbToolManager.instance.findAllServerExt();
        for (SpaceServerExt l : list) {
            newServerExtMap.put(l.getId(), l);
        }
        this.serverExtMap = newServerExtMap;
    }

    public void loadWar() {
        ConcurrentMap<Long, SpaceWar> newWarMap = Maps.newConcurrentMap();
        List<SpaceWar> list = SpaceWarDbToolManager.instance.findAllWar();
        for (SpaceWar l : list) {
            newWarMap.put(l.getId(), l);
            //            if (!BattleChatService.instance.closeSpaceWarBattleChat()) {
            //                if (l.getStartTime() >= Time.nowLong()) {
            //                    BattleChatSyncSpaceWarEvent.submitEvent(l.getId(), l.getStartTime(), false);
            //                }
            //                if (l.getFinishTime() >= Time.nowLong()) {
            //                    BattleChatSyncSpaceWarEvent.submitEvent(l.getId(), l.getFinishTime(), true);
            //                }
            //            }
        }
        this.warMap = newWarMap;
    }

    public void loadCycleGroup() {
        SpaceServerCycleGroup newCycleGrop = SpaceWarDbToolManager.instance.findCycleGroup(ConstantConfig.server_id);
        if (newCycleGrop != null) {
            cycleGroup = newCycleGrop;
        }
    }

    public SpaceServer findServer(int serverId) {
        return this.serverMap.get(serverId);
    }

    public SpaceServerExt findServerExt(int serverId) {
        return this.serverExtMap.get(serverId);
    }

    public ConcurrentMap<Long, SpaceWar> getWarMap() {
        return warMap;
    }

    public boolean isCurrentSvrOpenSpaceWar() {
        return isServerOpenSpaceWar(ConstantConfig.server_id);
    }

    public boolean isServerOpenSpaceWar(int serverId) {
        SpaceServerExt ext = this.serverExtMap.get(serverId);
        return ext != null && ext.isOpen();
    }

    public String getKingdomStr(int serverId) {
        SpaceServer svr = this.serverMap.get(serverId);
        if (svr != null && !StringUtils.isEmpty(svr.getKingdomName())) {
            return "#" + serverId + "(" + svr.getKingdomName() + ")";
        } else {
            return "#" + serverId;
        }
    }

    public int getKingdomFlag(int serverId) {
        SpaceServer svr = this.serverMap.get(serverId);
        return svr != null && svr.getKingdomFlag() > 0 ? svr.getKingdomFlag() : GameCountryFlag.US.id();
    }

    public SpaceServerCycleGroup getCycleGroup() {
        return cycleGroup;
    }

    public void addWar(SpaceWar war) {
        this.warMap.put(war.getId(), war);
    }

    public ViewServerSimple createViewServerSimple(int serverId) {
        SpaceServer otherSvr = this.findServer(serverId);

        ViewServerSimple view = new ViewServerSimple();
        view.id = otherSvr.getId();
        view.kingdomName = otherSvr.getKingdomName() + "#" + serverId;
        view.kingdomFlag = "" + otherSvr.getKingdomFlag();
        view.power = otherSvr.getTop100();
        view.kingName = otherSvr.getKingName();
        return view;
    }

    public long getTop100() {
        SpaceServer otherSvr = this.findServer(ConstantConfig.server_id);
        return otherSvr == null ? 0 : otherSvr.getTop100();
    }

}
