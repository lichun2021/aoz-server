package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.WorshipAlliance;
import com.camelgames.doomsdayserver.bean.WorshipUser;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.configs.MapFixNodeConf;
import com.camelgames.doomsdayserver.configs.MapFixNodeConf.MapFixNodeConfPos;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.storage.EntryObject;

public class WorshipService {

    public static WorshipService instance;

    private GameStorageManager storageManager;

    public WorshipService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public <T extends EntryObject> void create(T t) {
        this.storageManager.create(t);
    }

    public <T extends EntryObject> void delete(T t) {
        this.storageManager.delete(t);
    }

    public <T extends EntryObject> void update(T t) {
        this.storageManager.update(t);
    }

    public void processLogin(UserInfo user) {
        this.createWorshipUser(user);
    }

    public void createAlliAltarNodes() {
        Map<Integer, MapFixNodeConf> confs = ConfigManager.getInstance().getMapFixNodeConfigs();
        for (MapFixNodeConf conf : confs.values()) {
            int gid = conf.getGid();
            GlobalType type = GlobalType.get(gid);
            MapBuildingConf mapNodeConf = MapBuildingConfManager.getInstance().getMapBuildingConf(gid, 0);
            for (MapFixNodeConfPos pos : conf.getPosConfs()) {
                long nodeId = MapNode.toId(pos.getX() - mapNodeConf.getWidth() / 2, pos.getY() - mapNodeConf.getHeight() / 2);
                switch (type) {
                case mapAlliAltar:
                    MapNodeManager.getInstance().createAlliAltarNode(nodeId, pos.getIndex());
                    break;
                }
            }
        }
    }

    private void createWorshipUser(UserInfo user) {
        WorshipUser worshipUser = this.findWorshipUser(user.getId());
        if (worshipUser == null) {
            worshipUser = new WorshipUser();
            worshipUser.setUserId(user.getId());
            this.create(worshipUser);
        }
        if (worshipUser.needClear()) {
            worshipUser.clear();
            this.update(worshipUser);
        }
    }

    private WorshipAlliance createWorshipAlliance(long allianceId) {
        WorshipAlliance worshipAlliance = this.findWorshipAlliance(allianceId);
        if (worshipAlliance == null) {
            worshipAlliance = new WorshipAlliance();
            worshipAlliance.setAllianceId(allianceId);
            this.create(worshipAlliance);
        }
        if (worshipAlliance.needClear()) {
            worshipAlliance.clear();
            this.update(worshipAlliance);
        }
        return worshipAlliance;
    }

    public WorshipUser findWorshipUser(long userId) {
        WorshipUser worshipUser = this.storageManager.getCross(WorshipUser.class, userId);
        if (worshipUser != null) {
            if (worshipUser.needClear()) {
                worshipUser.clear();
                this.update(worshipUser);
            }
        }
        return worshipUser;
    }

    public WorshipAlliance findWorshipAlliance(long allianceId) {
        WorshipAlliance worshipAlliance = this.storageManager.getCross(WorshipAlliance.class, allianceId);
        if (worshipAlliance != null) {
            if (worshipAlliance.needClear()) {
                worshipAlliance.clear();
                this.update(worshipAlliance);
            }
        }
        return worshipAlliance;
    }

    public void dismissAlliance(long allianceId) {
        WorshipAlliance worshipAlliance = this.findWorshipAlliance(allianceId);
        if (worshipAlliance != null)
            this.delete(worshipAlliance);
    }

    public synchronized void worship(long allianceId, long userId) {
        if (allianceId == AllianceInfo.NO_ALLIANCE)
            return;
        WorshipUser worshipUser = this.findWorshipUser(userId);
        worshipUser.getVisitAlliances().add(allianceId);
        this.update(worshipUser);

        CommonResponse.getUpdate(userId).worship = getWorshipStatus(userId);

        WorshipAlliance worshipAlliance = this.findWorshipAlliance(allianceId);
        if (worshipAlliance == null) {
            worshipAlliance = createWorshipAlliance(allianceId);
        }
        worshipAlliance.worship();
        this.update(worshipAlliance);
    }

    public int getWorshipStatus(long userId) {
        WorshipUser worshipUser = this.findWorshipUser(userId);
        return worshipUser.getVisitAlliances().size() < GlobalConf.instance.getMaxWorshipAllianceFlagTime() ? WorshipUser.CanWorship : WorshipUser.NotWorship;
    }

    public ViewAlliance getTopNAlliance(int rankIndex) {
        ViewAlliance viewAlliance = null;
        Ranking ranking = RankingManager.instance.get(RankInfoType.AlliancePower);

        List<RankUnit> units = ranking.topN(rankIndex);
        if (units.size() == rankIndex) {
            long allianceId = units.get(rankIndex - 1).getId();
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
            if (worldAlliance != null) {
                viewAlliance = ViewService.instance.createAllianceSimplestView(worldAlliance);
                viewAlliance.rank = rankIndex;
                return viewAlliance;
            }
        }
        return viewAlliance;
    }

}
