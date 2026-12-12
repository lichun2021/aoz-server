package com.camelgames.doomsdayserver.rpc.impl;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map.Entry;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.RealmExciteActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.RealmExciteActivityConf.ExciteRewardConf;
import com.camelgames.doomsdayserver.bean.activity.common.RealmExciteActivityConf.ExciteStageConf;
import com.camelgames.doomsdayserver.bean.activity.common.RealmExciteActivityConf.ExciteTaskConf;
import com.camelgames.doomsdayserver.bean.activity.common.RealmExciteActivityConf.ExciteTaskGroupConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserRealmExciteAlli;
import com.camelgames.doomsdayserver.bean.activity.user.UserRealmExciteUser;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryRealmExciteInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryRealmExciteRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryRealmExciteReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardRealmExciteBox;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRealmExciteBox;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRealmExciteTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRealmExciteTaskGroup;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserRealmExciteService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.common.RealmExciteActivityManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;

@RPCAnnotation
public class RealmExciteHandler {

    @RPCMethodAnnotation
    public RPCQueryRealmExciteInfo.Response RPCQueryRealmExciteInfo(RequestContext context, RPCQueryRealmExciteInfo.Request request) {
        UserInfo user = context.getUser();
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityNoExists, "user %d act conf is null", user.getId());

        UserRealmExciteService.instance.refreshTaskUser(user.getId());

        UserRealmExciteUser taskUser = UserRealmExciteService.instance.findUserTask(user.getId(), actConf.getId());
        Assertion.notNull(taskUser, RPCErrorType.ErrorDataError, "user %d excite data is null", user.getId());

        List<ViewRealmExciteBox> boxs = Lists.newArrayList();
        for (ExciteStageConf conf : actConf.findStageListByCityLvl(taskUser.getCityLvl())) {
            ViewRealmExciteBox box = new ViewRealmExciteBox();
            box.boxId = conf.getStageId();
            box.score = conf.getTarVal();
            box.status = 0;
            if (taskUser.hasFinishStage(conf.getTarVal())) {
                box.status = 1;
            }
            if (taskUser.hasRewardStage(conf.getStageId())) {
                box.status = 2;
            }
            box.rewards = conf.getReward();
            boxs.add(box);
        }
        Collections.sort(boxs, new Comparator<ViewRealmExciteBox>() {
            @Override
            public int compare(ViewRealmExciteBox arg0, ViewRealmExciteBox arg1) {
                return Long.compare(arg0.score, arg1.score);
            }
        });

        Multimap<Integer, ViewRealmExciteTask> groupMap = ArrayListMultimap.create();
        for (ExciteTaskConf taskConf : actConf.getTaskConfMap().values()) {
            if (taskConf.isValid(user.getId())) {
                ViewRealmExciteTask view = new ViewRealmExciteTask();
                view.showOrder = taskConf.getShowOrder();
                view.taskId = taskConf.getConfId();
                view.desc = actConf.getBase().getContent3("" + taskConf.getConfId(), user.getLanguage());
                view.conditions = actConf.getConditions(taskConf.getConfId());
                groupMap.put(taskConf.getGroupId(), view);
            }
        }

        List<ViewRealmExciteTaskGroup> groups = Lists.newArrayList();
        for (Entry<Integer, Collection<ViewRealmExciteTask>> ent : groupMap.asMap().entrySet()) {
            ExciteTaskGroupConf groupConf = actConf.getGroupConfMap().get(ent.getKey());
            ViewRealmExciteTaskGroup group = new ViewRealmExciteTaskGroup();
            group.groupId = groupConf.getGroupId();
            group.groupOrder = groupConf.getGroupOrder();
            group.groupId = groupConf.getGroupId();
            group.title = actConf.getBase().getContent3(groupConf.getGroupTitle(), user.getLanguage());
            group.desc = actConf.getBase().getContent3(groupConf.getGroupContent(), user.getLanguage());
            group.pic = groupConf.getPic();
            for (ViewRealmExciteTask c : ent.getValue()) {
                group.taskGroups.add(c);
            }
            Collections.sort(group.taskGroups, new Comparator<ViewRealmExciteTask>() {
                @Override
                public int compare(ViewRealmExciteTask o1, ViewRealmExciteTask o2) {
                    return Integer.compare(o1.showOrder, o2.showOrder);
                }
            });
            groups.add(group);
        }
        Collections.sort(groups, new Comparator<ViewRealmExciteTaskGroup>() {
            @Override
            public int compare(ViewRealmExciteTaskGroup o1, ViewRealmExciteTaskGroup o2) {
                return Integer.compare(o1.groupOrder, o2.groupOrder);
            }
        });

