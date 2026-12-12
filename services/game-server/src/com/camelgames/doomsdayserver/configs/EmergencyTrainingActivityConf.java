package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingTaskType;
import com.camelgames.doomsdayserver.GameEnums.TaskStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEmergencyTrainingTask;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class EmergencyTrainingActivityConf extends CommonActivityConf {

    public final int loop = 100;

    // 背景图等通用配置
    private static final String idx_base_image = "base_image";
    // 常量
    private static final String idx_constant = "constant";
    // 通关奖励
    private static final String idx_pass_rewards = "pass_rewards";
    // 任务文本与icon
    private static final String idx_trial_task_type = "trial_task_type";
    // 任务配置与奖励
    private static final String idx_trial_task = "trial_task";
    // 刷新任务消耗
    private static final String idx_refresh_task = "refresh_task";
    // 购买任务次数
    private static final String idx_purchase_task = "purchase_task";

    // 参与城堡等级
    private int cityLvLimit;
    // 任务自动刷新时间间隔（秒）
    private int taskAutoRefreshInterval;
    // 单次下发任务数量上限
    private int taskCount;
    // 免费领取任务的次数
    private int taskFreeCount;
    // 任务可购买的次数
    private int taskBuyCount;
    // 免费刷新次数
    private int freeRefreshTimes;
    // 地图数
    private int stageNum;
    // 随机一下每章节地图的ID
    private Map<Integer, RandomElementFactory<Integer>> stageMapIds = Maps.newHashMap();
    private Map<Integer, Integer> initSoldier = Maps.newHashMap();
    private int battleLimit = 500;

    private Map<Integer, List<Reward>> stagePassRewardsMap = Maps.newHashMap();
    private RandomElementFactory<Integer> randomTasks = new RandomElementFactory<>();
    private Map<Integer, Task> taskMap = Maps.newHashMap();
    private Map<String, TaskText> taskTextMap = Maps.newHashMap();
    private Map<Integer, String> taskTypes = Maps.newHashMap();
    // 手动刷新任务时的配置
    private Map<Integer, RefreshTask> refreshTaskMap = Maps.newHashMap();
    private Map<Integer, Integer> buyTaskPriceMap = Maps.newHashMap();

    private int trailLostRate = 200;
    private int trailWoundRate = 1000;
    private int cureCollectPopulation = 1000;
    private int recruitWarriorTimeRate = 200;
    private int serverAdjacentCount = 0;
    private int initialActionPower = 20;
    private int actionPowerCd = 7200;
    // 怪物战力提醒
    private int powerRate;

    @Override
    public ActivityExhibitionItem toExhibitonItem(long userId) {
        return isLevelValid(userId) ? super.toExhibitonItem(userId) : null;
    }

    @Override
    public void init() {
        parseConf();
        parseConstant();
        parsePassRewards();
        parseTask();
    }

    private void parseConf() {
        elements(idx_base_image).forEach(e -> {
            Row row = new Row(e);
        });
    }

    private void parseConstant() {
        elements(idx_constant).forEach(e -> {
            Row row = new Row(e);
            this.cityLvLimit = row.getCellByName("cityLevel").getInt();
            this.taskAutoRefreshInterval = row.getCellByName("task_autoRefreshInterval").getInt();
            this.taskCount = row.getCellByName("taskMaxNum").getInt();
            this.taskFreeCount = row.getCellByName("taskAmount").getInt();
            this.taskBuyCount = row.getCellByName("taskAmountPayment").getInt();
            this.freeRefreshTimes = row.getInt("freeRefreshTime");
            this.stageNum = row.getCellByName("stageNum").getInt();
            Map<Integer, RandomElementFactory<Integer>> mapIds = Maps.newHashMap();
            for (int index = 1; index <= this.stageNum; index++) {
                Cell cell = row.getCellByName("stage" + index);
                if (cell instanceof Cell.NullCell) {
                    continue;
                }
                RandomElementFactory<Integer> factory = mapIds.computeIfAbsent(index, r -> new RandomElementFactory<>());
                GameUtility.convertStringToList(cell.getString(), Integer.TYPE).forEach(id -> {
                    factory.add(id, 10);
                });
            }
            this.stageMapIds = mapIds;
            this.initSoldier = GameUtility.convertStringToIntMap(row.getString("initialSoldier"));
            this.trailLostRate = row.getInt("trialLostRate", 200);
            this.trailWoundRate = row.getInt("trialWoundRate", 1000);
            this.cureCollectPopulation = row.getInt("cureCollectPopulation", 1000);
            this.recruitWarriorTimeRate = row.getInt("recruitWarriorTimeRate", 200);
            this.serverAdjacentCount = row.getInt("trialMirrorServer", 0);
            this.battleLimit = row.getInt("battleLimit");
            this.initialActionPower = row.getInt("initialActionPower", 20);
            this.actionPowerCd = row.getInt("actionPowerCd", 7200);
            this.powerRate = row.getInt("powerRate", 1200);
        });
    }

    // 通关奖励
    private void parsePassRewards() {
        Map<Integer, List<Reward>> rewardMap = Maps.newHashMap();
        elements(idx_pass_rewards).forEach(e -> {
            Row row = new Row(e);
            int id = row.getCellByName("stageId").getInt();
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
            rewardMap.put(id, rewards);
        });
        this.stagePassRewardsMap = rewardMap;
    }

    private void parseTask() {

        parseTaskType();

        Map<String, TaskText> taskTextMap = Maps.newHashMap();
        elements(idx_trial_task_type).forEach(e -> {
            TaskText taskText = new TaskText(new Row(e));
            taskTextMap.put(taskText.typeId, taskText);
        });
        this.taskTextMap = taskTextMap;
        Map<Integer, Task> taskMap = Maps.newHashMap();
        RandomElementFactory<Integer> rt = new RandomElementFactory<>();
        elements(idx_trial_task).forEach(e -> {
            Task task = new Task(new Row(e));
            taskMap.put(task.id, task);
            rt.add(task.id, task.weight);
        });
        this.taskMap = taskMap;
        this.randomTasks = rt;
        Map<Integer, RefreshTask> refreshTaskMap = Maps.newHashMap();
        elements(idx_refresh_task).forEach(e -> {
            RefreshTask refreshTask = new RefreshTask(new Row(e), taskMap);
            refreshTaskMap.put(refreshTask.count, refreshTask);
        });
        this.refreshTaskMap = refreshTaskMap;
        Map<Integer, Integer> buyTasksPriceMap = Maps.newHashMap();
        elements(idx_purchase_task).forEach(e -> {
            Row row = new Row(e);
            int count = row.getInt("purchaseTaskNum");
            int price = row.getInt("refreshPrice");
            buyTasksPriceMap.put(count, price);
        });
        this.buyTaskPriceMap = buyTasksPriceMap;
    }

    private void parseTaskType() {
        Map<Integer, String> types = Maps.newHashMap();
        types.put(EmergencyTrainingTaskType.buildingSpeedUp.id(), "buildingSpeedUp");
        types.put(EmergencyTrainingTaskType.recruitmentSpeedUp.id(), "recruitmentSpeedUp");
        types.put(EmergencyTrainingTaskType.researchSpeedUp.id(), "researchSpeedUp");
        types.put(EmergencyTrainingTaskType.healingSpeedUp.id(), "healingSpeedUp");
        types.put(EmergencyTrainingTaskType.getFood.id(), "getFood");
        types.put(EmergencyTrainingTaskType.getOil.id(), "getOil");
        types.put(EmergencyTrainingTaskType.getSteel.id(), "getSteel");
        types.put(EmergencyTrainingTaskType.getMineral.id(), "getMineral");
        types.put(EmergencyTrainingTaskType.slayMonsters.id(), "slayMonsters");
        types.put(EmergencyTrainingTaskType.allianceContribute.id(), "allianceContribute");
        types.put(EmergencyTrainingTaskType.allianceHelp.id(), "allianceHelp");
        types.put(EmergencyTrainingTaskType.increaseVIPPoints.id(), "increaseVIPPoints");
        types.put(EmergencyTrainingTaskType.useFleetSpeedUp.id(), "useFleetSpeedUp");
        types.put(EmergencyTrainingTaskType.meldMaterials.id(), "meldMaterials");
        types.put(EmergencyTrainingTaskType.useExtensionComponents.id(), "useExtensionComponents");
        types.put(EmergencyTrainingTaskType.usePowerOre.id(), "usePowerOre");
        types.put(EmergencyTrainingTaskType.useBlueOfficerFragment.id(), "useBlueOfficerFragment");
        types.put(EmergencyTrainingTaskType.usePurpleOfficerFragment.id(), "usePurpleOfficerFragment");
        types.put(EmergencyTrainingTaskType.useOfficerXP.id(), "useOfficerXP");
        types.put(EmergencyTrainingTaskType.useOfficerSkillXPBook.id(), "useOfficerSkillXPBook");
        types.put(EmergencyTrainingTaskType.eliteRecruit.id(), "eliteRecruit");
        types.put(EmergencyTrainingTaskType.spendGold.id(), "spendGold");
        types.put(EmergencyTrainingTaskType.purchasePack.id(), "purchasePack");
        types.put(EmergencyTrainingTaskType.useTitanXP.id(), "useTitanXP");
        types.put(EmergencyTrainingTaskType.useTitanSkillXP.id(), "useTitanSkillXP");
        types.put(EmergencyTrainingTaskType.useTitanEvolveMaterial.id(), "useTitanEvolveMaterial");
        types.put(GameEnums.allianceBountyTaskType.uesBabyIntimacyItem.id(), "uesBabyIntimacyItem");
        types.put(GameEnums.allianceBountyTaskType.useTitanEquipMaterial.id(), "useTitanEquipMaterial");
        types.put(GameEnums.allianceBountyTaskType.useTitanEquipChip.id(), "useTitanEquipChip");
        types.put(EmergencyTrainingTaskType.useWarplaneEnergySource.id(), "useWarplaneEnergySource");
        types.put(EmergencyTrainingTaskType.useWarplaneAlloy.id(), "useWarplaneAlloy");
        types.put(EmergencyTrainingTaskType.useWarplaneBlueprint.id(), "useWarplaneBlueprint");
        types.put(EmergencyTrainingTaskType.useWarplaneComponent.id(), "useWarplaneComponent");
        types.put(EmergencyTrainingTaskType.useWarplaneDataModule.id(), "useWarplaneDataModule");
        this.taskTypes = types;
    }

    public boolean isLevelValid(long id) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(id);
        return user.getCityLevel() + 1 >= cityLvLimit;
    }

    // 自动刷新任务
    // public void autoRefreshTask(List<ViewEmergencyTrainingTask> tasks, long time, Map<Integer, Integer> taskLimitMap) {
    //     refreshTask(1, -1, tasks, true, time, taskLimitMap);
    // }

    // 手动刷新
    // public void refreshTask(int count, List<ViewEmergencyTrainingTask> tasks, long time, Map<Integer, Integer> taskLimitMap) {
    //     refreshTask(count, -1, tasks, false, time, taskLimitMap);
    // }

    // public void refreshTask(int count, int refreshIndex, List<ViewEmergencyTrainingTask> tasks, long time, Map<Integer, Integer> taskLimitMap) {
    //     refreshTask(count, refreshIndex, tasks, false, time, taskLimitMap);
    // }

    /**
     * 
     * @param count        手动刷新的次数
     * @param refreshIndex 单独刷新的任务 (-1: 全部刷新)
     * @param tasks        当前的任务列表
     * @param auto         自动刷新
     * @param time         刷新时间
     * @param taskLimitMap 任务已完成的次数(任务完成次数达到上限则刷不出来)
     */
    // private void refreshTask(int count, int refreshIndex, List<ViewEmergencyTrainingTask> tasks, boolean auto, long time, Map<Integer, Integer> taskLimitMap) {
    //     Map<Integer, ViewEmergencyTrainingTask> newTaskMap = Maps.newTreeMap();
    //     for (int i = 0; i < this.taskCount; i++) {
    //         ViewEmergencyTrainingTask task = null;
    //         if (tasks.size() > i) {
    //             task = tasks.get(i);
    //         }
    //         if (task == null || task.state == TaskStatus.unActive.id() || i == refreshIndex) {
    //             task = new ViewEmergencyTrainingTask();
    //             task.id = 0;
    //         }
    //         newTaskMap.put(i, task);
    //     }
    //     // 刷新指定index的任务, 不能刷出当前未领取和已完成的任务(在任务池里没有可刷新的任务时, 玩家的任务列表状态里会有"已完成")
    //     // 全部刷新时，要刷掉所有未激活的任务，则不能刷出当前已经领取 已完成未领奖和已完成的任务
    //     Set<Integer> existsTaskId = tasks.stream()
    //             .filter(t -> refreshIndex > -1
    //                     ? (t.state == TaskStatus.unActive.id() || t.state == TaskStatus.rewarded.id())
    //                       : t.state != TaskStatus.unActive.id() && t.state != TaskStatus.unknown.id())
    //             .map(ViewEmergencyTrainingTask::getUniqueKey)
    //             .collect(Collectors.toSet());
    //     // LoggerService.debug("log 0 existsTaskId={}", existsTaskId);
    //     // 过滤掉完成次数已经超上限的任务
    //     for (Map.Entry<Integer, Integer> ent : taskLimitMap.entrySet()) {
    //         if (ent.getValue() >= this.taskMap.get(ent.getKey()).limitedCount) {
    //             existsTaskId.add(ent.getKey());
    //         }
    //         // if (ent.getKey() == refreshTaskId) {
    //         //     // 如果列表里的id不够, 则可以连续刷新到同样的id
    //         //     existsTaskId.remove(refreshTaskId);
    //         // }
    //     }
    //     // LoggerService.debug("log 1 existsTaskId={}", existsTaskId);
    //     RefreshTask refreshTask = getRefreshTask(count);
    //     int taskIndex = 0;
    //     // 必出的任务
    //     for (Map.Entry<Integer, List<Integer>> mustTaskPool : refreshTask.mustFreshIds.entrySet()) {
    //         int idx = taskIndex++;
    //         ViewEmergencyTrainingTask task = newTaskMap.get(idx);
    //         if (task != null && task.mustTaskId != null && task.mustTaskId.intValue() == mustTaskPool.getKey()) {
    //             continue;
    //         }
    //         if (refreshIndex > -1 && idx != refreshIndex) {
    //             continue;
    //         }
    //         if (tasks.contains(idx) && (tasks.get(idx).state == TaskStatus.rewarded.id() || tasks.get(idx).state == TaskStatus.active.id() || tasks.get(idx).state == TaskStatus.unRewarded.id())) {
    //             continue;
    //         }
    //         List<Integer> ids = Lists.newArrayList(mustTaskPool.getValue());
    //         // 尽量不刷出上次已经出现过的id
    //         ids.removeAll(existsTaskId);
    //         if (ids.isEmpty()) {
    //             // 任务都刷完了
    //             ViewEmergencyTrainingTask oldTask = tasks.get(idx);
    //             ViewEmergencyTrainingTask oldView = this.taskMap.get(oldTask.id).toView();
    //             oldView.isOld = refreshIndex > -1;
    //             if (oldView.isOld) {
    //                 oldView.state = TaskStatus.rewarded.id();
    //             }
    //             oldView.mustTaskId = mustTaskPool.getKey().intValue();
    //             oldView.count = oldTask.count;
    //             newTaskMap.put(idx, oldView);
    //             existsTaskId.add(oldView.id);
    //             continue;
    //         }
    //         RandomElementFactory<Integer> randomTasks = new RandomElementFactory<>();
    //         for (Integer id : ids) {
    //             Task taskConf = this.taskMap.get(id);
    //             randomTasks.add(id, taskConf.weight);
    //         }
    //         if (!randomTasks.isEmpty()) {
    //             ViewEmergencyTrainingTask view = this.taskMap.get(randomTasks.get()).toView();
    //             view.mustTaskId = mustTaskPool.getKey().intValue();
    //             newTaskMap.put(idx, view);
    //             existsTaskId.add(view.id);
    //         }
    //         // existsTaskId.addAll(mustTaskPool.getValue());
    //     }
    //     // LoggerService.debug("log 2-1 existsTaskId={}", existsTaskId);
    //     existsTaskId.addAll(getMustTaskIds());
    //     // 剩下的任务, 这里已经要去掉必出的任务ID
    //     // LoggerService.debug("log 2-2 existsTaskId={}", existsTaskId);
    //     for (; taskIndex < this.taskCount; taskIndex++) {
    //         ViewEmergencyTrainingTask task = newTaskMap.get(taskIndex);
    //         if (task.id > 0 || (refreshIndex > -1 && taskIndex != refreshIndex)) {
    //             continue;
    //         }
    //         if (tasks.contains(taskIndex) && (tasks.get(taskIndex).state == TaskStatus.rewarded.id() || tasks.get(taskIndex).state == TaskStatus.active.id() || tasks.get(taskIndex).state == TaskStatus.unRewarded.id())) {
    //             continue;
    //         }
    //         RandomElementFactory<Integer> ran = this.getRandomTasks(existsTaskId);
    //         if (ran.isEmpty()) {
    //             // this.taskMap.values().stream()
    //             //         .filter(t -> isSpecialId(t.id))
    //             //         .collect(Collectors.toList())
    //             //         .forEach(t -> ran.add(t.id, t.weight));
    //             // 任务都刷完了
    //             ViewEmergencyTrainingTask oldTask = tasks.get(taskIndex);
    //             ViewEmergencyTrainingTask oldView = this.taskMap.get(oldTask.id).toView();
    //             oldView.isOld = refreshIndex > -1;
    //             if (oldView.isOld) {
    //                 oldView.state = TaskStatus.rewarded.id();
    //             }
    //             oldView.count = oldTask.count;
    //             newTaskMap.put(taskIndex, oldView);
    //             existsTaskId.add(oldView.id);
    //             continue;
    //         }
    //         int id = ran.get();
    //         ViewEmergencyTrainingTask view = this.taskMap.get(id).toView();
    //         newTaskMap.put(taskIndex, view);
    //         existsTaskId.add(id);
    //         // LoggerService.debug("log 3 existsTaskId={}", existsTaskId);
    //     }
    //     if (refreshIndex > -1) {
    //         tasks.set(refreshIndex, newTaskMap.get(refreshIndex));
    //     } else {
    //         if (!tasks.isEmpty()) {
    //             for (int i = 0; i < tasks.size(); i++) {
    //                 ViewEmergencyTrainingTask task = tasks.get(i);
    //                 if (task.state == TaskStatus.rewarded.id()) {
    //                     continue;
    //                 }
    //                 tasks.set(i, newTaskMap.get(i));
    //             }
    //         } else {
    //             tasks.addAll(newTaskMap.values());
    //         }
    //     }
    // }
    public int getCityLvLimit() {
        return cityLvLimit;
    }

    public int getTaskAutoRefreshInterval() {
        return taskAutoRefreshInterval;
    }

    public int getTrailLostRate() {
        return trailLostRate;
    }

    public int getTrailWoundRate() {
        return trailWoundRate;
    }

    /**
     * 这里改成最低治疗时间了
     *
     * @return
     */
    public int getCureCollectPopulation() {
        return cureCollectPopulation;
    }

    public int getRecruitWarriorTimeRate() {
        return recruitWarriorTimeRate;
    }

    public int getTaskCount() {
        return taskCount;
    }

    public int getServerAdjacentCount() {
        return serverAdjacentCount;
    }

    public int getTaskFreeCount() {
        return taskFreeCount;
    }

    public int getTaskBuyCount() {
        return taskBuyCount;
    }

    public int getFreeRefreshTimes() {
        return freeRefreshTimes;
    }

    public int getStageNum() {
        return stageNum;
    }

    public int getBattleLimit() {
        return battleLimit;
    }

    public Map<Integer, RefreshTask> getRefreshTaskMap() {
        return refreshTaskMap;
    }

    // 所有必出的任务ID
    public Set<Integer> getMustTaskIds() {
        Set<Integer> ids = Sets.newHashSet();
        for (RefreshTask task : refreshTaskMap.values()) {
            for (List<Integer> group : task.mustFreshIds.values()) {
                ids.addAll(group);
            }
        }
        return ids;
    }

    public Map<Integer, RandomElementFactory<Integer>> getStageMapIds() {
        return stageMapIds;
    }

    public Map<Integer, List<Reward>> getStagePassRewardsMap() {
        return stagePassRewardsMap;
    }

    public RandomElementFactory<Integer> getRandomTasks(Set<Integer> existsIds) {
        RandomElementFactory<Integer> randomTasks = new RandomElementFactory<>();
        this.taskMap.values().stream()
                .filter(task -> !existsIds.contains(task.id))
                .forEach(task -> randomTasks.add(task.id, task.weight));
        return randomTasks;
    }

    public Map<String, TaskText> getTaskTextMap() {
        return taskTextMap;
    }

    public TaskText getTaskText(String taskTypeId) {
        return taskTextMap.get(taskTypeId);
    }

    public void addText(ViewEmergencyTrainingTask task, GameEnums.GameLanguage lan) {
        EmergencyTrainingActivityConf.TaskText taskTextConf = getTaskText(task.typeId);
        if (taskTextConf == null) {
            return;
        }
        task.title = getBase().getl10nText(taskTextConf.getTitleId(), lan);
        task.desc = getBase().getl10nText(taskTextConf.getDescId(), lan);
        task.icon = taskTextConf.getIconId();
    }

    public Map<Integer, Task> getTaskMap() {
        return taskMap;
    }

    public Task getTaskConf(int tid) {
        return taskMap.get(tid);
    }

    public Integer getTaskLimitedTime(int taskId) {
        return taskId <= 0 ? 0 : getTaskConf(taskId).getLimitedTime();
    }

    public Map<Integer, Integer> getBuyTaskPriceMap() {
        return buyTaskPriceMap;
    }

    public int getTaskType(String type) {
        Optional<Map.Entry<Integer, String>> typeOpt = this.taskTypes.entrySet().stream().filter(t -> t.getValue().equals(type)).findAny();
        if (typeOpt.isPresent()) {
            return typeOpt.get().getKey();
        }
        return EmergencyTrainingTaskType.notFound.id();
    }

    public String getTaskType(int type) {
        return this.taskTypes.getOrDefault(type, "");
    }

    /**
     * 购买任务次数的花费
     *
     * @param count 第n次购买
     */
    public Integer getBuyTaskCountPrice(int count) {
        return buyTaskPriceMap.get(Math.min(count + 1, buyTaskPriceMap.size()));
    }

    public RefreshTask getRefreshTask(int refreshCount) {
        refreshCount = Math.min(refreshCount + 1, refreshTaskMap.size());
        return refreshTaskMap.get(refreshCount);
    }

    public Integer randomStageMapId(int stageId) {
        return stageMapIds.get(stageId).get();
    }

    public Map<Integer, Integer> getInitSoldier() {
        return initSoldier;
    }

    public static class Task {
        private final int id;
        private final String typeId;
        private final int star;
        private final int target;
        private final List<Reward> rewards;
        private final int weight;
        // 完成次数限制
        private final int limitedCount;
        // 任务限时 -1:不限时
        private final int limitedTime;
        private final int jumpId;

        public Task(Row row) {
            this.id = row.getInt("taskID");
            this.typeId = row.getString("taskTypeID");
            this.star = row.getInt("starRating");
            this.target = row.getInt("requirement");
            this.rewards = Collections.unmodifiableList(ConfUtil.parseRewardStr(row.getString("rewards")));
            this.weight = row.getInt("weight");
            this.limitedCount = row.getInt("completionLimit");
            this.limitedTime = row.getInt("time");
            this.jumpId = row.getInt("taskJumpID");
        }

        /**
         * 
         * @param acceptTime 单个任务的过期时间从接受任务的时间开始算
         * @return
         */
        public ViewEmergencyTrainingTask toView() {
            ViewEmergencyTrainingTask view = new ViewEmergencyTrainingTask();
            view.id = id;
            view.target = target;
            view.rewards = rewards;
            view.mustTaskId = 0;
            view.jump = jumpId;
            // view.expire = -1L;
            view.state = TaskStatus.unActive.id();
            view.count = 0;
            view.typeId = typeId;
            view.star = star;
            return view;
        }

        public int getId() {
            return id;
        }

        public String getTypeId() {
            return typeId;
        }

        public int getStar() {
            return star;
        }

        public int getTarget() {
            return target;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

        public int getWeight() {
            return weight;
        }

        public int getLimitedCount() {
            return limitedCount;
        }

        public int getLimitedTime() {
            return limitedTime;
        }

        public int getJumpId() {
            return jumpId;
        }

        @Override
        public String toString() {
            return "Task{" +
                    "id=" + id +
                    ", typeId='" + typeId + '\'' +
                    ", star=" + star +
                    ", target=" + target +
                    ", rewards=" + rewards +
                    ", weight=" + weight +
                    ", limitedCount=" + limitedCount +
                    ", limitedTime=" + limitedTime +
                    ", jumpId=" + jumpId +
                    '}';
        }
    }

    public static class TaskText {

        private final String typeId;
        private final String titleId;
        private final String descId;
        private final String iconId;

        public TaskText(Row row) {
            this.typeId = row.getString("taskTypeID");
            this.titleId = row.getString("text_taskType_id");
            this.descId = row.getString("text_taskDetail_id");
            this.iconId = row.getString("icon");
        }

        public String getTypeId() {
            return typeId;
        }

        public String getTitleId() {
            return titleId;
        }

        public String getDescId() {
            return descId;
        }

        public String getIconId() {
            return iconId;
        }

        @Override
        public String toString() {
            return "TaskText{" +
                    "typeId='" + typeId + '\'' +
                    ", textId='" + titleId + '\'' +
                    ", descId='" + descId + '\'' +
                    ", iconId='" + iconId + '\'' +
                    '}';
        }
    }

    public static class RefreshTask {

        private final int count;
        private final int price;
        // 刷新时必出的任务
        private final Map<Integer, RandomElementFactory<Integer>> mustFresh;
        private final Map<Integer, List<Integer>> mustFreshIds;
//        private final List<Integer> mustFresh1;
//        private final List<Integer> mustFresh2;
//        private final List<Integer> mustFresh3;

        public RefreshTask(Row row, Map<Integer, Task> taskMap) {
            this.count = row.getInt("refreshNum");
            this.price = row.getInt("refreshPrice");
            this.mustFresh = Maps.newHashMap();
            this.mustFreshIds = Maps.newHashMap();
            String mustFreshKey = "mustFresh";
            for (int index = 1; index <= 4; index++) {
                Cell cell = row.getCellByName(mustFreshKey + Integer.toString(index));
                if (cell instanceof Cell.NullCell) {
                    break;
                }
                List<Integer> mf = GameUtility.convertStringToList(cell.getString(), Integer.TYPE);
                if (mf.isEmpty()) {
                    continue;
                }
                RandomElementFactory<Integer> random = mustFresh.computeIfAbsent(index, v -> new RandomElementFactory<>());
                for (Integer taskId : mf) {
                    random.add(taskId, taskMap.get(taskId).weight);
                }
                this.mustFreshIds.put(index, Collections.unmodifiableList(mf));
            }
//            this.mustFresh1 = Lists.newArrayList();
//            this.mustFresh2 = Lists.newArrayList();
//            this.mustFresh3 = Lists.newArrayList();
//            List<Integer> mf1 = GameUtility.convertStringToList(row.getString("mustFresh1"), Integer.TYPE);
//            for (Integer taskId : mf1) {
//                this.mustFresh1.add(taskId);
//            }
//            List<Integer> mf2 = GameUtility.convertStringToList(row.getString("mustFresh2"), Integer.TYPE);
//            for (Integer taskId : mf2) {
//                this.mustFresh2.add(taskId);
//            }
//            List<Integer> mf3 = GameUtility.convertStringToList(row.getString("mustFresh3"), Integer.TYPE);
//            for (Integer taskId : mf3) {
//                this.mustFresh3.add(taskId);
//            }
        }

        public int getCount() {
            return count;
        }

        public int getPrice() {
            return price;
        }

        @Override
        public String toString() {
            return "RefreshTask{" +
                    "count=" + count +
                    ", price=" + price +
                    ", mustFresh=" + mustFresh +
                    ", mustFreshIds=" + mustFreshIds +
                    '}';
        }
    }

    public int getInitialActionPower() {
        return initialActionPower;
    }

    public int getActionPowerCd() {
        return actionPowerCd;
    }

    public int getPowerRate() {
        return powerRate;
    }
}
