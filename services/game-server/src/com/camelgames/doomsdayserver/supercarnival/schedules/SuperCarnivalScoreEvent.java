package com.camelgames.doomsdayserver.supercarnival.schedules;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogSource;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCarnivalActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCarnivalActivityConf.SuperCarnivalTaskConf;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCarnivalIndependentActivityConf;
import com.camelgames.doomsdayserver.bean.supercarnival.SuperCarnivalWarAllianceScoreLog;
import com.camelgames.doomsdayserver.bean.supercarnival.SuperCarnivalWarUserScoreLog;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarMailManager;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PopularityService;
import com.camelgames.doomsdayserver.service.activity.common.SuperCarnivalActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SuperCarnivalIndependentActivityManager;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalDbToolManager;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalMailService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarAlli;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarRealm;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarUser;
import com.camelgames.doomsdayserver.supercycle.SuperCycleTicketService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

public class SuperCarnivalScoreEvent extends ScheduleEvent {

    private static final AtomicLong AutoIdx = new AtomicLong(1);

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        // 由于从dbTool的update会覆盖原有数据,所以修改SuperCarnivalWarRealm,SuperCarnivalWarAlli,SuperCarnivalWarUser的操作都采取单线程的方式修改
        if (AutoIdx.incrementAndGet() % 600 == 0) {
            syncRealmMail(); // 十分钟执行一次,实时性要求不高
        } else {
            boolean updateRealm = checkTicketMail();
            if (updateRealm) {
                return;
            }
            syncStageMail();// 每秒钟执行一次,实时性要求较高
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public void syncRealmMail() {
        /*
         * 这个方法最开始设计的时候是给和大循环一起的跨服激战(type=1090)发奖用的
         * 
         * 后续因为跨服激战和大循环奖励合并，发奖语句被注销
         * 
         * 现在被重新启用，用作独立跨服激战(type=3029) 发奖用
         */
        //SuperCarnivalActivityConf conf = SuperCarnivalActivityManager.instance.getCurAct();
        SuperCarnivalIndependentActivityConf independentConf = SuperCarnivalIndependentActivityManager.instance.getCurAct();
        if (independentConf == null) {
            return;
        }
        JdbcDBTool dbTool = SuperCarnivalDbToolManager.instance.getReadDbTool();
        List<Long> warIds = dbTool.getJdbcTemplate().queryForList("select distinct war_id from " + SuperCarnivalWarRealm.EntryTableName + " where server_id=" + ConstantConfig.server_id
                + " and reward=0", Long.class);
        ConcurrentMap<Long, SuperCarnivalWar> warMap = SuperCarnivalDbToolManager.instance.loadSpecifyWars(warIds);
        for (SuperCarnivalWar war : warMap.values()) {
            if (Time.nowLong() <= war.getFinishTime() + Time.Minute * 10) {
                continue;
            }
            SuperCarnivalWarRealm realm = war.getRealmMap().get(ConstantConfig.server_id);
            if (realm.isReward()) {
                continue;
            }

            if (war.isIndependent()) {
                List<Map> topNameRows = dbTool.getList("select user_id, server_id, score, user_name from " + SuperCarnivalWarUser.EntryTableName
                        + " where war_id=" + war.getId() + " and score>0 order by score desc, user_id asc limit " + independentConf.getRewardConfLimit(),
                        new Object[] {});

                List<String> topNameList = Lists.newArrayList();
                int rankIdx = 1;
                for (Map row : topNameRows) {
                    long userId = ((Number) row.get("user_id")).longValue();
                    int serverId = ((Number) row.get("server_id")).intValue();
                    //long score = ((Number) row.get("score")).longValue();
                    String userName = row.get("user_name").toString();
                    if (serverId == realm.getServerId()) {
                        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                        if (user != null && user.isLocalUser()) {
                            if (war.isIndependent()) { //只有独立的跨服激战才发送这个游戏，和大循环合并的由大循环的逻辑处理
                                List<Reward> rewards = independentConf.getUserRankReward(rankIdx);
                                SuperCarnivalMailService.sendUserRankRewardMail(independentConf, user, rankIdx, rewards);
                                int rewardPopularity = PopularityService.instance.getRewardsPopularityCount(rewards);
                                if(rewardPopularity > 0) {
                                	PopularityService.instance.log(user.getId(), user.getAllianceId(), PopularityLogType.user, PopularityLogSource.IndependentSuperCarnival, rewardPopularity, rewardPopularity);
                                }
                            }
                        }
                    }
                    rankIdx += 1;
                    if (topNameList.size() < 10) {
                        topNameList.add(userName);
                    }
                }

                List<Long> activeUserIds = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
                for (long uid : activeUserIds) {
                    WorldUser user = WorldUserManager.getInstance().getUserRead(uid);
                    if (user != null && user.isLocalUser()) {
                        if (war.isIndependent()) {//只有独立的跨服激战才发送这个游戏，和大循环合并的由大循环的逻辑处理
                            SuperCarnivalMailService.sendRankMail(independentConf, user, topNameList);
                        }
                    }
                }
                realm.setReward(true);
                SuperCarnivalDbToolManager.instance.updateWarRealm(realm);
            }
        }
    }

    public void syncStageMail() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(ConstantConfig.server_id);

        // 同步个人积分
        Map<Long, SuperCarnivalWarUserScoreLog> userMap = Maps.newHashMap();
        List<SuperCarnivalWarUserScoreLog> userLogs = dbTool.findAll(SuperCarnivalWarUserScoreLog.class);
        for (SuperCarnivalWarUserScoreLog log : userLogs) {
            SuperCarnivalWarUserScoreLog t = userMap.get(log.getUserId());
            if (t == null) {
                t = new SuperCarnivalWarUserScoreLog();
                t.setWarId(log.getWarId());
                t.setUserId(log.getUserId());
                t.setServerId(log.getServerId());
                t.setAllianceId(log.getAllianceId());
                t.addScore(log.getScore());
                t.setLastLoginTime(log.getLastLoginTime());
                t.setUserName(log.getUserName());
                userMap.put(t.getUserId(), t);
            } else {
                t.addScore(log.getScore());
                t.setLastLoginTime(log.getLastLoginTime());
            }
            LoggerService.debug("SuperCarnivalScoreEvent server={},user={},score={}", log.getServerId(), log.getUserId(), log.getScore());
        }
        for (SuperCarnivalWarUserScoreLog log : userMap.values()) {
            SuperCarnivalWarUser userScore = SuperCarnivalDbToolManager.instance.findWarUser(log.getWarId(), log.getUserId());
            if (userScore == null) {
                userScore = new SuperCarnivalWarUser();
                userScore.setWarId(log.getWarId());
                userScore.setUserId(log.getUserId());
                userScore.setAllianceId(log.getAllianceId());
                userScore.setServerId(log.getServerId());
                userScore.addScore(log.getScore());
                userScore.setLastLoginTime(log.getLastLoginTime());
                userScore.setUserName(log.getUserName());
                userScore.setCityLvl(CityService.instance.getCityLevel(log.getUserId()));
                checkStageReward(userScore);
                SuperCarnivalDbToolManager.instance.createWarUser(userScore);
            } else {
                userScore.addScore(log.getScore());
                userScore.setLastLoginTime(log.getLastLoginTime());
                userScore.setUserName(log.getUserName());
                checkStageReward(userScore);
                SuperCarnivalDbToolManager.instance.updateWarUser(userScore);
            }
            //BattlePassService.instance.recordSetCount(userScore.getUserId(), RealmTaskType.CarnivalWarRank, (int) Math.min(Integer.MAX_VALUE, userScore.getScore()));
        }

        // 同步王国积分
        List<SuperCarnivalWarRealm> realmList = Lists.newArrayList();
        for (SuperCarnivalWarUserScoreLog log : userLogs) {
            SuperCarnivalWarRealm realm = null;
            for (SuperCarnivalWarRealm temp : realmList) {
                if (temp.getServerId() == log.getServerId() && temp.getWarId() == log.getWarId()) {
                    realm = temp;
                }
            }
            if (realm == null) {
                realm = SuperCarnivalDbToolManager.instance.findWarRealm(log.getWarId(), log.getServerId());
                if (realm != null) {
                    realmList.add(realm);
                }
            }
            if (realm != null) {
                realm.addScore(log.getScore());
            }
        }
        

        for (SuperCarnivalWarUserScoreLog log : userLogs) {
            AccountService.instance.getStorageManager().delete(log);
        }

        // 同步联盟积分
        Map<Long, SuperCarnivalWarAllianceScoreLog> alliMap = Maps.newHashMap();
        List<SuperCarnivalWarAllianceScoreLog> alliLogs = dbTool.findAll(SuperCarnivalWarAllianceScoreLog.class);
        for (SuperCarnivalWarAllianceScoreLog log : alliLogs) {
            SuperCarnivalWarAllianceScoreLog t = alliMap.get(log.getAllianceId());
            if (t == null) {
                t = new SuperCarnivalWarAllianceScoreLog();
                t.setWarId(log.getWarId());
                t.setServerId(log.getServerId());
                t.setAllianceId(log.getAllianceId());
                t.addScore(log.getScore());
                t.setAlliName(log.getAlliName());
                alliMap.put(t.getAllianceId(), t);
            } else {
                t.addScore(log.getScore());
            }
        }
        for (SuperCarnivalWarAllianceScoreLog log : alliMap.values()) {
            SuperCarnivalWarAlli alliScore = SuperCarnivalDbToolManager.instance.findWarAlli(log.getWarId(), log.getAllianceId());
            if (alliScore == null) {
                alliScore = new SuperCarnivalWarAlli();
                alliScore.setWarId(log.getWarId());
                alliScore.setAllianceId(log.getAllianceId());
                alliScore.setServerId(log.getServerId());
                alliScore.addScore(log.getScore());
                alliScore.setAlliName(log.getAlliName());
                SuperCarnivalDbToolManager.instance.createWarAlli(alliScore);
            } else {
                alliScore.addScore(log.getScore());
                alliScore.setAlliName(log.getAlliName());
                SuperCarnivalDbToolManager.instance.updateWarAlli(alliScore);
            }
            
            
            //再把激战中联盟争夺殿获得的积分加到世界积分上
            SuperCarnivalWarRealm realm = SuperCarnivalDbToolManager.instance.findWarRealm(log.getWarId(), log.getServerId());
            if (realm != null) {
            	realm.addScore(log.getScore());
            }
        }
        for (SuperCarnivalWarRealm temp : realmList) {
            SuperCarnivalDbToolManager.instance.updateWarRealm(temp);
        }
        for (SuperCarnivalWarAllianceScoreLog log : alliLogs) {
            AccountService.instance.getStorageManager().delete(log);
        }
    }