        RPCQueryRealmExciteInfo.Response resp = new RPCQueryRealmExciteInfo.Response();
        resp.alliScore = UserRealmExciteService.instance.getAlliScore(actConf.getId(), user.getAllianceId());
        resp.alliRank = UserRealmExciteService.instance.getAlliRank(actConf.getId(), user.getAllianceId());
        resp.userScore = UserRealmExciteService.instance.getUserScore(actConf.getId(), user.getId());
        resp.userRank = UserRealmExciteService.instance.getUserRank(actConf.getId(), user.getId());
        resp.desc = actConf.getBase().getContent3("3", user.getLanguage());
        resp.boxes = boxs;
        resp.taskGroups = groups;
        resp.minContribute = actConf.findMinContribute(taskUser.getCityLvl());
        resp.curContribute = UserRealmExciteService.instance.getCurContribute(user.getId(), actConf.getId(), user.getAllianceId());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCQueryRealmExciteRank.Response RPCQueryRealmExciteRank(RequestContext context, RPCQueryRealmExciteRank.Request request) {
        UserInfo user = context.getUser();
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityNoExists, "user %d act conf is null", user.getId());
        List<MessageBase> views = Lists.newArrayList();
        int selfRank = -1;
        if (request.rankType == 1) {
            List<UserRealmExciteAlli> list = GameStorageManager.getInstance().getDbTool().queryList("select * from " + UserRealmExciteAlli.EntryTableName + " where activity_id=" + actConf.getId()
                    + " and score>0 order by score desc, alliance_id asc limit 100", UserRealmExciteAlli.class, new Object[] {});
            int rank = 1;
            for (UserRealmExciteAlli taskAlli : list) {
                WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(taskAlli.getAllianceId());
                if (wa == null) {
                    continue;
                }
                ViewAlliance view = ViewService.instance.createAllianceSimpleView(wa);
                view.commnRankScore = taskAlli.getScore();
                view.commonRankIndex = rank;
                views.add(view);
                if (taskAlli.getAllianceId() == user.getAllianceId()) {
                    selfRank = rank;
                }
                rank++;
            }
            if (selfRank < 0) {
                selfRank = UserRealmExciteService.instance.getAlliRank(actConf.getId(), user.getAllianceId());
            }
        } else {
            List<UserRealmExciteUser> list = GameStorageManager.getInstance().getDbTool().queryList("select * from " + UserRealmExciteUser.EntryTableName + " where activity_id=" + actConf.getId()
                    + " and score>0 order by score desc, user_id asc limit 100", UserRealmExciteUser.class, new Object[] {});
            int rank = 1;
            for (UserRealmExciteUser taskUser : list) {
                ViewUserSimple view = ViewService.instance.createUserInfoView(taskUser.getUserId());
                if (view == null) {
                    continue;
                }
                view.commnRankScore = taskUser.getScore();
                view.commonRankIndex = rank;
                views.add(view);
                if (taskUser.getUserId() == user.getId()) {
                    selfRank = rank;
                }
                rank += 1;
            }
            if (selfRank < 0) {
                selfRank = UserRealmExciteService.instance.getUserRank(actConf.getId(), user.getId());
            }
        }

        RPCQueryRealmExciteRank.Response resp = new RPCQueryRealmExciteRank.Response();
        resp.selfRank = selfRank;
        resp.ranks = views;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCQueryRealmExciteReward.Response queryRealmExciteInfo(RequestContext context, RPCQueryRealmExciteReward.Request request) {
        UserInfo user = context.getUser();
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityNoExists, "user %d act conf is null", user.getId());

        RPCQueryRealmExciteReward.Response resp = new RPCQueryRealmExciteReward.Response();
        for (ExciteRewardConf conf : actConf.getAlliRewardList()) {
            resp.alliRewards.add(conf.toView());
        }
        for (ExciteRewardConf conf : actConf.getUserRewardList()) {
            resp.userRewards.add(conf.toView());
        }
        return resp;
    }

    @RPCMethodAnnotation
    public void RPCRewardRealmExciteBox(RequestContext context, RPCRewardRealmExciteBox.Request request) {
        UserInfo user = context.getUser();
        RealmExciteActivityConf actConf = RealmExciteActivityManager.instance.getCurActs();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityNoExists, "user %d act conf is null", user.getId());

        UserRealmExciteUser taskUser = UserRealmExciteService.instance.findUserTask(user.getId(), actConf.getId());
        Assertion.notNull(taskUser, RPCErrorType.ErrorDataError, "user %d excite data is null", user.getId());

        ExciteStageConf conf = actConf.getStageConfMap().get(request.boxId);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d stage conf is null", user.getId());
        Assertion.isTrue(taskUser.hasFinishStage(conf.getTarVal()), RPCErrorType.ErrorDataError, "user %d stage not complete", user.getId());
        Assertion.isFalse(taskUser.hasRewardStage(conf.getStageId()), RPCErrorType.ErrorDataError, "user %d has reward stage", user.getId());
        taskUser.rewardStage(conf.getStageId());
        UserRealmExciteService.instance.updateUserTask(taskUser);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        RewardService.getInstance().giveRewards(user, conf.getReward());
    }

}
