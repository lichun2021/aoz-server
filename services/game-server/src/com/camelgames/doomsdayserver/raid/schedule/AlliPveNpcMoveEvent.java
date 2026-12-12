package com.camelgames.doomsdayserver.raid.schedule;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AlliRaidNpcAiType;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldTroopType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveNpcTroopExtra;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveTroopInfo;
import com.camelgames.doomsdayserver.configs.AllianceRaidConfManager;
import com.camelgames.doomsdayserver.configs.AllianceRaidTroopConf;
import com.camelgames.doomsdayserver.configs.AllianceWarMapConf;
import com.camelgames.doomsdayserver.configs.AllianceWarMapNodeConfManager;
import com.camelgames.doomsdayserver.configs.BattleFieldNodeConfManager;
import com.camelgames.doomsdayserver.raid.battlelogic.AlliPveBattleLogic;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AlliPveTroopService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldAllianceRaid;
import com.camelgames.doomsdayserver.world.WorldAllianceRaidManager;
import com.camelgames.tools.MathUtils;
import com.camelgames.tools.Time;

public class AlliPveNpcMoveEvent extends ScheduleEvent {
    private long troopId;

    public AlliPveNpcMoveEvent(long nextMoveTime, long troopId) {
        super(nextMoveTime - Time.nowLong());
        this.troopId = troopId;
    }

    @Override
    public String getId() {
        return getEventId(troopId);
    }

    public static String getEventId(long troopId) {
        return AlliPveNpcMoveEvent.class.getName() + "_" + troopId;
    }

    @Override
    public void exec() {
        AlliPveTroopInfo troopInfo = AlliPveTroopService.instance.getAlliPveTroop(troopId);
        if (troopInfo == null || !troopInfo.isValid()) {
            // 队伍已经失效
            LoggerService.debug("troop is null troopId:{} ", troopId);
            return;
        }

        if (troopInfo.getTroopType() != BattleFieldTroopType.pve_npc) {
            LoggerService.debug("AlliPveNpcMoveEvent error type troopId:{}", troopInfo.getId());
            return;
        }

        AlliPveNpcTroopExtra npcExtra = AlliPveTroopService.instance.getAlliPveExtra(troopId);
        if (npcExtra == null) {
            LoggerService.debug("AlliPveNpcMoveEvent-extra error type troopId:{}", troopInfo.getId());
            return;
        }

        if (troopInfo.getTroopStatus() == TroopStatus.stay) {
            long now = Time.nowLong();
            if (npcExtra.getNextMoveTime() > now) {
                LoggerService.debug("error alliPveMoveEvent troopId:{},moveTime:{}", troopId, npcExtra.getLastMoveTime());
            } else {
                AllianceRaidTroopConf npcTroopConf = AllianceRaidConfManager.instance.getNpcTroopConf(npcExtra.getConfId());
                AlliRaidNpcAiType aiType = IdEnum.get(AlliRaidNpcAiType.class, npcTroopConf.getAiType());
                long nextNodeId = -1;
                switch (aiType) {
                case none:
                    break;
                case random:
                    nextNodeId = getRandomNode(troopInfo, npcExtra);
                    break;
                case shortest_path:
                    nextNodeId = getNextNodeId(troopInfo, npcExtra);
                    break;
                default:
                    break;
                }
                moveByNode(troopInfo, npcExtra, nextNodeId);
            }
        }

        waitNextTroopMovement();
    }

    private long getRandomNode(AlliPveTroopInfo troopInfo, AlliPveNpcTroopExtra npcExtra) {
        long currentNode = troopInfo.getToNodeId();
        WorldAllianceRaid worldRaid = WorldAllianceRaidManager.getInstance().getReadRaid(troopInfo.getWarId());
        AllianceWarMapConf mapConf = BattleFieldNodeConfManager.instance.getMapConfByIndex(worldRaid.getMapIndex());
        List<Integer> allAjacentList = new ArrayList<Integer>(AllianceWarMapNodeConfManager.instance.getAllAjacentNodes(mapConf.rootId, BattleFieldMapNode.toNodeIndex(currentNode)));
        if (allAjacentList.size() <= 0) {
            return -1;
        } else {
            int randomNode = allAjacentList.get(MathUtils.randomInt(allAjacentList.size()));
            return BattleFieldMapNode.toId(worldRaid.getWarId(), randomNode, mapConf.rootId);
        }

    }

    private void moveByNode(AlliPveTroopInfo troopInfo, AlliPveNpcTroopExtra npcExtra, long nextNodeId) {
        long currentNode = troopInfo.getToNodeId();
        if (nextNodeId > 0) {
            AlliPveBattleLogic.instance.lockNodes(currentNode, nextNodeId);
            npcExtra.setLastMoveTime(Time.nowLong());
            AlliPveTroopService.instance.updateNpcExtra(npcExtra);
            BattleFieldMapNode mapNode = AlliPveBattleLogic.instance.getWriteNode(currentNode);
            if (mapNode == null) {
                LoggerService.debug("error alliPveMoveEvent troopId:{},nodeId:{} is null", troopId, currentNode);
                return;
            }
            if (AlliPveBattleLogic.instance.canStartMarch(troopInfo.getBattleUnitId(), troopInfo.getToNodeId(), nextNodeId)) {
                AlliPveBattleLogic.instance.startMarch(troopInfo, troopInfo.getToNodeId(), nextNodeId, MarchType.move);
            }
        }
    }

    protected long getNextNodeId(AlliPveTroopInfo troopInfo, AlliPveNpcTroopExtra npcExtra) {
        WorldAllianceRaid worldRaid = WorldAllianceRaidManager.getInstance().getReadRaid(troopInfo.getWarId());
        int currentNodeIndex = BattleFieldMapNode.toNodeIndex(troopInfo.getToNodeId());
        AllianceWarMapConf mapConf = BattleFieldNodeConfManager.instance.getMapConfByIndex(worldRaid.getMapIndex());
        int nextNodeConfIndex = 0;
        if (!npcExtra.nodeInPath(currentNodeIndex)) {
            List<Integer> movePath = mapConf.getShortestPath(currentNodeIndex);
            npcExtra.setPaths(movePath);
            AlliPveTroopService.instance.updateNpcExtra(npcExtra);
        }
        nextNodeConfIndex = npcExtra.getNextNodeId(currentNodeIndex);
        if (nextNodeConfIndex > 0) {
            return BattleFieldMapNode.toId(troopInfo.getWarId(), nextNodeConfIndex, worldRaid.getMapIndex());
        } else {
            return 0;
        }

    }

    private void waitNextTroopMovement() {
        AlliPveNpcTroopExtra npcExtra = AlliPveTroopService.instance.getAlliPveExtra(troopId);
        npcExtra.addNextMoveDelay(Time.Second * 30);
        AlliPveTroopService.instance.updateNpcExtra(npcExtra);
        ScheduleEventManager.instance.submit(new AlliPveNpcMoveEvent(npcExtra.getNextMoveTime(), troopId));

    }

    @Override
    public void onFailed(Throwable e) {
        // 延迟指定时间
        waitNextTroopMovement();
    }
}
