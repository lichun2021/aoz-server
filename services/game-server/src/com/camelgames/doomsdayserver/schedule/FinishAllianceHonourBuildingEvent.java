package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.AllianceHonourBuildingMailType;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.AllianceMapNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.TowerManager;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.tools.Time;

public class FinishAllianceHonourBuildingEvent extends ScheduleEvent {

    long buildingId;
    long allianceId;
    int finishTime;
    
    @Override
    public void exec() {
        AllianceBuildingInfo building = AllianceBuildingService.instance.getAllianceBuilding(allianceId, buildingId);
        if (building != null) {
            if (building.getNodeId() != -1 && !building.isDemolished()) {
                MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(building.getNodeId());
                AllianceMapNode buildingNode = (AllianceMapNode) mapNode;
                if (buildingNode.getAllianceId() == building.getAllianceId()) {
                    buildingNode.needSync();
                    buildingNode.delete();
                }
            }

            Mails.sendAllianceHonourBuildingMail(allianceId, AllianceHonourBuildingMailType.Destory.id(), building.getGid(), 0);
            
            AllianceBuildingService.instance.delete(building);
            
            ScheduleEventManager.instance.submit(new ScheduleEvent() {
                @Override
                public void exec() {
                    AllianceService.instance.refreshAllianceMembersEffects(allianceId);
                }
            });
            TowerManager.instance.destoryAllianceMapNode(allianceId, building.getNodeId());
            WorldAllianceManager.getInstance().refreshAlliance(allianceId);
        }
        int unBuild = AllianceBuildingService.instance.getUnbuildHonourBuilding(allianceId);
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            if (member.getRank() >= ConstantConfig.alliance_member_rank4) {
                CommonResponse.getUpdate(member.getUserId()).unbuildAllianceHonourBuilding = unBuild;
            }
        }

    }

    public FinishAllianceHonourBuildingEvent(long allianceId, long buildingId, int finishTime) {
        super(finishTime * Time.Second - Time.nowLong());
        this.buildingId = buildingId;
        this.finishTime = finishTime;
        this.allianceId = allianceId;
    }
    
}
