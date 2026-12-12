package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.MonopolyConf;
import com.camelgames.doomsdayserver.bean.activity.common.MonopolyConf.MonopolyMapNode;
import com.camelgames.doomsdayserver.bean.activity.common.MonopolyConf.MonopolyNodeType;
import com.camelgames.doomsdayserver.bean.activity.common.MonopolyConf.MonopolyTask;
import com.camelgames.doomsdayserver.bean.activity.common.MonopolyConf.MonopolyTaskStatus;
import com.camelgames.doomsdayserver.bean.activity.user.UserMonopolyActInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.monopoly.RPCMonopolyGetStageReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.monopoly.RPCMonopolyMultiRoll;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.monopoly.RPCMonopolyQuery;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.monopoly.RPCMonopolyRoll;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.monopoly.RPCMonopolyTaskOP;
import com.camelgames.doomsdayserver.messagepack.messages.view.monopoly.ViewMonopolyMap;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FourthAnniversaryBpActivityService;
import com.camelgames.doomsdayserver.service.MonopolyService;
import com.camelgames.doomsdayserver.service.PopPanelSuitActivityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.MonopolyManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;

@RPCAnnotation
public class MonopolyHandler {

    @RPCMethodAnnotation
    public RPCMonopolyQuery.Response query(RequestContext context, RPCMonopolyQuery.Request request) {
        UserInfo user = context.getUser();
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLevel > GlobalConf.instance.getTransferServerLevelLimit(), RPCErrorType.ErrorDataError,
                "user %d city level limit", user.getId());
        MonopolyConf conf = MonopolyManager.instance.getCurrentActivityConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "monopoly activity not exist!");
        RPCMonopolyQuery.Response resp = new RPCMonopolyQuery.Response();
        UserMonopolyActInfo info = MonopolyService.instance.getOrCreateActInfo(user.getId(), conf.getBase().getId());
        resp.turn = info.getTurn();
        resp.nodeId = info.getNodeId();
        for (int i = 1; i <= conf.getCircleRewards().size(); i++) {
            resp.turnRewards.add(conf.getCircleRewards().get(i));
        }
        resp.score = info.getScore();
        resp.normalDiceScore = conf.getNormalDiceScore();
        resp.seniorDiceScore = conf.getSeniorDiceScore();
        resp.grandPrizeRes = conf.getGrandPrizeRes();
        resp.grandPrizeGid = conf.getGrandPrizeGid();

        List<MonopolyMapNode> nodes = conf.getMonopolyMap(info.getTurn());
        resp.map = MonopolyService.instance.getMapView(info, nodes, conf);
        resp.tasks = MonopolyService.instance.getTaskViews(conf, info);
        resp.buff = MonopolyService.instance.getBuffView(info);
        resp.stages = MonopolyService.instance.getStageView(info, conf);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCMonopolyMultiRoll.Response multiRoll(RequestContext context, RPCMonopolyMultiRoll.Request request) {
        RPCMonopolyMultiRoll.Response resp = new RPCMonopolyMultiRoll.Response();
        UserInfo user = context.getUser();
        MonopolyConf conf = MonopolyManager.instance.getCurrentActivityConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "monopoly activity not exist!");
        UserMonopolyActInfo info = MonopolyService.instance.getOrCreateActInfo(user.getId(), conf.getBase().getId());
        List<MonopolyMapNode> nodes = conf.getMonopolyMap(info.getTurn());
        Assertion.isFalse(info.getHits().size() == nodes.size() && !info.hasTask(), RPCErrorType.ErrorDataError,
                "user %d monopoly turn %d all hit", user.getId(), info.getTurn());

        int count = request.count;

        List<Integer> rollNumbers = Lists.newArrayList();
        List<Integer> numbers = Lists.newArrayList();
        List<Reward> rewards = Lists.newArrayList();
        MonopolyMapNode node = nodes.get(info.getNodeId() - 1);
        int multiScoreBuff = 1;
        int oldScore = info.getScore();
        for (int i = 0; i < count; i++) {
            int number = 0;
            if (info.getBuff().containsKey(GlobalType.monopolyMultiScore.id())) {
                multiScoreBuff = info.getBuff().remove(GlobalType.monopolyMultiScore.id());
            }
            if (request.type == 1) {
                info.addScore(conf.getNormalDiceScore() * multiScoreBuff);
                number = MonopolyService.instance.getRoll(nodes, info.getNodeId() - 1);
            } else if (request.type == 2) {
                info.addScore(conf.getSeniorDiceScore() * multiScoreBuff);
                int nextId = info.getNextHit(nodes);
                if (nextId == 0) {
                    number = 6;
                } else {
                    number = (nextId + nodes.size() - info.getNodeId()) % nodes.size();
                }
            }
            multiScoreBuff = 1;
            rollNumbers.add(number);
            numbers.add(number);
            RewardService.getInstance().pay(user, request.type == 1 ? GlobalType.monopolyNormalDice.id() : GlobalType.monopolySeniorDice.id(), 1);
            FourthAnniversaryBpActivityService.instance.recordBpTask(user.getId(), GameEnums.FourthAnniversaryBpTask.Roll);
            node = nodes.get((info.getNodeId() - 1 + number) % nodes.size());
            if (!info.getHits().contains(node.getNid())) {
                if (node.getType() == MonopolyNodeType.Task) {
                    info.getTasks().put(node.getNodeId(), 0);
                    info.getStatus().put(node.getNodeId(), MonopolyTaskStatus.notFinish.id());
                } else if (node.getType() == MonopolyNodeType.Reward) {
                    int multiRewardBuff = 1;
                    if (info.getBuff().containsKey(GlobalType.monopolyMultiReward.id())) {
                        multiRewardBuff = info.getBuff().remove(GlobalType.monopolyMultiReward.id());
                    }
                    rewards = RewardUtil.combine(rewards, RewardUtil.multiRewards(node.getRewards(), multiRewardBuff));
                    RewardService.getInstance().giveRewards(user, rewards);
                } else if (node.getType() == MonopolyNodeType.Event) {
                    for (Reward reward : node.getRewards()) {
                        if (reward.getId() == GlobalType.monopolyMultiReward.id() || reward.getId() == GlobalType.monopolyMultiScore.id()) {
                            info.getBuff().put(reward.getId(), reward.getCount());
                        } else if (GlobalType.isMonopolyDiceItem(reward.getId())) {
                            RewardService.getInstance().giveReward(user, reward.getId(), reward.getCount());
                        } else if (reward.getId() == GlobalType.monopolyScore.id()) {
                            info.addScore(reward.getCount());
                        }
                    }
                }
                info.getHits().add(node.getNid());
                if (info.getHits().size() == nodes.size()) {
                    if (conf.getCircleRewards().containsKey(info.getTurn())) {
                        resp.turnRewards = conf.getCircleRewards().get(info.getTurn());
                        RewardService.getInstance().giveRewards(user, conf.getCircleRewards().get(info.getTurn()));
                    }
                    if (!info.hasTask()) {
                        info.setTurn(info.getTurn() + 1);
                        info.setHits(Lists.newArrayList(1));
                        info.setNodeId(1);
                        resp.nextTurn = true;
                        nodes = conf.getMonopolyMap(info.getTurn());
                        node = nodes.get(0);
                    }
                    info.setNodeId(node.getNid());
                    break;
                }
            }
            info.setNodeId(node.getNid());
        }
        ActivityService.instance.update(info);
        FourthAnniversaryBpActivityService.instance.recordBpTask(user.getId(), GameEnums.FourthAnniversaryBpTask.Act3041Coin, info.getScore() - oldScore);
        resp.rollNumbers = rollNumbers;
        resp.numbers = numbers;
        resp.rewards = rewards;
        resp.nodeId = node.getNid();
        resp.turn = node.getCid();
        resp.map = MonopolyService.instance.getMapView(info, (resp.nextTurn != null && resp.nextTurn) ? conf.getMonopolyMap(info.getTurn()) : null, conf);
        resp.score = info.getScore();
        resp.buff = MonopolyService.instance.getBuffView(info);
        resp.stages = MonopolyService.instance.getStageView(info, conf);
        resp.tasks = MonopolyService.instance.getTaskViews(conf, info);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCMonopolyRoll.Response roll(RequestContext context, RPCMonopolyRoll.Request request) {
        RPCMonopolyRoll.Response resp = new RPCMonopolyRoll.Response();
        UserInfo user = context.getUser();
        MonopolyConf conf = MonopolyManager.instance.getCurrentActivityConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "monopoly activity not exist!");
        UserMonopolyActInfo info = MonopolyService.instance.getOrCreateActInfo(user.getId(), conf.getBase().getId());
        List<MonopolyMapNode> nodes = conf.getMonopolyMap(info.getTurn());
        Assertion.isFalse(info.getHits().size() == nodes.size() && !info.hasTask(), RPCErrorType.ErrorDataError,
                "user %d monopoly turn %d all hit", user.getId(), info.getTurn());
        int number = request.number != null ? request.number : 0;
        int multiScoreBuff = 1;
        int oldScore = info.getScore();
        if (info.getBuff().containsKey(GlobalType.monopolyMultiScore.id())) {
            multiScoreBuff = info.getBuff().remove(GlobalType.monopolyMultiScore.id());
        }
        if (request.type == 1) {
            info.addScore(conf.getNormalDiceScore() * multiScoreBuff);
            number = MonopolyService.instance.getRoll(nodes, info.getNodeId() - 1);
        } else if (request.type == 2) {
            Assertion.isTrue(number >= 1 && number <= 6, RPCErrorType.ErrorDataError,
                    "monopoly user %d acitivty %d senior dice choose number %d error", user.getId(), conf.getBase().getId(), number);
            info.addScore(conf.getSeniorDiceScore() * multiScoreBuff);
        }
        resp.rollNumber = number;
        RewardService.getInstance().pay(user, request.type == 1 ? GlobalType.monopolyNormalDice.id() : GlobalType.monopolySeniorDice.id(), 1);
        resp.number = number;
        MonopolyMapNode node = nodes.get((info.getNodeId() - 1 + number) % nodes.size());
        if (!info.getHits().contains(node.getNid())) {
            if (node.getType() == MonopolyNodeType.Task) {
                info.getTasks().put(node.getNodeId(), 0);
                info.getStatus().put(node.getNodeId(), MonopolyTaskStatus.notFinish.id());
                resp.task = MonopolyService.instance.getTaskView(conf, node.getNodeId(), 0, MonopolyTaskStatus.notFinish.id(), user.getLanguage());
            } else if (node.getType() == MonopolyNodeType.Reward) {
                int multiRewardBuff = 1;
                if (info.getBuff().containsKey(GlobalType.monopolyMultiReward.id())) {
                    multiRewardBuff = info.getBuff().remove(GlobalType.monopolyMultiReward.id());
                }
                List<Reward> rewards = RewardUtil.multiRewards(node.getRewards(), multiRewardBuff);
                resp.rewards = rewards;
                RewardService.getInstance().giveRewards(user, rewards);
            } else if (node.getType() == MonopolyNodeType.Event) {
                for (Reward reward : node.getRewards()) {
                    if (reward.getId() == GlobalType.monopolyMultiReward.id() || reward.getId() == GlobalType.monopolyMultiScore.id()) {
                        info.getBuff().put(reward.getId(), reward.getCount());
                    } else if (GlobalType.isMonopolyDiceItem(reward.getId())) {
                        RewardService.getInstance().giveReward(user, reward.getId(), reward.getCount());
                    } else if (reward.getId() == GlobalType.monopolyScore.id()) {
                        info.addScore(reward.getCount());
                    }
                }
            }
            info.getHits().add(node.getNid());
            if (info.getHits().size() == nodes.size()) {
                if (conf.getCircleRewards().containsKey(info.getTurn())) {
                    resp.turnRewards = conf.getCircleRewards().get(info.getTurn());
                    RewardService.getInstance().giveRewards(user, conf.getCircleRewards().get(info.getTurn()));
                }
                if (!info.hasTask()) {
                    info.setTurn(info.getTurn() + 1);
                    info.setHits(Lists.newArrayList(1));
                    info.setNodeId(1);
                    resp.nextTurn = true;
                    nodes = conf.getMonopolyMap(info.getTurn());
                    node = nodes.get(0);
                }
            }
        }
        info.setNodeId(node.getNid());
        ActivityService.instance.update(info);
        FourthAnniversaryBpActivityService.instance.recordBpTask(user.getId(), GameEnums.FourthAnniversaryBpTask.Roll);
        FourthAnniversaryBpActivityService.instance.recordBpTask(user.getId(), GameEnums.FourthAnniversaryBpTask.Act3041Coin, info.getScore() - oldScore);
        resp.nodeId = node.getNid();
        resp.turn = node.getCid();
        resp.map = MonopolyService.instance.getMapView(info, (resp.nextTurn != null && resp.nextTurn) ? conf.getMonopolyMap(info.getTurn()) : null, conf);
        resp.score = info.getScore();
        resp.buff = MonopolyService.instance.getBuffView(info);
        resp.stages = MonopolyService.instance.getStageView(info, conf);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCMonopolyTaskOP.Response taskOp(RequestContext context, RPCMonopolyTaskOP.Request request) {
        RPCMonopolyTaskOP.Response resp = new RPCMonopolyTaskOP.Response();
        UserInfo user = context.getUser();
        MonopolyConf conf = MonopolyManager.instance.getCurrentActivityConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "monopoly activity not exist!");
        UserMonopolyActInfo info = MonopolyService.instance.getOrCreateActInfo(user.getId(), conf.getBase().getId());
        for (int taskId : request.taskIds) {
            Assertion.isTrue(MonopolyMapNode.getCid(taskId) == conf.getRealTurn(info.getTurn()), RPCErrorType.ErrorDataError,
                    "monopoly user %d activity %d taskId %d not in this turn %d", user.getId(), conf.getBase().getId(), taskId, info.getTurn());
            if (request.type == 1) {
                int status = info.getStatus().getOrDefault(taskId, MonopolyTaskStatus.notFinish.id());
                Assertion.isTrue(status == MonopolyTaskStatus.notFinish.id(), RPCErrorType.ErrorDataError,
                        "monopoly user %d activity %d taskId %d status %d error!", user.getId(), conf.getBase().getId(), taskId, status);
                int count = info.getTasks().getOrDefault(taskId, 0);
                MonopolyTask taskConf = conf.getTasks().get(taskId);
                Assertion.notNull(taskConf, RPCErrorType.ErrorDataError, "monopoly user %d activity %d taskId % conf error!",
                        user.getId(), conf.getBase().getId(), taskId);
                Assertion.isTrue(count >= taskConf.getTarget(), RPCErrorType.ErrorDataError,
                        "monopoly user %d activity %d taskId % not finish target %d current %d", user.getId(),
                        conf.getBase().getId(), taskId, taskConf.getTarget(), count);
                RewardService.getInstance().giveRewards(user, taskConf.getRewards());
                info.getStatus().put(taskId, MonopolyTaskStatus.finish.id());
            } else if (request.type == 2) {
                info.getStatus().put(taskId, MonopolyTaskStatus.giveUp.id());
            }
        }
        List<MonopolyMapNode> nodes = conf.getMonopolyMap(info.getTurn());
        if (info.getHits().size() == nodes.size() && !info.hasTask()) {
            info.setTurn(info.getTurn() + 1);
            info.setHits(Lists.newArrayList(1));
            resp.nextTurn = true;
            nodes = conf.getMonopolyMap(info.getTurn());
            MonopolyMapNode node = nodes.get(0);
            info.setNodeId(node.getNid());
            resp.nodeId = node.getNid();
            resp.turn = info.getTurn();
        }
        ActivityService.instance.update(info);
        ViewMonopolyMap map = MonopolyService.instance.getMapView(info, nodes, conf);
        resp.map = map;
        resp.tasks = MonopolyService.instance.getTaskViews(conf, info);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCMonopolyGetStageReward.Response getStageReward(RequestContext context, RPCMonopolyGetStageReward.Request request) {
        RPCMonopolyGetStageReward.Response resp = new RPCMonopolyGetStageReward.Response();
        UserInfo user = context.getUser();
        MonopolyConf conf = MonopolyManager.instance.getCurrentActivityConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "monopoly activity not exist!");
        UserMonopolyActInfo info = MonopolyService.instance.getOrCreateActInfo(user.getId(), conf.getBase().getId());
        Map<Integer, List<Reward>> stageRewards = conf.getPointRewards();
        Assertion.isTrue(stageRewards.containsKey(request.point), RPCErrorType.ErrorDataError,
                "user %d stage reward point %d conf is null", user.getId(), request.point);
        Assertion.isTrue(info.getStageStatus().getOrDefault(request.point, 0) == 0, RPCErrorType.ErrorDataError,
                "user %d stage reward %d already get", user.getId(), request.point);
        info.getStageStatus().put(request.point, 1);
        ActivityService.instance.update(info);
        List<Reward> rewards = stageRewards.get(request.point);
        RewardService.getInstance().giveRewards(user, rewards);
        PopPanelSuitActivityService.instance.addSuitPart(user.getId(), rewards);
        resp.stages = MonopolyService.instance.getStageView(info, conf);
        resp.rewards = rewards;
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return resp;
    }

}
