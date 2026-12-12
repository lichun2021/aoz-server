package com.camelgames.doomsdayserver.bean.activity.cycle;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.CycleGroupActivityTaskType;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.service.LoggerService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class SubActivityConf {
    private int id;
    private String titleTextId;
    private String descTextId;
    private GameEnums.CycleGroupActivityTaskType targetType;
    private List<SubActivityRuleConf> rules;
    private List<SubActivityPointConf> taskPoints = new ArrayList<SubActivityPointConf>();;

    public void addRule(SubActivityRuleConf condition) {
        if (rules == null) {
            rules = new ArrayList<SubActivityRuleConf>();
        }
        boolean isInsert = false;
        for (int i = 0; i < rules.size(); i++) {
            if (condition.getUserMinLevel() < rules.get(i).getUserMinLevel()) {
                rules.add(i, condition);
                isInsert = true;
                break;
            }
        }
        if (!isInsert) {
            rules.add(condition);
        }
    }

    public void addTaskPoint(SubActivityPointConf pointConf) {
        if (taskPoints == null) {
            taskPoints = new ArrayList<SubActivityPointConf>();
        }
        taskPoints.add(pointConf);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public List<SubActivityRuleConf> getRules() {
        return rules;
    }

    public void setRules(List<SubActivityRuleConf> rules) {
        this.rules = rules;
    }

    public String getTitleTextId() {
        return titleTextId;
    }

    public void setTitleTextId(String titleTextId) {
        this.titleTextId = titleTextId;
    }

    public String getDescTextId() {
        return descTextId;
    }

    public void setDescTextId(String descTextId) {
        this.descTextId = descTextId;
    }

    public GameEnums.CycleGroupActivityTaskType getTargetType() {
        return targetType;
    }

    public void setTargetType(GameEnums.CycleGroupActivityTaskType targetType) {
        this.targetType = targetType;
    }

    public List<SubActivityPointConf> getTaskPoints() {
        return taskPoints;
    }

    public void setTaskPoints(List<SubActivityPointConf> taskPoints) {
        this.taskPoints = taskPoints;
    }

    public SubActivityRuleConf getRule(int userLevel) {
        for (SubActivityRuleConf rule : this.rules) {
            if (rule.getUserMinLevel() <= userLevel && rule.getUserMaxLevel() >= userLevel) {
                return rule;
            }
        }
        if (rules.size() > 0) {
            if (userLevel < rules.get(0).getUserMinLevel()) {
                LoggerService.error("not fount user level:{} return min, mapping subActivityRuleconf", userLevel);
                return rules.get(0);
            } else if (userLevel > rules.get(rules.size() - 1).getUserMaxLevel()) {
                LoggerService.error("not fount user level:{} return max, mapping subActivityRuleconf", userLevel);
                return rules.get(rules.size() - 1);
            }
        }
        LoggerService.error("not fount user level:{} return null, mapping subActivityRuleconf", userLevel);
        return null;
    }

    public long getSpecialDamageScore(Map<Integer, Double> map) {
        double num = 0;
        if (targetType != CycleGroupActivityTaskType.KillSolider) {
            return (long) num;
        }
        for (Entry<Integer, Double> ent : map.entrySet()) {
            int gid = ent.getKey();
            double damage = ent.getValue();
            for (SubActivityPointConf point : taskPoints) {
                if ((GlobalType.isTitan(gid) && point.getLevel() == 97) || (GlobalType.isFighter(gid) && point.getLevel() == 98)) {
                    num += damage / point.getCount() * point.getScore();
                }
            }
        }
        return (long) num;
    }

    public long getScore(Map<Integer, Long> map) {
        long num = 0;
        for (Entry<Integer, Long> ent : map.entrySet()) {
            for (SubActivityPointConf point : taskPoints) {
                if (targetType == CycleGroupActivityTaskType.EnhancePower) {
                    num = num + ent.getValue() / point.getCount() * point.getScore();
                } else if (targetType == CycleGroupActivityTaskType.CollectResource) {
                    if (point.getGid() == ent.getKey()) {
                        num = num + ent.getValue() / point.getCount() * point.getScore();
                    }
                } else if (targetType == CycleGroupActivityTaskType.ProduceSolider) {
                    WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
                    if (conf != null && conf.getLevel() == point.getLevel()) {
                        num = num + ent.getValue() * conf.getPopulation() / point.getCount() * point.getScore();
                    }
                } else if (targetType == CycleGroupActivityTaskType.KillSolider) { //击杀士兵的时候传过来的Map的value是人口而不是数量
                    WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
                    if (conf != null && conf.getLevel() == point.getLevel()) {
                        num = num + ent.getValue() / point.getCount() * point.getScore();
                    }
                } else if (targetType == CycleGroupActivityTaskType.killMonster) {
                    if (point.getLevel() == ent.getKey()) {
                        num += point.getScore() * ent.getValue();
                    }
                }
            }
        }
        return num;
    }
}