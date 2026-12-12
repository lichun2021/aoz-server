package com.camelgames.doomsdayserver.messagepack.messages.view;

import org.apache.commons.lang.ArrayUtils;

import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConfManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.doomsdayserver.world.AllianceMapNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.TerritoryManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.Time;

public class ViewAllianceBuilding extends MessageBase {
    @MessageField(name = "id")
    public Long id;
    @MessageField(name = "t")
    public Integer type;
    @MessageField(name = "gid")
    public Integer gid;
    @MessageField(name = "lv")
    public Integer level;
    @MessageField(name = "x")
    public Integer x;
    @MessageField(name = "y")
    public Integer y;
    @MessageField(name = "hp")
    public Integer hp;
    @MessageField(name = "burn")
    public Boolean burning;
    @MessageField(name = "demol")
    public Boolean demolished;
    @MessageField(name = "b_t")
    public Integer burningTimeLeft;
    @MessageField(name = "bu_t")
    public Integer buildingTimeLeft;
    @MessageField(name = "r_t")
    public Integer rebuildTimeLeft;
    @MessageField(name = "terr")
    public Integer territory;

    @MessageField(name = "i_a_b")
    public Boolean inAllianceBoss;

    @MessageField(name = "hpp")
    public Integer hpPercent;

    @MessageField(name = "ce", comments = "表示联盟主殿或者联盟旗帜的当前生效的皮肤gid")
    public Integer cityEffect;

    @MessageField(name = "et", comments = "表示对应的cityEffect效果还有多少秒过期")
    public Integer expireTime;
    
    @MessageField(name = "es", comments = "联盟主城特效生效gid")
    public Integer effectSkin;
    
    @MessageField(name = "es_et", comments = "联盟主城特效剩余时间")
    public Integer effectSkinExpireTime;
    
    @MessageField(name = "f_ib", comments = "联盟旗帜框color,iconbox")
    public String flagIconBox;
    
    @MessageField(name = "f_ib_et", comments = "联盟旗帜框剩余时间")
    public Integer flagIconBoxExpireTime;
    

    public ViewAllianceBuilding() {
    }

    public ViewAllianceBuilding(AllianceBuildingInfo buildingInfo) {
        this.id = buildingInfo.getId();
        this.type = this.gid = buildingInfo.getGid();
        this.level = buildingInfo.getLevel();
        this.x = MapNode.idToX(buildingInfo.getNodeId());
        this.y = MapNode.idToY(buildingInfo.getNodeId());
        this.hp = buildingInfo.getHp();
        this.burning = buildingInfo.isBurning();
        this.inAllianceBoss = buildingInfo.isFlagInAllianceBoss();

        if (buildingInfo.isBurning()) {
            this.burningTimeLeft = Math.max(buildingInfo.getFinishBurnTime() - Time.nowInt(), 0);
        }
        if (buildingInfo.isConstructing()) {
            this.buildingTimeLeft = buildingInfo.getRebuildCdLeftTime();
        }
        this.demolished = buildingInfo.isDemolished();
        if (buildingInfo.isDemolished()) {
            this.rebuildTimeLeft = buildingInfo.getRebuildCdLeftTime();
        } else {
            if (buildingInfo.getGid() == GlobalType.mapAllianceFlag.getId() || buildingInfo.getGid() == GlobalType.mapAllianceStronghold.getId()) {
                long[] territories = TerritoryManager.instance.getAllianceTerritories(buildingInfo.getAllianceId(), false);
                if (territories != null) {
                    MapNode n = MapNodeManager.getInstance().getMapNodeRead(buildingInfo.getNodeId());
                    if (!(n instanceof AllianceMapNode)) {
                        LoggerService.error(
                                "alliance node error, allianceInfo node not allianceBuilding! buildingId={}, buildingAlliance={}, nodeId={}, MapNodeType={}",
                                buildingInfo.getId(), buildingInfo.getAllianceId(), buildingInfo.getNodeId(), n.getClass().toString());
                    } else {
                        AllianceMapNode flagNode = (AllianceMapNode) n;
                        Rect rect = flagNode.getTerritoryRect();
                        int area = 0;
                        for (int x = (int) rect.left; x < rect.right; x++) {
                            for (int y = (int) rect.top; y < rect.bottom; y++) {
                                long nodeId = MapNode.toId(x, y);
                                if (ArrayUtils.contains(territories, nodeId)) {
                                    area++;
                                }
                            }
                        }
                        this.territory = area;
                    }
                }
            }
            if (buildingInfo.getGid() == GlobalType.mapAllianceFlag.id() || buildingInfo.getGid() == GlobalType.mapAllianceCity.id()) {
                WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(buildingInfo.getAllianceId());
                if (worldAlliance != null) {
                    if (worldAlliance.getAllianceCitySkin() > 0 && buildingInfo.getGid() == GlobalType.mapAllianceCity.id()) {
                        this.cityEffect = worldAlliance.getAllianceCitySkin();
                        this.expireTime = worldAlliance.getAllianceCitySkinLeftTime();
                    } else if (worldAlliance.getAllianceFlagSkin() > 0 && buildingInfo.getGid() == GlobalType.mapAllianceFlag.id()) {
                        this.cityEffect = worldAlliance.getAllianceFlagSkin();
                        this.expireTime = worldAlliance.getAllianceFlagSkinLeftTime();
                    }  
                    if (worldAlliance.getAllianceEffectSkin() > 0 && buildingInfo.getGid() == GlobalType.mapAllianceCity.getId()) {
                        this.effectSkin = worldAlliance.getAllianceEffectSkin();
                        this.effectSkinExpireTime = worldAlliance.getAllianceEffectSkinLeftTime();
                    }
                    if (!StringUtil.isNullOrTrimEmpty(worldAlliance.getFlagBuffIcon()) && buildingInfo.getGid() == GlobalType.mapAllianceFlag.getId()) {
                        this.flagIconBox = worldAlliance.getFlagBuffIcon();
                        this.flagIconBoxExpireTime = (int)(worldAlliance.getAllianceFlagIconBoxExpireTime()/1000);
                    }
                }
            }
        }
        if (AllianceBuildingConfManager.getInstance().isHonourBuilding(buildingInfo.getGid())) {
            // 联盟荣誉建筑
            this.expireTime = Math.max(0, buildingInfo.getExpiredTime() - Time.nowInt());
        }

        float maxHp = AllianceBuildingConfManager.getInstance().getAllianceBuildingConf(buildingInfo.getGid()).getHp();
        float currentHp = buildingInfo.getHp();
        this.hpPercent = Math.min(100, (int) ((currentHp / maxHp) * 100));
    }
}
