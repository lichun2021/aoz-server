package com.camelgames.doomsdayserver.service.emergency;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingNodeType;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingArmy;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingMap;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingNode;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ETGraphConf;
import com.camelgames.doomsdayserver.configs.ETGraphConfManager;
import com.camelgames.doomsdayserver.configs.ETNodeConf;
import com.camelgames.doomsdayserver.configs.TrailRandomGrowConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETChallengeNode;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingArmyService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;

import java.util.List;

public abstract class EmergencyTrainingNodeOperator {
    protected UserEmergencyTrainingNode node;

    public static EmergencyTrainingNodeOperator wrapNodeOperator(UserEmergencyTrainingNode node) {
        Assertion.notNull(node, "%s et node should not be null", EmergencyTrainingNodeOperator.class.getSimpleName());
        EmergencyTrainingNodeOperator operator = null;
        switch (node.getType()) {
            case DEFAULT:
            case NULL:
                return null;
            case MONSTER:
                operator = new ETMonsterOperator();
                break;
            case BUFF:
                operator = new ETBuffOperator();
                break;
            case ENLARGE_TROOP:
                operator = new ETEnlargeTroopOperator();
                break;
            case HOSPITAL:
                operator = new ETHospitalOperator();
                break;
            case TITAN_UPGRADE:
                operator = new ETTitanUpgradeOperator();
                break;
            case WARPLANE_UPGRADE:
                operator = new ETWarplaneUpgradeOperator();
                break;
            case RANDOM_EFFECT: {
                ETGraphConf graphConf = ETGraphConfManager.instance.getGraphConfMap().get(node.getMid());
                ETNodeConf nodeConf = graphConf.getGraphs().get(node.getNodeId());
                TrailRandomGrowConf conf = ConfigManager.getInstance().getTrailRandomGrowConfMap().get(nodeConf.getDataGid());
                UserEmergencyTrainingArmy army = EmergencyTrainingArmyService.instance.findArmy(node.getUserId(), node.getActivityId());
                List<Integer> l = conf.randomTypeAndGid(army.getWoundedMap().isEmpty());
                int type = l.get(0);
                int gid = l.get(1);
                if (type == EmergencyTrainingNodeType.BUFF.id()) {
                    operator = new ETBuffOperator(gid);
                } else if (type == EmergencyTrainingNodeType.ENLARGE_TROOP.id()) {
                    operator = new ETEnlargeTroopOperator(gid);
                } else if (type == EmergencyTrainingNodeType.HOSPITAL.id()) {
                    operator = new ETHospitalOperator(gid);
                }
            }
            break;
            case SHOP:
                operator = new ETShopOperator();
                break;
            case TREASURE:
                operator = new ETTreasureOperator();
                break;
            case RANDOM_EVENT:
                operator = new ETRandomEventOperator();
                break;
        }
        operator.node = node;
        return operator;
    }

    public abstract void challengeNode(RPCETChallengeNode.Response response);

    public boolean isPassed() {
        return true;
    }

    public UserEmergencyTrainingNode execute(RPCETChallengeNode.Response response) {
        if (node.getType() == EmergencyTrainingNodeType.DEFAULT || node.getType() == EmergencyTrainingNodeType.NULL) {
            throw RPCExceptions.unknow();
        }
        checkValid();
        this.challengeNode(response);
        if (isPassed()) {
            checkRandomEvent(response);
            passNode(response);
        }
        this.afterChallenge(response);
        return node;
    }

    protected void checkRandomEvent(RPCETChallengeNode.Response response) {
        ETNodeConf nodeConf = getNodeConf();
        if (nodeConf.hasRandomEvent()) {
            EmergencyTrainingActivityService.instance.randomEvent(response, nodeConf.getRandomEventGroupId(), node, nodeConf);
        }
    }

    protected ETNodeConf getNodeConf() {
        ETGraphConf graphConf = ETGraphConfManager.instance.getGraphConfMap().get(node.getMid());
        return graphConf.getGraphs().get(node.getNodeId());
    }

