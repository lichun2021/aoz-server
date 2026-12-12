package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.bean.Reward;

import java.util.Random;

public class RandomTaskManager {
    public int toalWeight = 0;
    public List<int[]> extRewardProbs;
    Random random = new Random();
    Map<Integer, List<Integer>> taskDiffMap;
    public int userTotalTask = 5;
    private static RandomTaskManager instance;

    public static RandomTaskManager getInstance() {
        if (instance == null) {
            RandomTaskManager ins = new RandomTaskManager();
            ins.initProbs();
            instance = ins;
        }
        return instance;
    }

    private void initProbs() {
        if (!isRandomTaskConf()) {
            return;
        }
        int total = 0;
        for (int i = 0; i < GlobalConf.instance.getRandomTaskProportion().length; i++) {
            total = total + GlobalConf.instance.getRandomTaskProportion()[i];
        }
        this.userTotalTask = total;
        Map<Integer, List<Integer>> tMap = new HashMap<Integer, List<Integer>>();
        Collection<RandomTaskConf> tasks = ConfigManager.getInstance().getRandomTaskMap().values();
        for (RandomTaskConf conf : tasks) {
            List<Integer> taskIds = tMap.get(conf.getDifficulty());
            if (taskIds == null) {
                taskIds = new ArrayList<Integer>();
                tMap.put(conf.getDifficulty(), taskIds);
            }
            taskIds.add(conf.getId());
        }
        taskDiffMap = tMap;

        Collection<RandomTaskExtReward> rewards = ConfigManager.getInstance().getRandomTaskExtRewardMap().values();
        int w = 0;
        List<int[]> probsT = new ArrayList<int[]>();
        for (RandomTaskExtReward r : rewards) {
            probsT.add(new int[] { r.getWeight(), r.getId() });
            w = w + r.getWeight();
        }
        toalWeight = w;
        extRewardProbs = probsT;

    }

    public List<Reward> getRandomExtReward(int rewardId) {
        RandomTaskExtReward extReward = null;
        if (rewardId > 0) {
            extReward = ConfigManager.getInstance().getRandomTaskExtRewardMap().get(rewardId);
            if (extReward == null) {
                extReward = ConfigManager.getInstance().getRandomTaskExtRewardMap().get(1);
            }
        }
        if (extReward != null) {
            return extReward.getRewards();
        } else {
            return new ArrayList<Reward>();
        }

    }

    public int getRandomExtRewardId() {
        int pr = random.nextInt(toalWeight);
        int rewardId = 0;
        int value = 0;
        for (int[] weight : extRewardProbs) {
            value = value + weight[0];
            if (pr < value) {
                rewardId = weight[1];
                break;
            }
        }
        return rewardId;
    }

    public List<Integer> getRandomTask(int castleLevel, Map<Integer, Integer> oldTasks) {
        List<Integer> taskIds = new ArrayList<Integer>();
        for (int i = 0; i < GlobalConf.instance.getRandomTaskProportion().length; i++) {
            int diffLimit = GlobalConf.instance.getRandomTaskProportion()[i];
            List<Integer> sourceTaskList = new ArrayList<Integer>();
            sourceTaskList.addAll(taskDiffMap.get(i + 1));
            List<Integer> backIds = new ArrayList<Integer>();
            // 级别过滤
            for (int ind = 0; ind < sourceTaskList.size(); ind++) {
                int tid = sourceTaskList.get(ind);
                RandomTaskConf tconf = getRandomTaskConf(tid);
                if (castleLevel < tconf.getCastleMinimumRating() || castleLevel > tconf.getCastleMaxmumRating()) {
                    sourceTaskList.remove(ind);
                    ind--;
                }
            }
            for (Entry<Integer, Integer> entry : oldTasks.entrySet()) {
                if (entry.getValue() >= GlobalConf.instance.getRandomTaskrepeatedLimit() && sourceTaskList.size() > userTotalTask) {
                    sourceTaskList.remove(entry.getValue());
                }
            }

            while (sourceTaskList.size() > 0 && diffLimit > 0) {
                int index = random.nextInt(sourceTaskList.size());
                int newTaskId = sourceTaskList.get(index);
                sourceTaskList.remove(index);
                // 如果已经分配了该类型的任务，放到backIds列表了
                if (isContainsType(taskIds, newTaskId)) {
                    backIds.add(newTaskId);
                } else {
                    taskIds.add(newTaskId);
                    diffLimit = diffLimit - 1;
                }
            }
            // 如果任务不够，从同类型的任务列表取
            while (backIds.size() > 0 && diffLimit > 0) {
                int index = random.nextInt(backIds.size());
                int newTaskId = backIds.get(index);
                backIds.remove(index);
                taskIds.add(newTaskId);
                diffLimit = diffLimit - 1;
            }
        }

        return taskIds;
    }

    public boolean isContainsType(List<Integer> taskIdList, int newTaskId) {
        RandomTaskConf newconf = getRandomTaskConf(newTaskId);

        for (Integer id : taskIdList) {
            RandomTaskConf tconf = getRandomTaskConf(id);
            if (newconf.getType() == tconf.getType()) {
                return true;
            }
        }
        return false;
    }

    public RandomTaskConf getRandomTaskConf(int id) {
        return ConfigManager.getInstance().getRandomTaskMap().get(id);
    }

    public boolean isRandomTaskConf() {
        return ConfigManager.getInstance().getRandomTaskMap().size() > 0 && ConfigManager.getInstance().getRandomTaskExtRewardMap().size() > 0;
    }
}