    public void checkStageReward(SuperCarnivalWarUser log) {
        SuperCarnivalWar war = SuperCarnivalService.instance.getWar(log.getWarId());
        if (war == null) {
            return;
        }
        SuperCarnivalActivityConf actConf = war.isIndependent() ? SuperCarnivalIndependentActivityManager.instance.getCurAct()
                : SuperCarnivalActivityManager.instance.getCurAct();
        if (actConf == null) {
            return;
        }
        SuperCarnivalTaskConf conf = actConf.getTaskLevel(log.getCityLvl());
        if (conf == null) {
            return;
        }
        WorldUser user = WorldUserManager.getInstance().getUserRead(log.getUserId());
        if (user == null || !user.isLocalUser()) {
            return;
        }
        if (log.getScore() >= conf.getTarget1() && !log.isRewardBox1()) {
            log.setRewardBox1(true);
            if (war.isIndependent()) { //和大循环合并的跨服激战的奖励都由跨服大循环的逻辑处理了
                SuperCarnivalMailService.sendTargetMail(actConf, user, conf.getTarget1(), conf.getReward1());
            }
        }
        if (log.getScore() >= conf.getTarget2() && !log.isRewardBox2()) {
            log.setRewardBox2(true);
            if (war.isIndependent()) {
                SuperCarnivalMailService.sendTargetMail(actConf, user, conf.getTarget2(), conf.getReward2());
            }
        }
        if (log.getScore() >= conf.getTarget3() && !log.isRewardBox3()) {
            log.setRewardBox3(true);
            if (war.isIndependent()) {
                SuperCarnivalMailService.sendTargetMail(actConf, user, conf.getTarget3(), conf.getReward3());
            }
        }
        if (log.getScore() >= conf.getTarget4() && !log.isRewardBox4()) {
            log.setRewardBox4(true);
            if (war.isIndependent()) {
                SuperCarnivalMailService.sendTargetMail(actConf, user, conf.getTarget4(), conf.getReward4());
            }
        }
        if (log.getScore() >= conf.getTarget5() && !log.isRewardBox5()) {
            log.setRewardBox5(true);
            if (war.isIndependent()) {
                SuperCarnivalMailService.sendTargetMail(actConf, user, conf.getTarget5(), conf.getReward5());
            }
        }
    }

    private boolean checkTicketMail() {
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        if (war == null || !war.isFight()) {
            return false;
        }
        SuperCarnivalActivityConf conf = war.isIndependent() ? SuperCarnivalIndependentActivityManager.instance.getCurAct()
                : SuperCarnivalActivityManager.instance.getCurAct();
        if (conf == null) {
            return false;
        }
        SuperCarnivalWarRealm realm = SuperCarnivalDbToolManager.instance.findWarRealm(war.getId(), ConstantConfig.server_id);
        if (realm == null || realm.isSuperCarnivalWarTicket()) {
            return false;
        }

        List<Long> activeUserIds = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
        for (long userId : activeUserIds) {
            SuperCycleTicketService.instance.logSuperCarnivalWarTicket(userId, war.getId());
        }

        realm.setSuperCarnivalWarTicket(true);
        SuperCarnivalDbToolManager.instance.updateWarRealm(realm);
        return true;
    }

}