    protected List<UserEmergencyTrainingNode> findNodes() {
        return EmergencyTrainingActivityService.instance.findNodes(node.getUserId(), node.getActivityId(), node.getStageId());
    }

    protected List<Integer> getPassNodeId(int stageId) {
        List<UserEmergencyTrainingNode> nodes = findNodes();
        return EmergencyTrainingActivityService.instance.getPassNodeId(nodes, stageId);
    }

    protected void checkValid() {
//        UserEmergencyTrainingArmy army = EmergencyTrainingArmyService.instance.findArmy(node.getUserId(), node.getActivityId());
//        Assertion.isFalse(army.getSoldierMap().isEmpty() && node.getType().equals(EmergencyTrainingNodeType.MONSTER), RPCErrorType.ErrorDataError, "user %d has no soldier", node.getUserId());
        ETNodeConf nodeConf = getNodeConf();
        Assertion.isTrue(nodeConf.checkValid(getPassNodeId(node.getStageId())), RPCErrorType.ErrorDataError, "EmergencyTrainingNodeOperator user %d stage %d mapId %d nodeId %d invalid",
                node.getUserId(), node.getStageId(), node.getMid(), node.getNodeId());
    }

    protected void passNode(RPCETChallengeNode.Response response) {
        node.setPass(true);
        EmergencyTrainingActivityService.instance.update(node);
        EmergencyTrainingActivityService.instance.logNode(node);
        EmergencyTrainingActivityService.instance.recordChallenge(node);
    }

    protected void checkFinish(UserEmergencyTrainingMap map, UserEmergencyTrainingNode node) {
        if (node.isPass()) {
            ETNodeConf nodeConf = getNodeConf();
            if (nodeConf.isEnd()) {
                if (map.getMapStatus().size() < 5) {
                    int stageId = node.getStageId();
                    map.openMap(stageId + 1);
                }
                EmergencyTrainingActivityService.instance.passStage(node.getUserId(), node.getStageId());
                EmergencyTrainingActivityService.instance.update(map);
                CommonResponse.getUpdate(node.getUserId()).actTips = ActivityTipService.getTips(node.getUserId());
            }
        }
    }

    protected void afterChallenge(RPCETChallengeNode.Response response) {
        UserEmergencyTrainingMap map = EmergencyTrainingActivityService.instance.findMap(node.getUserId(), node.getActivityId());
        map.setLastNodeId(node.getNodeId());
        map.setLastMapId(node.getStageId());
        checkFinish(map, node);
        EmergencyTrainingActivityService.instance.update(map);
        response.lastNodeId = node.getNodeId();
        response.lastStageId = node.getStageId();
        List<UserEmergencyTrainingNode> nodes = EmergencyTrainingActivityService.instance.findNodes(node.getUserId(), node.getActivityId(), node.getStageId());
        List<Integer> passed = EmergencyTrainingActivityService.instance.getPassNodeId(nodes, node.getStageId());
        if (node.isPass() && !passed.contains(node.getNodeId())) {
            passed.add(node.getNodeId());
        }
        response.nodes.add(EmergencyTrainingActivityService.instance.toStatusView(node, passed));
        if (node.isPass()) {
            ETNodeConf conf = getNodeConf();
            for (int nodeId : conf.getConnections().keySet()) {
                UserEmergencyTrainingNode node = getNode(nodes, nodeId);
                if (node != null) {
                    response.nodes.add(EmergencyTrainingActivityService.instance.toStatusView(node, passed));
                }
            }
        } else {
            response.nodes.add(EmergencyTrainingActivityService.instance.toView(node, passed));
        }
    }

    private UserEmergencyTrainingNode getNode(List<UserEmergencyTrainingNode> nodes, int nodeId) {
        for (UserEmergencyTrainingNode node : nodes) {
            if (node.getNodeId() == nodeId) {
                return node;
            }
        }
        return null;
    }



}
