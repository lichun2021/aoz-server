package com.camelgames.doomsdayserver.service.emergency;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingNodeType;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingMap;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingNode;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.ETGraphConf;
import com.camelgames.doomsdayserver.configs.ETGraphConfManager;
import com.camelgames.doomsdayserver.configs.ETNodeConf;
import com.camelgames.doomsdayserver.configs.TrailTitanConf;
import com.camelgames.doomsdayserver.configs.TrailWarplaneConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETChallengeNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETChallengeNode.Response;
import com.camelgames.doomsdayserver.messagepack.messages.view.emergency.ViewEmergencyNode;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ETSoldierReduceOperator extends EmergencyTrainingNodeOperator {

    private List<Integer> effects;

    public ETSoldierReduceOperator(UserEmergencyTrainingNode node, List<Integer> effects) {
        this.node = node;
        this.effects = effects;
    }

    private void findRelatedNodes(Map<Integer, UserEmergencyTrainingNode> nodeMap, List<Integer> passed, List<UserEmergencyTrainingNode> relatedNodes, ETNodeConf nodeConf,
                                  ETGraphConf graphConf, List<Integer> searched) {
        UserEmergencyTrainingNode node = nodeMap.get(nodeConf.getId());
        if (! passed.contains(node.getNodeId()) && ! relatedNodes.contains(node)) {
            relatedNodes.add(node);
        }
        if (nodeConf.getParent() != null) {
            if (! searched.contains(nodeConf.getParent())) {
                ETNodeConf parent = graphConf.getGraphs().get(nodeConf.getParent());
                searched.add(nodeConf.getParent());
                findRelatedNodes(nodeMap, passed, relatedNodes, parent, graphConf, searched);
            }
        }
        if (nodeConf.hasChildren()) {
            for (int cId : nodeConf.getChildren()) {
                if (searched.contains(cId)) {
                    continue;
                }
                ETNodeConf child = graphConf.getGraphs().get(cId);
                searched.add(cId);
                findRelatedNodes(nodeMap, passed, relatedNodes, child, graphConf, searched);
            }
        }
    }

    @Override
    public boolean isPassed() {
        return node.getSoldierMap().isEmpty();
    }

    private void createBattleReport(UserEmergencyTrainingNode relatedNode, boolean win, Map<Integer, Integer> surviveSoldier, Map<Integer, Integer> deadSoldier) {
        Map<Long, Map<Integer, Integer>> surviveSoldierMap = new HashMap<>();
        Map<Long, Map<Integer, Integer>> killSoldierMap = new HashMap<>();
        Map<Long, Map<Integer, Integer>> woundSoldierMap = new HashMap<>();
        Map<Long, Map<Integer, Integer>> deadSoldierMap = new HashMap<>();
        if (surviveSoldier != null && surviveSoldier.size() > 0) {
            surviveSoldierMap.computeIfAbsent(- 3l, k -> new HashMap<>(surviveSoldier));
        }
        if (deadSoldier != null && deadSoldier.size() > 0) {
            deadSoldierMap.computeIfAbsent(- 3l, k -> new HashMap<>(deadSoldier));
        }
        EmergencyTrainingActivityService.instance.createBattleReport(node.getUserId(), node.getActivityId(), relatedNode.getStageId(), relatedNode.getNodeId(), relatedNode.getStar(), win,
                surviveSoldierMap, woundSoldierMap, deadSoldierMap, killSoldierMap, Time.nowInt(), 469827589, 0);
    }

    @Override
    public void challengeNode(Response response) {
        ETNodeConf nodeConf = getNodeConf();
        List<UserEmergencyTrainingNode> nodes = EmergencyTrainingActivityService.instance.findNodes(node.getUserId(), node.getActivityId(), node.getStageId());
        Map<Integer, UserEmergencyTrainingNode> nodeMap = nodes.stream().collect(Collectors.toMap(UserEmergencyTrainingNode::getNodeId, Function.identity()));
        List<Integer> passed = EmergencyTrainingActivityService.instance.getPassNodeId(nodes, node.getStageId());
        List<UserEmergencyTrainingNode> relatedNodes = Lists.newArrayList();
        ETGraphConf graphConf = ETGraphConfManager.instance.getGraphConfMap().get(node.getMid());
        List<Integer> searched = new ArrayList<>();
        findRelatedNodes(nodeMap, passed, relatedNodes, nodeConf, graphConf, searched);
        List<UserEmergencyTrainingNode> statusChangeNodes = Lists.newArrayList();
        for (UserEmergencyTrainingNode relatedNode : relatedNodes) {
            if (relatedNode.getType() != EmergencyTrainingNodeType.MONSTER) {
                continue;
            }
            Assertion.isTrue(relatedNode.getReduceItemCount() < this.effects.get(1), RPCErrorType.ErrorDataError, "user %d map %d node %d reduce item use %d",
                    relatedNode.getUserId(), relatedNode.getMid(), relatedNode.getNodeId(), relatedNode.getReduceItemCount());
            int killPop = (int) (WarriorConfManager.getInstance().getWarriorPopulation(relatedNode.getOriSoldierMap()) * this.effects.get(0) / ConstantConfig.base_percent_value);
            int totalPop = WarriorConfManager.getInstance().getWarriorPopulation(relatedNode.getSoldierMap());
            if (killPop >= totalPop) {
                createBattleReport(relatedNode, true, null, new HashMap<>(relatedNode.getSoldierMap()));
                relatedNode.clearSoldiers();
                nodePass(nodeMap, graphConf, statusChangeNodes, relatedNode, passed, true);
            } else {
                Map<Integer, Integer> killSoldiers = Maps.newHashMap();
                for (Entry<Integer, Integer> entry : relatedNode.getSoldierMap().entrySet()) {
                    int pop = WarriorConfManager.getInstance().getWarriorPopulation(entry.getKey()) * entry.getValue();
                    float rate = (float) pop / totalPop;
                    int count = Math.min(entry.getValue(), (int) Math.ceil(killPop * rate / WarriorConfManager.getInstance().getWarriorPopulation(entry.getKey())));
                    killSoldiers.put(entry.getKey(), count);
                }
                relatedNode.removeSoldiers(killSoldiers);
                Map<Integer, Integer> surviveMap = new HashMap<>(relatedNode.getSoldierMap());
                if (relatedNode.getTitanConfigGid() != null && relatedNode.getTitanConfigGid().size() > 0) {
                    for (int gid : relatedNode.getTitanConfigGid()) {
                        TrailTitanConf conf = ConfigManager.getInstance().getTitanConf(gid);
                        if (conf != null) {
                            surviveMap.put(conf.getGid(), 1);
                        }
                    }
                }
                TrailWarplaneConf conf = ConfigManager.getInstance().getTrailWarplaneConf(node.getWarplaneConfigGid());
                if (conf != null) {
                    surviveMap.put(conf.getGid(), 1);
                }
                createBattleReport(relatedNode, relatedNode.getSoldierMap().isEmpty(), surviveMap, new HashMap<>(killSoldiers));
                nodePass(nodeMap, graphConf, statusChangeNodes, relatedNode, passed, relatedNode.getSoldierMap().isEmpty());
            }
        }
        UserEmergencyTrainingMap map = EmergencyTrainingActivityService.instance.findMap(node.getUserId(), node.getActivityId());
        for (UserEmergencyTrainingNode changeNode : statusChangeNodes) {
            ViewEmergencyNode view = EmergencyTrainingActivityService.instance.toView(changeNode, passed);
            response.nodes.add(view);
            checkFinish(map, changeNode);
            if (node.getStageId() == changeNode.getStageId() && node.getNodeId() == changeNode.getNodeId() && changeNode.isPass()) {
                EmergencyTrainingActivityService.instance.log(node.getUserId(), GameEnums.EmergencyTrainingLog.KILL_MONSTER, null, node.getMid(), 0, 0, 1);
            }
        }
    }

    private void nodePass(Map<Integer, UserEmergencyTrainingNode> nodeMap, ETGraphConf graphConf, List<UserEmergencyTrainingNode> statusChangeNodes,
                          UserEmergencyTrainingNode updateNode, List<Integer> passed, boolean isPass) {
        updateNode.setPass(isPass);
        if (! statusChangeNodes.contains(updateNode)) {
            statusChangeNodes.add(updateNode);
        }
        updateNode.setReduceItemCount(updateNode.getReduceItemCount() + 1);
        EmergencyTrainingActivityService.instance.update(updateNode);
        if (isPass) {
            ETNodeConf conf = graphConf.getGraphs().get(updateNode.getNodeId());
            for (int nodeId : conf.getConnections().keySet()) {
                UserEmergencyTrainingNode connectNode = nodeMap.get(nodeId);
                if (! statusChangeNodes.contains(connectNode)) {
                    statusChangeNodes.add(connectNode);
                }
            }
            if (! passed.contains(updateNode.getNodeId())) {
                passed.add(updateNode.getNodeId());
            }
        }
    }

    @Override
    protected void afterChallenge(RPCETChallengeNode.Response response) {
        UserEmergencyTrainingMap map = EmergencyTrainingActivityService.instance.findMap(node.getUserId(), node.getActivityId());
        map.setLastNodeId(node.getNodeId());
        map.setLastMapId(node.getStageId());
        EmergencyTrainingActivityService.instance.update(map);
        response.lastNodeId = node.getNodeId();
        response.lastStageId = node.getStageId();
    }
}
