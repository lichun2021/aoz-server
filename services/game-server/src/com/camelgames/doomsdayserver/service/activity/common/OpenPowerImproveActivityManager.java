package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPowerImproveActInfo;
import com.camelgames.doomsdayserver.bean.UserPowerImproveActRank;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerImproveConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetCommonRankInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewOpenPowerImproveRank;
import com.camelgames.doomsdayserver.schedule.CheckOpenPowerImproveActivityEvent;
import com.camelgames.doomsdayserver.schedule.CheckOpenPowerImproveInitEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OpenPowerImproveActivityService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class OpenPowerImproveActivityManager extends CommonActivityManager {

    public static OpenPowerImproveActivityManager instance;

    private Map<Long, OpenPowerImproveRanking> ranks = Maps.newHashMap();

    public OpenPowerImproveActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.OpenPowerImprove;
    }

    @Override
    public int getActivityLeftProcess(long userId, long activityId) {
        OpenPowerImproveConf conf = this.getActivityConf(activityId);
        if (conf == null) {
            return GameEnums.ActivityLeftProcessValue.ActNoOpenOrNoExist.id();
        }
        UserPowerImproveActRank info = OpenPowerImproveActivityService.instance.findInfo(userId, activityId);
        if (info == null) {
            return GameEnums.ActivityLeftProcessValue.NoLeft.id();
        }
        int remain = 0;
        List<Long> taskScore = info.getTaskScore();
        List<Long> taskTarget = info.getTaskTarget();
        List<Integer> taskStatus = info.getTaskStatus();
        for (int i = 0; i < taskScore.size(); i++) {
            if (taskStatus.get(i) == 0 && taskScore.get(i) >= taskTarget.get(i)) {
                remain++;
            }
        }

        return remain > 0 ? remain : GameEnums.ActivityLeftProcessValue.NoLeft.id();
    }
    
    public List<Long> getActTips(long userId) {
        List<Long> result = new ArrayList<>();
        List<OpenPowerImproveConf> confs = getValidConfs();
        for (OpenPowerImproveConf conf : confs) {
            UserPowerImproveActRank info = OpenPowerImproveActivityService.instance.findInfo(userId, conf.getBase().getId());
            if (info == null) {
                continue;
            }
            int remain = 0;
            List<Long> taskScore = info.getTaskScore();
            List<Long> taskTarget = info.getTaskTarget();
            List<Integer> taskStatus = info.getTaskStatus();
            for (int i = 0; i < taskScore.size(); i++) {
                if (taskStatus.get(i) == 0 && taskScore.get(i) >= taskTarget.get(i)) {
                    remain++;
                }
            }
            if (remain > 0) {
                result.add(conf.getBase().getId());
                result.add(Long.valueOf(remain));
            }
        }
        return result;
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new OpenPowerImproveConf();
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        for (CommonActivityConf conf : activityList) {
            if (conf instanceof OpenPowerImproveConf) {
                OpenPowerImproveConf opiConf = (OpenPowerImproveConf) conf;
                if (opiConf.isViewValid()) {
                    UserPowerImproveActInfo info = OpenPowerImproveActivityService.instance
                            .findActInfoByActId(conf.getBase().getId());
                    if (info != null) {
                        ActivityExhibitionItem item = opiConf.toExhibitonItem(info, language);
                        if (item != null) {
                            retList.add(item);
                        }
                    }
                }
            }
        }
        return retList;
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(long userId) {
        List<ActivityExhibitionItem> result = new ArrayList<>();
        for (CommonActivityConf conf : activityList) {
            if (conf instanceof OpenPowerImproveConf) {
                OpenPowerImproveConf opiConf = (OpenPowerImproveConf) conf;
                if (opiConf.isViewValid()) {
                    ActivityExhibitionItem item = opiConf.toExhibitonItem(userId);
                    if (item != null) {
                        result.add(item);
                    }
                }
            }
        }
        return result;
    }

    public List<OpenPowerImproveConf> getValidConfs() {
        List<OpenPowerImproveConf> ret = Lists.newArrayList();
        for (CommonActivityConf conf : activityList) {
            if (conf instanceof OpenPowerImproveConf) {
                OpenPowerImproveConf opiConf = (OpenPowerImproveConf) conf;
                if (opiConf.isValid()) {
                    ret.add(opiConf);
                }
            }
        }
        return ret;
    }

    public OpenPowerImproveConf getActivityConf(long activityId) {
        if (activityConfMap.containsKey(activityId)) {
            return (OpenPowerImproveConf) activityConfMap.get(activityId);
        }
        return null;
    }
    
    @Override
    public boolean updateActivityConf(ActivityBaseConf newConf) {
        return addActivityConf(newConf);
    }

    @Override
    protected void onAddOrUpdateConf(CommonActivityConf conf) {
        if (conf.getBase().getType() != ActivityType.OpenPowerImprove) {
            return;
        }
        LoggerService.debug("OpenPowerImproveActivityManager onAddOrUpdateConf activityId=" + conf.getBase().getId());
        UserPowerImproveActInfo info = OpenPowerImproveActivityService.instance
                .findActInfoByActId(conf.getBase().getId());
        if (info == null) {
            // 启一个定时器每分钟检查开服时间并创建
            ScheduleEventManager.instance.submit(new CheckOpenPowerImproveInitEvent(conf.getBase().getId()));
        } else {
            int startTime = info.getStartTime();
            long delay = Math.max(0, startTime - Time.nowInt()) * Time.Second;
            ScheduleEventManager.instance.submit(new CheckOpenPowerImproveActivityEvent(conf.getBase().getId(), delay));
        }
    }

    public void loadOpenPowerImprove(JdbcDBTool dbTool) {
        LoggerService.debug("loadOpenPowerImprove rank start");
        for (CommonActivityConf conf : activityList) {
            if (conf instanceof OpenPowerImproveConf) {
                OpenPowerImproveConf opiConf = (OpenPowerImproveConf) conf;
                if (opiConf.isGoingValid()) {
                    LoggerService.debug("loadOpenPowerImprove rank activityId {} ", conf.getBase().getId());
                    OpenPowerImproveRanking ranking = new OpenPowerImproveRanking();
                    List<UserPowerImproveActRank> rankList = dbTool.queryList("select * from "
                            + UserPowerImproveActRank.EntryTableName + " where activity_id = " + conf.getBase().getId(),
                            UserPowerImproveActRank.class, new Object[] {});
                    for (UserPowerImproveActRank rank : rankList) {
                        ranking.recordRanking(rank.getUserId(), rank.getScore(), rank.getRefreshTime());
                    }
                    ranks.put(conf.getBase().getId(), ranking);
                }
            }
        }
        LoggerService.debug("loadOpenPowerImprove rank end");
    }
    
    public OpenPowerImproveRanking initRanking(long activityId) {
        OpenPowerImproveRanking ranking = new OpenPowerImproveRanking();
        ranks.put(activityId, ranking);
        return ranking;
    }
    
    public OpenPowerImproveRanking getRanking(long activityId) {
        return ranks.get(activityId);
    }
    
    public void removeUserRanks(long userId) {
        for (OpenPowerImproveRanking rank : ranks.values()) {
            rank.removeUser(userId);
        }
    }

    public RPCGetCommonRankInfo.Response getOpenPowerImproveRank(UserInfo user, long activityId) {
        RPCGetCommonRankInfo.Response resp = new RPCGetCommonRankInfo.Response();
        OpenPowerImproveRanking ranking = ranks.get(activityId);
        if (ranking == null) {
            return resp;
        }
        List<RankUnit> units = ranking.topN(100);
        for (RankUnit unit : units) {
            if (unit.getScore() == 0) {
                continue;
            }
            resp.ranks.add(createRankView(unit));
        }
        if (user != null) {
            RankUnit unit = ranking.findById(user.getId());
            if (unit.getScore() > 0) {
                resp.selfRank = createRankView(unit);
            }
        }
        return resp;
    }

    public ViewOpenPowerImproveRank createRankView(RankUnit unit) {
        ViewOpenPowerImproveRank view = new ViewOpenPowerImproveRank();
        WorldUser wu = WorldUserManager.getInstance().getUserRead(unit.getId());
        view.userId = wu.getId();
        view.name = wu.getName();
        view.icon = wu.getSystemIcon();
        view.customIcon = wu.getCustomIcon();
        view.iconBox = wu.getIconBox();
        if (wu.hasAlliance()) {
            WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(wu.getAllianceId());
            view.allianceShortName = wa.getShortName();
        } else {
            view.allianceShortName = "";
        }
        view.commonRankIndex = unit.getIndex();
        view.commnRankScore = unit.getScore();
        return view;
    }
}
