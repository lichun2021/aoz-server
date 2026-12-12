package com.camelgames.doomsdayserver.world;

import java.util.Map;

import org.apache.commons.lang.ArrayUtils;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConf;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.alliance.AllianceTechService;
import com.camelgames.tools.Time;

public class AllianceMapNode extends MapNode {

    long allianceId;
    long buildingId;
    int level;

    boolean burning;
    int finishBurnTime;
    int startBurnTime;
    int startRecoverTime;
    int rebuildCdFinishTime;
    int hp;
    boolean active = true;
    long globalStateId = 0;

    public AllianceMapNode(long nodeId, long allianceId, long buildingId, int gid) {
        super(nodeId, gid);
        this.allianceId = allianceId;
        this.buildingId = buildingId;
        this.burning = false;
        this.active = true;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
        needSync();
    }

    public long getBuildingId() {
        return buildingId;
    }

    @Override
    protected WorldEntity copyTo() {
        AllianceMapNode obj = new AllianceMapNode(id, allianceId, buildingId, gid);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    public long getViewId() {
        return 200000000 + buildingId;
    }

    public static long getBuildingIdByViewId(long viewId) {
        return viewId - 200000000;
    }

    @Override
    protected void copy(MapNode a, MapNode b) {
        super.copy(a, b);
        AllianceMapNode nodeA = (AllianceMapNode) a;
        AllianceMapNode nodeB = (AllianceMapNode) b;
        nodeA.allianceId = nodeB.allianceId;
        nodeA.level = nodeB.level;
        nodeA.buildingId = nodeB.buildingId;
        nodeA.burning = nodeB.burning;
        nodeA.finishBurnTime = nodeB.finishBurnTime;
        nodeA.startBurnTime = nodeB.startBurnTime;
        nodeA.startRecoverTime = nodeB.startRecoverTime;
        nodeA.rebuildCdFinishTime = nodeB.rebuildCdFinishTime;
        nodeA.hp = nodeB.hp;
        nodeA.active = nodeB.active;
        nodeA.globalStateId = nodeB.globalStateId;
    }

    private AllianceBuildingConf getAllianceBuildingConf() {
        if (allianceBuildingConf == null) {
            allianceBuildingConf = AllianceBuildingConfManager.getInstance().getAllianceBuildingConf(gid);
        }
        return allianceBuildingConf;
    }

    @Override
    public int getViewWidth() {
        AllianceBuildingConf conf = getAllianceBuildingConf();
        return Math.max(conf.getTerritoryRange(), conf.getFunctionRange());
    }

    public Rect getTerritoryRect() {
        return TerritoryManager.instance.getTerritoryRect(gid, id);
    }

    @Override
    public int getViewHeight() {
        return getViewWidth();
    }

    @Override
    public void onAdd() {
        if (Bootstrap.isStarted()) {
            int oldBuffBuildingCount = TerritoryManager.instance.getAllBuffBuildingInAllianceTerritory(allianceId).size();
            TerritoryManager.instance.refreshTerritory(allianceId);
            int newBuffBuildingCount = TerritoryManager.instance.getAllBuffBuildingInAllianceTerritory(allianceId).size();
            if (oldBuffBuildingCount != newBuffBuildingCount) {
                AllianceTechService.instance.refreshAllianceEffects(allianceId);
            }
        }
    }

    public void onDelete() {
        int oldBuffBuildingCount = TerritoryManager.instance.getAllBuffBuildingInAllianceTerritory(allianceId).size();
        TerritoryManager.instance.refreshTerritory(allianceId);
        int newBuffBuildingCount = TerritoryManager.instance.getAllBuffBuildingInAllianceTerritory(allianceId).size();
        if(oldBuffBuildingCount != newBuffBuildingCount){
            AllianceTechService.instance.refreshAllianceEffects(allianceId);
        }
    }

    public boolean isBurning() {
        return burning;
    }

    public void setBurning(boolean burning) {
        this.burning = burning;
    }

    public int getFinishBurnTime() {
        return finishBurnTime;
    }

    public void setFinishBurnTime(int finishBurnTime) {
        this.finishBurnTime = finishBurnTime;
    }

    public int getStartBurnTime() {
        return startBurnTime;
    }

    public void setStartBurnTime(int startBurnTime) {
        this.startBurnTime = startBurnTime;
    }

    public int getStartRecoverTime() {
        return startRecoverTime;
    }

    public void setStartRecoverTime(int startRecoverTime) {
        this.startRecoverTime = startRecoverTime;
    }

    public int getRebuildCdFinishTime() {
        return rebuildCdFinishTime;
    }

    public void setRebuildCdFinishTime(int rebuildCdFinishTime) {
        this.rebuildCdFinishTime = rebuildCdFinishTime;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }

    public boolean isInTerritory() {
        Rect rect = this.getTerritoryRect();
        int leftMin = (int) Math.round(rect.left - 1);
        int rightMax = (int) Math.round(rect.right + 1);
        int topMin = (int) Math.round(rect.top - 1);
        int bottomMax = (int) Math.round(rect.bottom + 1);
        rect.left = Math.max(0, rect.left - 1);
        rect.right = Math.min(WorldMapManager.instance.getMapWidth() - 1, rect.right + 1);
        rect.top = Math.max(0, rect.top - 1);
        rect.bottom = Math.min(WorldMapManager.instance.getMapHeight() - 1, rect.bottom + 1);
        long[] territories = TerritoryManager.instance.getAllianceTerritories(allianceId, true);

        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                if ((x == leftMin && y == topMin) || (x == leftMin && y == bottomMax - 1) || (x == rightMax - 1 && y == topMin)
                        || (x == rightMax - 1 && y == bottomMax - 1)) {//区域4个角不能算相连
                    continue;
                }
                long currentNodeId = MapNode.toId(x, y);
                if (ArrayUtils.contains(territories, currentNodeId)) {
                    return true;
                }
            }
        }
        return false;
    }

    public int getCurrentHp() {
        int currentHp = hp;
        if (isAllianceFlagAndBossOpen()) {
            if (burning) {
                int speed = GlobalConf.instance.getAllianceBossAttackFlagDamagePerHour();
                long temp = ((long) (Math.min(Time.nowInt(), finishBurnTime) - startBurnTime)) * speed;
                currentHp = (int) Math.floor(hp - temp / 3600.0f);
            }
            currentHp = Math.max(currentHp, 0);
            currentHp = Math.min(maxHp(), currentHp);

        } else {
            if (burning) {
                int speed = GlobalConf.instance.getBuildingHpBurnSpeed();
                long temp = ((long) (Math.min(Time.nowInt(), finishBurnTime) - startBurnTime)) * speed;
                currentHp = (int) Math.floor(hp - temp / 3600.0f);
            } else {
                long temp = ((long) (Time.nowInt() - startRecoverTime)) * GlobalConf.instance.getBuildingHpRecoverSpeed();
                currentHp = (int) Math.floor(hp + temp / 3600.0f);
            }
            currentHp = Math.max(currentHp, 0);
            currentHp = Math.min(maxHp(), currentHp);
        }
        return currentHp;
    }

    public int maxHp() {
        return AllianceBuildingConfManager.getInstance().getAllianceBuildingConf(gid).getHp();
    }

    public int getHpPercent() {
        float currentHp = getCurrentHp();
        return (int) ((currentHp / maxHp()) * 100);
    }

    public boolean isActive() {
        return active;
    }

    public int getRebuildCdLeftTime() {
        return Math.max(0, (int) (rebuildCdFinishTime - Time.nowInt()));
    }

    public void setActive(boolean active) {
        this.active = active;
        this.needSync();
    }

    public boolean isAllianceFlagAndBossOpen() {
        if (getType() == GlobalType.mapAllianceFlag) {
            return globalStateId > 0;
        } else {
            return false;
        }
    }

    public long getGlobalStateId() {
        return globalStateId;
    }

    public void setAllianceBossGlobalId(long globalStateId) {
        if (getType() == GlobalType.mapAllianceFlag) {
            this.globalStateId = globalStateId;
        }
    }

    // 当前节点是否有怪物攻击:怪物占领或者怪物再来的路上
    public boolean hasAllianceBossInMarching() {
        boolean ret = false;
        Map<Long, Long> marchingTroops = this.getMarchingTroops();
        if (isAllianceFlagAndBossOpen()) {
            for (Long troopId : marchingTroops.keySet()) {
                Long userId = marchingTroops.get(troopId);
                if (userId == UserInfo.NPC_USER) {
                    ret = true;
                    break;
                }
            }

        }
        return ret;
    }

    // 找到npc的troopInfoId
    public long getAllianceBossTroopId() {
        long ret = -1;
        if (isAllianceFlagAndBossOpen()) {
            Map<Long, Long> marchingTroops = this.getMarchingTroops();
            if (ret == -1 && marchingTroops != null) {
                for (Long troopId : marchingTroops.keySet()) {
                    Long userId = marchingTroops.get(troopId);
                    if (userId == UserInfo.NPC_USER) {
                        ret = troopId;
                        break;
                    }
                }
            }

        }
        return ret;
    }

}
