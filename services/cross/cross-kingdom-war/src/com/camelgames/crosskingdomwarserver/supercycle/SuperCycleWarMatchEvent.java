package com.camelgames.crosskingdomwarserver.supercycle;

import com.camelgames.crosskingdomwarserver.schedule.ScheduleEvent;
import com.camelgames.crosskingdomwarserver.schedule.ScheduleEventManager;
import com.camelgames.crosskingdomwarserver.service.CrossKingdomServerService;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.spacewar.SpaceWarTimeManager;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleMatch;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SuperCycleWarMatchEvent extends ScheduleEvent {

    public SuperCycleWarMatchEvent() {
        super(Time.Minute * 10);
    }

    @Override
    public void exec() {
        if (ConstantConfig.server_id != CrossKingdomServerService.instance.minBattleServer())
            return;
        try {
            setGroupId();
        } catch (Exception e) {
            LoggerService.error(this.getId() + " error" + e.getMessage());
        } finally {
            ScheduleEventManager.instance.submit(new SuperCycleWarMatchEvent());
        }
    }

    public void setGroupId() {
        LoggerService.debug("match_supercycle satrt ...");
        long now = Time.nowLong();
        long weekStartTime = SpaceWarTimeManager.monday(now);
        if (now < weekStartTime + 3 * Time.Day + Time.Hour * 2) { // 周四上午十点前不检查匹配数据
            LoggerService.debug("match_supercycle time invalid ...");
            return;
        }
        // 对groupId进行分组
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        List<SuperCycleMatch> matchList = dbTool.queryList("select * from " + SuperCycleMatch.EntryTableName + " where week_start_time=" + weekStartTime, SuperCycleMatch.class, new Object[] {});
        for (SuperCycleMatch match : matchList) {
            if (!match.getGroupId().isEmpty()) {
                LoggerService.debug("match_supercycle server {} group id not empty {}", match.getServerId(), match.getGroupId());
                return; // 下一周的时空大循环已经自动匹配过了
            }
        }

        List<SuperCycleMatch> top3AlliPowerAveg = new ArrayList<SuperCycleMatch>(matchList);
        Collections.sort(top3AlliPowerAveg, new Comparator<SuperCycleMatch>() {
            @Override
            public int compare(SuperCycleMatch svr1, SuperCycleMatch svr2) {
                double score1 = svr1.getTop3AlliPowerAveg();
                double score2 = svr2.getTop3AlliPowerAveg();
                if (score1 - score2 == 0) {
                    return Integer.compare(svr1.getServerId(), svr2.getServerId());
                }
                return Double.compare(score2, score1);
            }
        });
        
        Map<Integer, Integer> top3AlliPowerRank = Maps.newConcurrentMap();
        for (int i = 0; i < top3AlliPowerAveg.size(); i++) {
            SuperCycleMatch match = top3AlliPowerAveg.get(i);
            top3AlliPowerRank.put(match.getServerId(), i + 1);
            LoggerService.debug("match_supercycle top3AlliPowerRank server: {} rank: {}", match.getServerId(), i + 1);
        }
        
        List<SuperCycleMatch> top10UserPowerAveg = new ArrayList<SuperCycleMatch>(matchList);

        Collections.sort(top10UserPowerAveg, new Comparator<SuperCycleMatch>() {
            @Override
            public int compare(SuperCycleMatch svr1, SuperCycleMatch svr2) {
                double score1 = svr1.getTop10UserPowerAveg();
                double score2 = svr2.getTop10UserPowerAveg();
                if (score1 - score2 == 0) {
                    return Integer.compare(svr1.getServerId(), svr2.getServerId());
                }
                return Double.compare(score2, score1);
            }
        });
        Map<Integer, Integer> top10UserPowerAvegRank = Maps.newConcurrentMap();
        for (int i = 0; i < top10UserPowerAveg.size(); i++) {
            SuperCycleMatch match = top10UserPowerAveg.get(i);
            top10UserPowerAvegRank.put(match.getServerId(), i + 1);
            LoggerService.debug("match_supercycle top10UserPowerAvegRank server: {} rank: {}", match.getServerId(), i + 1);
        }

        List<SuperCycleMatch> top1AlliPower = new ArrayList<SuperCycleMatch>(matchList);
        Collections.sort(top1AlliPower, new Comparator<SuperCycleMatch>() {
            @Override
            public int compare(SuperCycleMatch svr1, SuperCycleMatch svr2) {
                double score1 = svr1.getTop1AlliPower();
                double score2 = svr2.getTop1AlliPower();
                if (score1 - score2 == 0) {
                    return Integer.compare(svr1.getServerId(), svr2.getServerId());
                }
                return Double.compare(score2, score1);
            }
        });
        Map<Integer, Integer> top1AlliPowerRank = Maps.newConcurrentMap();
        for (int i = 0; i < top1AlliPower.size(); i++) {
            SuperCycleMatch match = top1AlliPower.get(i);
            top1AlliPowerRank.put(match.getServerId(), i + 1);
            LoggerService.debug("match_supercycle top1AlliPowerRank server: {} rank: {}", match.getServerId(), i + 1);
        }
        
        List<SuperCycleMatch> lvl26_29 = new ArrayList<SuperCycleMatch>(matchList);
        Collections.sort(lvl26_29, new Comparator<SuperCycleMatch>() {
            @Override
            public int compare(SuperCycleMatch svr1, SuperCycleMatch svr2) {
                double score1 = svr1.getLvl26_29();
                double score2 = svr2.getLvl26_29();
                if (score1 - score2 == 0) {
                    return Integer.compare(svr1.getServerId(), svr2.getServerId());
                }
                return Double.compare(score2, score1);
            }
        });
        Map<Integer, Integer> lvl26_29Rank = Maps.newConcurrentMap();
        for (int i = 0; i < lvl26_29.size(); i++) {
            SuperCycleMatch match = lvl26_29.get(i);
            lvl26_29Rank.put(match.getServerId(), i + 1);
            LoggerService.debug("match_supercycle lvl26_29 server: {} rank: {}", match.getServerId(), i + 1);
        }
        List<SuperCycleMatch> lvl30_33 = new ArrayList<SuperCycleMatch>(matchList);
        Collections.sort(lvl30_33, new Comparator<SuperCycleMatch>() {
            @Override
            public int compare(SuperCycleMatch svr1, SuperCycleMatch svr2) {
                double score1 = svr1.getLvl30_33();
                double score2 = svr2.getLvl30_33();
                if (score1 - score2 == 0) {
                    return Integer.compare(svr1.getServerId(), svr2.getServerId());
                }
                return Double.compare(score2, score1);
            }
        });
        Map<Integer, Integer> lvl30_33Rank = Maps.newConcurrentMap();
        for (int i = 0; i < lvl30_33.size(); i++) {
            SuperCycleMatch match = lvl30_33.get(i);
            lvl30_33Rank.put(match.getServerId(), i + 1);
            LoggerService.debug("match_supercycle lvl30_33 server: {} rank: {}", match.getServerId(), i + 1);
        }

        List<SuperCycleMatch> lvl34_35 = new ArrayList<SuperCycleMatch>(matchList);
        Collections.sort(lvl34_35, new Comparator<SuperCycleMatch>() {
            @Override
            public int compare(SuperCycleMatch svr1, SuperCycleMatch svr2) {
                double score1 = svr1.getLvl34_35();
                double score2 = svr2.getLvl34_35();
                if (score1 - score2 == 0) {
                    return Integer.compare(svr1.getServerId(), svr2.getServerId());
                }
                return Double.compare(score2, score1);
            }
        });
        Map<Integer, Integer> lvl34_35Rank = Maps.newConcurrentMap();
        for (int i = 0; i < lvl34_35.size(); i++) {
            SuperCycleMatch match = lvl34_35.get(i);
            lvl34_35Rank.put(match.getServerId(), i + 1);
            LoggerService.debug("match_supercycle lvl34_35 server: {} rank: {}", match.getServerId(), i + 1);
        }
        
        List<SuperCycleMatch> lvl36_38 = new ArrayList<SuperCycleMatch>(matchList);
        Collections.sort(lvl36_38, new Comparator<SuperCycleMatch>() {
            @Override
            public int compare(SuperCycleMatch svr1, SuperCycleMatch svr2) {
                double score1 = svr1.getLvl36_38();
                double score2 = svr2.getLvl36_38();
                if (score1 - score2 == 0) {
                    return Integer.compare(svr1.getServerId(), svr2.getServerId());
                }
                return Double.compare(score2, score1);
            }
        });
        Map<Integer, Integer> lvl36_38Rank = Maps.newConcurrentMap();
        for (int i = 0; i < lvl36_38.size(); i++) {
            SuperCycleMatch match = lvl36_38.get(i);
            lvl36_38Rank.put(match.getServerId(), i + 1);
            LoggerService.debug("match_supercycle lvl36_38 server: {} rank: {}", match.getServerId(), i + 1);
        }

        List<SuperCycleMatch> lvl39_41 = new ArrayList<SuperCycleMatch>(matchList);
        Collections.sort(lvl39_41, new Comparator<SuperCycleMatch>() {
            @Override
            public int compare(SuperCycleMatch svr1, SuperCycleMatch svr2) {
                double score1 = svr1.getLvl39_41();
                double score2 = svr2.getLvl39_41();
                if (score1 - score2 == 0) {
                    return Integer.compare(svr1.getServerId(), svr2.getServerId());
                }
                return Double.compare(score2, score1);
            }
        });
        Map<Integer, Integer> lvl39_41Rank = Maps.newConcurrentMap();
        for (int i = 0; i < lvl39_41.size(); i++) {
            SuperCycleMatch match = lvl39_41.get(i);
            lvl39_41Rank.put(match.getServerId(), i + 1);
            LoggerService.debug("match_supercycle lvl39_41 server: {} rank: {}", match.getServerId(), i + 1);
        }
        
        
        for (SuperCycleMatch match : matchList) {
            match.calcScore(top3AlliPowerRank.get(match.getServerId()), top10UserPowerAvegRank.get(match.getServerId()), top1AlliPowerRank.get(match.getServerId()),
                    lvl26_29Rank.get(match.getServerId()), lvl30_33Rank.get(match.getServerId()), lvl34_35Rank.get(match.getServerId()), lvl36_38Rank.get(match.getServerId()),
                    lvl39_41Rank.get(match.getServerId()));
        }
        
        Collections.sort(matchList, new Comparator<SuperCycleMatch>() {
            @Override
            public int compare(SuperCycleMatch svr1, SuperCycleMatch svr2) {
                double score1 = svr1.getMatchScore();
                double score2 = svr2.getMatchScore();
                if (score1 - score2 == 0) {
                    return Integer.compare(svr1.getServerId(), svr2.getServerId());
                }
                return Double.compare(score1, score2);
            }
        });


        for (SuperCycleMatch match : matchList) {
            LoggerService.debug("match_supercycle order: {} ", match.getServerId());
        }

        Map<Integer, String> groupMap = Maps.newHashMap();
        for (int i = 0; i < matchList.size(); i += 1) {
            SuperCycleMatch atk = matchList.get(i);
            for (int j = 0; j < matchList.size(); j += 1) {
                if (j == i) {
                    continue;
                }
                SuperCycleMatch def = matchList.get(j);
                if (groupMap.containsKey(atk.getServerId()) || groupMap.containsKey(def.getServerId())) {
                    continue;
                }
                if (atk.getLastFight1() == def.getServerId() || atk.getLastFight2() == def.getServerId() || atk.getLastFight3() == def.getServerId() || atk.getLastFight4() == def.getServerId()) {
                    LoggerService.debug("match_supercycle fail {} , {} last fight error", atk.getServerId(), def.getServerId());
                    continue;
                }
                if (def.getLastFight1() == atk.getServerId() || def.getLastFight2() == atk.getServerId() || def.getLastFight3() == atk.getServerId() || def.getLastFight4() == atk.getServerId()) {
                    LoggerService.debug("match_supercycle fail {} , {} last fight error", atk.getServerId(), def.getServerId());
                    continue;
                }
                if (Math.abs(atk.getWinnerRate() - def.getWinnerRate()) > 0.3f) {
                    LoggerService.debug("match_supercycle fail {} , {}, winner rate error", atk.getServerId(), def.getServerId());
                    continue;
                }
                if (Math.abs(atk.getServerId() - def.getServerId()) > 300) {
                    LoggerService.debug("match_supercycle fail {} , {}, {}", atk.getServerId(), def.getServerId());
                    continue;
                }
                String uuid = UUID.randomUUID().toString();
                groupMap.put(atk.getServerId(), uuid);
                groupMap.put(def.getServerId(), uuid);
                LoggerService.debug("match_supercycle success {} , {}, {}", atk.getServerId(), def.getServerId(), uuid);
                break;
            }
        }

        for (SuperCycleMatch match : matchList) {
            if (groupMap.containsKey(match.getServerId())) {
                match.setGroupId(groupMap.get(match.getServerId()));
                dbTool.update(match);
            } else {
                LoggerService.debug("match_supercycle failed  {} ", match.getServerId());
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
