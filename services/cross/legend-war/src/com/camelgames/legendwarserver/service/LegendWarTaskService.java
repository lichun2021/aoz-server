package com.camelgames.legendwarserver.service;

import com.camelgames.doomsdayserver.GameEnums.LegendWarStatus;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.LegendWarGoalConf;
import com.camelgames.doomsdayserver.configs.LegendWarGoalConfManger;
import com.camelgames.doomsdayserver.legendwar.bean.LegendUserInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWTask;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.legendwarserver.GameStorageManager;
import com.camelgames.legendwarserver.world.WorldLegendWar;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class LegendWarTaskService {

    public static LegendWarTaskService instance;

    protected GameStorageManager storageManager;

    public LegendWarTaskService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createTask(LegendWarFlagTask task) {
        this.storageManager.create(task);
    }

    public void updateTask(LegendWarFlagTask task) {
        this.storageManager.update(task);
    }

    public List<Integer> findExistsTasks(long warId, long userId) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select distinct max from " + LegendWarFlagTask.EntryTableName + " where war_id=" + warId
                + " and user_id=" + userId, Integer.class);
    }
    
    public Integer findExistsTasksCityLevel(long warId, long userId) {
        List<Integer> list = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select distinct city_level from " + LegendWarFlagTask.EntryTableName + " where war_id=" + warId
                + " and user_id=" + userId, Integer.class);
        if (list == null || list.size() == 0) {
            return null;
        }
        return list.get(0);
    }

    public List<LegendWarFlagTask> findTasks(long warId, long userId, LegendWarStatus status) {
        List<LegendWarFlagTask> ret = Lists.newArrayList();
        List<LegendWarFlagTask> list = this.storageManager.query(LegendWarFlagTask.class, userId);
        for (LegendWarFlagTask l : list) {
            if (l.getWarId() == warId && l.getStatus() == status) {
                ret.add(l);
            }
        }
        return ret;
    }

    public void checkTask(LegendWar war, LegendUserInfo user) {
        if (!war.inFight())
            return;
        List<LegendWarFlagTask> tasks = this.findTasks(war.getId(), user.getId(), war.getStatus());
        if (tasks.isEmpty()) {
            List<Integer> existTasks = this.findExistsTasks(war.getId(), user.getId());
            Integer lastCityLevel = this.findExistsTasksCityLevel(war.getId(), user.getId());
            int cityLevel = lastCityLevel != null ? lastCityLevel : user.getCityLevel();
            Map<Long, LegendWarGoalConf> confMap = LegendWarGoalConfManger.instance.getGoalConf(cityLevel).getGoals();

            List<Long> newTasks = Lists.newArrayList();
            for (int idx = 0; idx < GlobalConf.instance.getLegendWarInitTaskNum(); idx++) {
                List<Long> allTasks = Lists.newArrayList(confMap.keySet());
                allTasks.removeAll(existTasks); // 这里是个坑！不要改！
                allTasks.removeAll(newTasks);

                RandomElementFactory<Long> fac = new RandomElementFactory<Long>();
                for (long gid : allTasks) {
                    fac.add(gid, 1000);
                }
                if (fac.isEmpty())
                    continue;
                newTasks.add(fac.get());
            }
            Collections.sort(newTasks, new Comparator<Long>() {
                @Override
                public int compare(Long o1, Long o2) {
                    return Long.compare(o1, o2);
                }
            });
            for (long score : newTasks) {
                LegendWarFlagTask task = new LegendWarFlagTask();
                task.setUserId(user.getId());
                task.setWarId(war.getId());
                task.setStatus(war.getStatus());
                task.setMax(score);
                task.setServerId(user.getServerId());
                task.setCityLevel(cityLevel);
                this.createTask(task);
            }
        }
    }

    public void addScore(long userId, long score) {
        WorldLegendWar war = LegendService.instance.getCurrentWar(userId);
        List<LegendWarFlagTask> tasks = this.findTasks(war.getId(), userId, war.getStatus());
        for (LegendWarFlagTask task : tasks) {
            task.addScore(score);
            this.updateTask(task);
        }
        LegendArmyService.instance.updateViewLWUserData(userId);
    }

    public int getTaskNum(long userId) {
        int num = 0;
        WorldLegendWar war = LegendService.instance.getCurrentWar(userId);
        List<LegendWarFlagTask> tasks = this.findTasks(war.getId(), userId, war.getStatus());
        for (LegendWarFlagTask task : tasks) {
            if (task.getReward() == 0 && task.getCurrent() >= task.getMax()) {
                num += 1;
            }
        }
        return num;
    }

    public ViewLWTask createViewTask(long warId, long userId) {
        LegendWar war = LegendService.instance.findLegendWar(warId);
        ViewLWTask view = new ViewLWTask();
        int idx = 1;
        List<LegendWarFlagTask> tasks = this.findTasks(war.getId(), userId, war.getStatus());
        for (LegendWarFlagTask task : tasks) {
            
            view.current = task.getCurrent();
            view.max = task.getMax();
            LegendWarGoalConf goalConf = LegendWarGoalConfManger.instance.getGoalConf(task.getCityLevel()).getGoals().get(task.getMax());
            view.rewards = goalConf.getClientRewards();
            if (task.getCurrent() < task.getMax()) {
                view.status = 0;
            } else {
                view.status = 1;
            }
            if (task.getReward() > 0) {
                view.status = 2;
            }
            view.rewards1 = RewardUtil.toList(goalConf.getClientRewards());
            view.index = idx;
            idx++;
            if (task.getReward() == 0)
                break;
        }
        view.total = tasks.size();
        return view;
    }

    public int getTaskTimeLeft(long warId) {
        LegendWar war = LegendService.instance.findLegendWar(warId);
        int endTime = Time.nowInt();
        switch (war.getStatus()) {
        case Fight1:
            endTime = war.getFight1End();
            break;
        case Fight2:
            endTime = war.getFight2End();
            break;
        case Fight3:
            endTime = war.getFight3End();
            break;
        case Fight4:
            endTime = war.getFight4End();
            break;
        }
        return endTime - Time.nowInt();
    }

}
