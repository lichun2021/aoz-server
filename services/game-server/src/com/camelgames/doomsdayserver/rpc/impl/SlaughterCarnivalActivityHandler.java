package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.SlaughterCarnivalActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SlaughterCarnivalActivityConf.LevelRewardConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserSlaughterCarnivalActivity;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCureSlaughterCarnival;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetCommonRankInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCHarvestSlaughterCarnival;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQuerySlaughterCarnivalActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQuerySlaughterCarnivalRules;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSpeedUpSlaughterCarnival;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.SlaughterCarnivalActivityService;
import com.camelgames.doomsdayserver.service.activity.common.SlaughterCarnivalActivityManager;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@RPCAnnotation
public class SlaughterCarnivalActivityHandler {

    @RPCMethodAnnotation
    public RPCQuerySlaughterCarnivalActivity.Response querySlaughterCarnival(RequestContext context, RPCQuerySlaughterCarnivalActivity.Request request) {
        SlaughterCarnivalActivityConf conf = SlaughterCarnivalActivityManager.instance.getActivity(request.id);
        Assertion.isTrue(conf != null, RPCErrorType.ErrorActivityNoExists, "can not find slaughter carnival activity!");
        UserInfo user = context.getUser();

        int timeNow = Time.nowInt();
        UserSlaughterCarnivalActivity userSlaughter = SlaughterCarnivalActivityService.instance.findUserSlaughterInfo(user.getId(), request.id);
        RPCQuerySlaughterCarnivalActivity.Response response = new RPCQuerySlaughterCarnivalActivity.Response();

        int startLeftTime = conf.getBase().getBeginTime() - timeNow;
        if (startLeftTime > 0) {
            response.startLeftTime = startLeftTime;
        }

        int endLeftTime = conf.getBase().getEndTime() - timeNow;
        if (endLeftTime > 0) {
            response.endLeftTime = endLeftTime;
        }

        if (endLeftTime <= 0) {
            SlaughterCarnivalActivityService.instance.autoFinishCure(userSlaughter);
            RPCGetCommonRankInfo.Response rankResponse = RankBoardHandler.getSlaughterCarnivalActivityRank(user, request.id);
            response.ranks = rankResponse.ranks;
        }

        response.score = userSlaughter.getScore();

        if (response.score > 0) {
            Ranking ranking = SlaughterCarnivalActivityService.instance.loadAndGetRankData(request.id);
            RankUnit rankUnit = ranking.findById(user.getId());
            if (rankUnit != null) {
                response.rank = rankUnit.getIndex() + 1;
            }
        }

        response.woundSoldiers = GameUtility.convertMapToIntList(userSlaughter.getWoundMap());
        response.cureSoldiers = GameUtility.convertMapToIntList(userSlaughter.getCureMap());
        if (response.cureSoldiers.size() > 0) {
            long cureLeftTime = userSlaughter.getCureFinishTime() - Time.nowLong();
            response.cureLeftTime = cureLeftTime > 0 ? Math.max(1, (int) (cureLeftTime / 1000)) : 0;
        }

        if (request.needDesc != null && request.needDesc.booleanValue()) {
            response.desc = conf.getBase().getContent(user.getLanguage());
            LevelRewardConf levelRewardConf = conf.getTaskRewardConf(userSlaughter.getTaskLevel());
            response.targets = Lists.newArrayList();
            for (int i = 0; i < levelRewardConf.getStageCount(); ++i) {
                ActivityTask viewTask = new ActivityTask();
                viewTask.target = levelRewardConf.getStageRewardConf(i).target;
                viewTask.rewards = levelRewardConf.getStageRewardConf(i).rewards;
                response.targets.add(viewTask);
            }
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCCureSlaughterCarnival.Response cureSlaughterCarnival(RequestContext context, RPCCureSlaughterCarnival.Request request) {
        SlaughterCarnivalActivityConf conf = SlaughterCarnivalActivityManager.instance.getActivity(request.id);
        Assertion.isTrue(conf != null && Time.nowInt() < conf.getViewEndTime(), RPCErrorType.ErrorActivityNoExists,
                "can not find slaughter carnival activity!");
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        UserSlaughterCarnivalActivity userSlaughter = SlaughterCarnivalActivityService.instance.findUserSlaughterInfo(user.getId(), request.id);
        Assertion.isTrue(userSlaughter.getCureMap().size() == 0, "has cured troop, need harvest first!");
        SlaughterCarnivalActivityService.instance.cureTroop(userSlaughter, request.productionsList, request.directComplete);
        RPCCureSlaughterCarnival.Response response = new RPCCureSlaughterCarnival.Response();
        response.cureSoldiers = GameUtility.convertMapToIntList(userSlaughter.getCureMap());
        response.woundSoldiers = GameUtility.convertMapToIntList(userSlaughter.getWoundMap());
        long cureLeftTime = userSlaughter.getCureFinishTime() - Time.nowLong();
        response.cureLeftTime = cureLeftTime > 0 ? Math.max(1, (int) (cureLeftTime / 1000)) : 0;
        SlaughterCarnivalActivityManager.instance.sendActivity(conf, user);
        return response;
    }

    @RPCMethodAnnotation
    public void harvestSlaughterCarnival(RequestContext context, RPCHarvestSlaughterCarnival.Request request) {
        SlaughterCarnivalActivityConf conf = SlaughterCarnivalActivityManager.instance.getActivity(request.id);
        Assertion.isTrue(conf != null && Time.nowInt() < conf.getViewEndTime(), RPCErrorType.ErrorActivityNoExists,
                "can not find slaughter carnival activity!");
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        UserSlaughterCarnivalActivity userSlaughter = SlaughterCarnivalActivityService.instance.findUserSlaughterInfo(user.getId(), request.id);
        Assertion.isTrue(userSlaughter.getCureMap().size() > 0, "no cured troop!");
        Assertion.isTrue(userSlaughter.getCureFinishTime() < Time.nowLong(), "not finished! current time= %d , needtime=%d", Time.nowLong(),
                userSlaughter.getCureFinishTime());
        SlaughterCarnivalActivityService.instance.harvestTroop(userSlaughter);
        if (conf.isFinished() && !userSlaughter.hasSoldier()) {
            CommonResponse.addDeleteView(user.getId(), ActivityExhibitionItem.class, conf.getId());
        } else {
            SlaughterCarnivalActivityManager.instance.sendActivity(conf, user);
        }
    }

    @RPCMethodAnnotation
    public RPCSpeedUpSlaughterCarnival.Response speedUpSlaughterCarnival(RequestContext context, RPCSpeedUpSlaughterCarnival.Request request) {
        SlaughterCarnivalActivityConf conf = SlaughterCarnivalActivityManager.instance.getActivity(request.id);
        Assertion.isTrue(conf != null && Time.nowInt() < conf.getViewEndTime(), RPCErrorType.ErrorActivityNoExists,
                "can not find slaughter carnival activity!");
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        UserSlaughterCarnivalActivity userSlaughter = SlaughterCarnivalActivityService.instance.findUserSlaughterInfo(user.getId(), request.id);

        SlaughterCarnivalActivityService.instance.speedUp(userSlaughter, request.useMojo, request.speedUpItems);

        RPCSpeedUpSlaughterCarnival.Response response = new RPCSpeedUpSlaughterCarnival.Response();
        response.cureSoldiers = GameUtility.convertMapToIntList(userSlaughter.getCureMap());
        long cureLeftTime = userSlaughter.getCureFinishTime() - Time.nowLong();
        response.cureLeftTime = cureLeftTime > 0 ? Math.max(1, (int) (cureLeftTime / 1000)) : 0;
        SlaughterCarnivalActivityManager.instance.sendActivity(conf, user);
        return response;
    }

    @RPCMethodAnnotation
    public RPCQuerySlaughterCarnivalRules.Response querySlaughterCarnivalRules(RequestContext context, RPCQuerySlaughterCarnivalRules.Request request) {
        SlaughterCarnivalActivityConf conf = SlaughterCarnivalActivityManager.instance.getActivity(request.id);
        Assertion.isTrue(conf != null && Time.nowInt() < conf.getViewEndTime(), RPCErrorType.ErrorActivityNoExists,
                "can not find slaughter carnival activity!");

        RPCQuerySlaughterCarnivalRules.Response response = new RPCQuerySlaughterCarnivalRules.Response();
        response.rankRewards = conf.toRankRewardView();
        response.scorePoints = conf.toScorePointsView();
        return response;
    }

}
