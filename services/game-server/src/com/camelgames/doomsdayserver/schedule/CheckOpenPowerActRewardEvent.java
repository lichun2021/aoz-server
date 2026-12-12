package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.OpenPowerCategory;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserPowerStatistic;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerActConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerActConf.OpenPowerActTaskConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenPowerActInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenPowerActRank;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenPowerActTask;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarMailManager;
import com.camelgames.doomsdayserver.service.OpenPowerActService;
import com.camelgames.doomsdayserver.service.activity.common.OpenPowerActManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CheckOpenPowerActRewardEvent extends ScheduleEvent {

    public CheckOpenPowerActRewardEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted())
            return;
        checkTaskMail();
        long now = Time.nowLong();
        List<UserOpenPowerActInfo> actInfos = OpenPowerActService.instance.getStorageManager().getDbTool().queryList("select * from " + UserOpenPowerActInfo.EntryTableName
                + " where reward_time=0 and end_time<" + now, UserOpenPowerActInfo.class, new Object[] {});
        for (UserOpenPowerActInfo actInfo : actInfos) {
            OpenPowerActConf actConf = OpenPowerActManager.instance.getActById(actInfo.getActivityId());
            if (actConf == null || actConf.getLastRankIdx() <= 0) {
                continue;
            }
            List<Map> resultItems = OpenPowerActService.instance.getStorageManager().getDbTool().getList("select user_id as u, troop+building+academy_tech+defence+equip+pure+pet+badge as p from "
                    + UserPowerStatistic.EntryTableName + " order by p desc limit " + actConf.getLastRankIdx(), new Object[] {});
            StringBuilder v1 = new StringBuilder();
            v1.append("\r\n");
            int idx = 1;
            for (Map resultItem : resultItems) {
                List<Reward> rewards = actConf.getRankRewards(idx);
                long userId = ((Number) resultItem.get("u")).longValue();
                long power = ((Number) resultItem.get("p")).longValue();
                UserOpenPowerActRank rank = new UserOpenPowerActRank();
                rank.setUserId(userId);
                rank.setActivityId(actInfo.getActivityId());
                rank.setEnterTime(now);
                rank.setRank(idx);
                rank.setPower(power);
                rank.setRewardTime(now);
                rank.setReward(RewardUtil.toList(rewards));
                OpenPowerActService.instance.createRank(rank);

                OpenPowerActService.instance.createMail(userId, OpenPowerCategory.Rank, String.valueOf(idx), rewards);

                if (idx <= 10) {
                    WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                    if (wu != null) {
                        if (wu.hasAlliance()) {
                            WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(wu.getAllianceId());
                            if (wa != null) {
                                v1.append("(" + wa.getShortName() + ")");
                            }
                        }
                        v1.append(wu.getName() + "\r\n");
                    }
                }
                idx++;
            }

            List<Long> activeUsers = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
            for (long userId : activeUsers) {
                if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                    continue;
                }
                OpenPowerActService.instance.createMail(userId, OpenPowerCategory.Top10, v1.toString(), new ArrayList<Reward>());
            }

            actInfo.setRewardTime(Time.nowLong());
            OpenPowerActService.instance.updateInfo(actInfo);
        }
    }

    private void checkTaskMail() {
        List<Long> expiredAct = OpenPowerActService.instance.getStorageManager().getDbTool().getJdbcTemplate().queryForList("select activity_id from " + UserOpenPowerActInfo.EntryTableName
                + " where end_time<" + Time.nowLong(), Long.class);
        List<Long> temp = Lists.newArrayList();
        for (long actId : expiredAct) {
            OpenPowerActConf actConf = OpenPowerActManager.instance.getActById(actId);
            if (actConf == null) {
                temp.add(actId);
            }
        }
        expiredAct.removeAll(temp);
        if (expiredAct.isEmpty())
            return;
        List<UserOpenPowerActTask> tasks = OpenPowerActService.instance.getStorageManager().getDbTool().queryList("select * from " + UserOpenPowerActTask.EntryTableName + " where activity_id in ("
                + GameUtility.convertListToString(expiredAct) + ") and reward_time=0 and cur_val>=tar_val", UserOpenPowerActTask.class, new Object[] {});
        for (UserOpenPowerActTask task : tasks) {
            OpenPowerActConf actConf = OpenPowerActManager.instance.getActById(task.getActivityId());
            if (actConf == null)
                continue;
            OpenPowerActTaskConf conf = actConf.getTask(task.getTargetValue());
            if (conf == null)
                continue;
            task.setRewardTime(Time.nowLong());
            OpenPowerActService.instance.updateTask(task);
            if (WorldUserManager.getInstance().isLocalUser(task.getUserId())) {
                OpenPowerActService.instance.createMail(task.getUserId(), OpenPowerCategory.Task, String.valueOf(task.getTargetValue()), conf.getReward());
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}