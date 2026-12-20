package com.camelgames.doomsdayserver.supercycle.schedules;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogSource;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCycleActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCycleActivityConf.SuperCycleTaskConf;
import com.camelgames.doomsdayserver.bean.mail.ActivityMail;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarMailManager;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.OpeningSettlementLedger;
import com.camelgames.doomsdayserver.service.PopularityService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.UserAchieveService;
import com.camelgames.doomsdayserver.service.activity.common.SuperCycleActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.doomsdayserver.supercycle.SuperCycleDbToolManager;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleGroup;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleReward;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleType;
import com.camelgames.doomsdayserver.supercycle.SuperCycleTicketService;
import com.camelgames.doomsdayserver.supercycle.SuperCycleUuidManager;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWar;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWarAlli;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWarRealm;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWarUser;
import com.camelgames.doomsdayserver.supercycle.bean.gamedb.SuperCycleBatchOperation;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

public class SuperCycleBatchOperationEvent extends ScheduleEvent {

    private static final AtomicLong AutoIdx = new AtomicLong(1);

    private List<Long> activeUserIds = Lists.newArrayList();

    private long lastGetActiveUserTime = 0;
    public synchronized List<Long> getActiveUserIds() {
        if (this.activeUserIds.isEmpty() || lastGetActiveUserTime + 30 * Time.Minute < Time.nowLong()) {
            activeUserIds = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
            LoggerService.debug("SuperCycleBatchOperationEvent, get active user!count={}", activeUserIds.size());
            lastGetActiveUserTime = Time.nowLong();
        }
        return this.activeUserIds;
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        // 由于从dbTool的update会覆盖原有数据,所以修改SuperCycleWarRealm,SuperCycleWarAlli,SuperCycleWarUser的操作都采取单线程的方式修改
        if (AutoIdx.incrementAndGet() % 600 == 0) {
            syncRankRewardMail();// 十分钟执行一次,实时性要求不高
        } else {
            syncStageMail(); // 每秒钟执行一次,实时性要求较高
        }
    }

    /**
     * 单线程同步玩家,联盟,王国积分数据,同时检查阶段任务是否完成
     */
    public void syncStageMail() {
        SuperCycleWar war = SuperCycleService.instance.getCurrentWar();
        if (war == null || war.periodConfig() == null) return;
        JdbcDBTool gameDBbTool = GameStorageManager.getInstance().getDbTool();
        List<SuperCycleBatchOperation> batchList = gameDBbTool.queryList("select * from " + SuperCycleBatchOperation.EntryTableName + " WHERE war_id=? ORDER BY id LIMIT 100 FOR UPDATE", SuperCycleBatchOperation.class, new Object[] {war.getId()});
        
        if (batchList.isEmpty() || !war.periodConfig().hasValidStageRewards()) return;
        for (SuperCycleBatchOperation op : batchList) {
            if (op.getWarId()!=war.getId()) throw new IllegalStateException("Cycle batch changed");
        }
        SuperCycleWarRealm server = SuperCycleDbToolManager.instance.findSuperCycleServer(war.getId(), ConstantConfig.server_id);
        if (server==null) {
            LoggerService.error("Missing realm, review warId={}",war.getId());
            return;
        }
        SuperCycleUuidManager.instance.checkDuplicate(batchList);
        
        Set<Long> userIds = Sets.newHashSet();
        Set<Long> alliIds = Sets.newHashSet();
        for (SuperCycleBatchOperation oper : batchList) {
            userIds.add(oper.getUserId());
            alliIds.add(oper.getAllianceId());
            LoggerService.debug("super_cycle_batch_event warId={},oper={},user={},war={},alli={},server={},lvl={},0={}+{}+{}+{}+{}+{}", oper.getWarId(),
                    oper.getUuidStr(), oper.getUserId(), oper.getWarId(), oper.getAllianceId(), oper.getServerId(), oper.getCityLvl(), oper.getPowerScore(),
                    oper.getRecruitScore(), oper.getKillScore(), oper.getFarmScore(), oper.getNpcScore(), oper.getCarnival1Score());
        }

        for (SuperCycleBatchOperation o : batchList) {
            server.addBatchOperation(o);
            LoggerService.debug("super_cycle_batch_event warId={},server={},{}={}+{}+{}+{}+{}+{}+{}+{}", war.getId(), server.getServerId(), server.getTotalScore(),
                    server.getPowerScore(), server.getRecruitScore(), server.getKillScore(), server.getFarmScore(), server.getNpcScore(),
                    server.getCarnival1Score(),server.getCarnivalRobScore(),server.getCarnivalLostScore());
        }
        checkSpaceWarTicket(war, server);
        SuperCycleDbToolManager.instance.updateSuperCycleServer(server);


        Map<Long, SuperCycleWarUser> createUserMap = Maps.newHashMap();
        Map<Long, SuperCycleWarUser> updateUserMap = SuperCycleDbToolManager.instance.findSuperCycleUserMap(war.getId(), userIds);
        Map<Long, SuperCycleWarAlli> createAlliMap = Maps.newHashMap();
        Map<Long, SuperCycleWarAlli> updateAlliMap = SuperCycleDbToolManager.instance.findSuperCycleAlliMap(war.getId(), alliIds);
        for (SuperCycleBatchOperation o : batchList) {
        	SuperCycleWarUser user = updateUserMap.get(o.getUserId());
            if (user == null) {
                user = createUserMap.get(o.getUserId());
                if (user == null) {
                    user = new SuperCycleWarUser();
                    user.setWarId(war.getId());
                    user.setUserId(o.getUserId());
                    createUserMap.put(user.getUserId(), user);
                }
            }
            user.addBatchOperation(o);
            LoggerService.debug("super_cycle_batch_event warId={},user={},{}={}+{}+{}+{}+{}+{}", war.getId(), user.getUserId(), user.getTotalScore(),
                    user.getPowerScore(), user.getRecruitScore(), user.getKillScore(), user.getFarmScore(), user.getNpcScore(), user.getCarnival1Score());
            

            if (o.getAllianceId() != AllianceInfo.NO_ALLIANCE) {
                SuperCycleWarAlli alli = updateAlliMap.get(o.getAllianceId());
                if (alli == null) {
                    alli = createAlliMap.get(o.getAllianceId());
                    if (alli == null) {
                        alli = new SuperCycleWarAlli();
                        alli.setWarId(war.getId());
                        alli.setAllianceId(o.getAllianceId());
                        createAlliMap.put(o.getAllianceId(), alli);
                    }
                }
                alli.addBatchOperation(o);
                LoggerService.debug("super_cycle_batch_event warId={},alli={},{}={}+{}+{}+{}+{}+{}+{}+{}", war.getId(), alli.getAllianceId(), alli.getTotalScore(),
                        alli.getPowerScore(), alli.getRecruitScore(), alli.getKillScore(), alli.getFarmScore(), alli.getNpcScore(), alli.getCarnival1Score(),alli.getCarnivalRobScore(),alli.getCarnivalLostScore());
            }
        }
        for (SuperCycleWarUser c : createUserMap.values()) {
            checkStageReward(war, c);
            SuperCycleDbToolManager.instance.createSuperCycleUser(c);
        }
        for (SuperCycleWarUser c : updateUserMap.values()) {
            checkStageReward(war, c);
            SuperCycleDbToolManager.instance.updateSuperCycleUser(c);
        }
        for (SuperCycleWarAlli c : createAlliMap.values()) {
            SuperCycleDbToolManager.instance.createSuperCycleAlli(c);
        }
        for (SuperCycleWarAlli c : updateAlliMap.values()) {
            SuperCycleDbToolManager.instance.updateSuperCycleAlli(c);
        }

        // 删除游戏服每条积分记录
        List<Long> deleteIds = Lists.newArrayList();
        for (SuperCycleBatchOperation b : batchList) {
            deleteIds.add(b.getId());
        }
        int removed = gameDBbTool.getJdbcTemplate().update("DELETE FROM " + SuperCycleBatchOperation.EntryTableName
                + " WHERE war_id=? AND id IN (" + GameUtility.convertListToString(deleteIds) + ")",new Object[]{war.getId()});
        if (removed != batchList.size()) throw new IllegalStateException("Cycle batch changed");
    }

    /**
     * 发阶段奖励
     */
    private void checkStageReward(SuperCycleWar war, SuperCycleWarUser cycle) {
        SuperCycleActivityConf conf = war.periodConfig();
        if (conf == null) {
            return;
        }
        WorldUser user = WorldUserManager.getInstance().getUserRead(cycle.getUserId());
        if (user == null || !user.isLocalUser()) {
            return;
        }
        SuperCycleTaskConf power = conf.getTaskConf(war, SuperCycleType.power_score, cycle.getUserId());
        if (power != null && power.hasValidRewards()) {
            if (power.getTarget1() > 0 && cycle.getPowerScore() >= power.getTarget1() && !cycle.isPowerBox1()) {
                cycle.setPowerBox1(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.power_score, 1, power.getTarget1(), power.getReward1());
                LoggerService.debug("super_cycle_batch_event warId={} user={} power1={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getPowerScore(), power.getTarget1(), RewardUtil
                        .convertListToStr(power.getReward1()));
            }
            if (power.getTarget2() > 0 && cycle.getPowerScore() >= power.getTarget2() && !cycle.isPowerBox2()) {
                cycle.setPowerBox2(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.power_score, 2, power.getTarget2(), power.getReward2());
                LoggerService.debug("super_cycle_batch_event warId={} user={} power2={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getPowerScore(), power.getTarget2(), RewardUtil
                        .convertListToStr(power.getReward2()));
            }
            if (power.getTarget3() > 0 && cycle.getPowerScore() >= power.getTarget3() && !cycle.isPowerBox3()) {
                cycle.setPowerBox3(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.power_score, 3, power.getTarget3(), power.getReward3());
                LoggerService.debug("super_cycle_batch_event warId={} user={} power3={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getPowerScore(), power.getTarget3(), RewardUtil
                        .convertListToStr(power.getReward3()));
            }
            if (power.getTarget4() > 0 && cycle.getPowerScore() >= power.getTarget4() && !cycle.isPowerBox4()) {
                cycle.setPowerBox4(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.power_score, 4, power.getTarget4(), power.getReward4());
                LoggerService.debug("super_cycle_batch_event warId={} user={} power4={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getPowerScore(), power.getTarget4(), RewardUtil
                        .convertListToStr(power.getReward4()));
            }
            if (power.getTarget5() > 0 && cycle.getPowerScore() >= power.getTarget5() && !cycle.isPowerBox5()) {
                cycle.setPowerBox5(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.power_score, 5, power.getTarget5(), power.getReward5());
                LoggerService.debug("super_cycle_batch_event warId={} user={} power5={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getPowerScore(), power.getTarget5(), RewardUtil
                        .convertListToStr(power.getReward5()));
            }
        }

        SuperCycleTaskConf recruit = conf.getTaskConf(war, SuperCycleType.recruit_score, cycle.getUserId());
        if (recruit != null && recruit.hasValidRewards()) {
            if (recruit.getTarget1() > 0 && cycle.getRecruitScore() >= recruit.getTarget1() && !cycle.isRecruitBox1()) {
                cycle.setRecruitBox1(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.recruit_score, 1, recruit.getTarget1(), recruit.getReward1());
                LoggerService.debug("super_cycle_batch_event warId={} user={} recruit1={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getRecruitScore(), recruit.getTarget1(), RewardUtil
                        .convertListToStr(recruit.getReward1()));
            }
            if (recruit.getTarget2() > 0 && cycle.getRecruitScore() >= recruit.getTarget2() && !cycle.isRecruitBox2()) {
                cycle.setRecruitBox2(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.recruit_score, 2, recruit.getTarget2(), recruit.getReward2());
                LoggerService.debug("super_cycle_batch_event warId={} user={} recruit2={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getRecruitScore(), recruit.getTarget1(), RewardUtil
                        .convertListToStr(recruit.getReward2()));
            }
            if (recruit.getTarget3() > 0 && cycle.getRecruitScore() >= recruit.getTarget3() && !cycle.isRecruitBox3()) {
                cycle.setRecruitBox3(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.recruit_score, 3, recruit.getTarget3(), recruit.getReward3());
                LoggerService.debug("super_cycle_batch_event warId={} user={} recruit3={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getRecruitScore(), recruit.getTarget1(), RewardUtil
                        .convertListToStr(recruit.getReward3()));
            }
            if (recruit.getTarget4() > 0 && cycle.getRecruitScore() >= recruit.getTarget4() && !cycle.isRecruitBox4()) {
                cycle.setRecruitBox4(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.recruit_score, 4, recruit.getTarget4(), recruit.getReward4());
                LoggerService.debug("super_cycle_batch_event warId={} user={} recruit4={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getRecruitScore(), recruit.getTarget1(), RewardUtil
                        .convertListToStr(recruit.getReward4()));
            }
            if (recruit.getTarget5() > 0 && cycle.getRecruitScore() >= recruit.getTarget5() && !cycle.isRecruitBox5()) {
                cycle.setRecruitBox5(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.recruit_score, 5, recruit.getTarget5(), recruit.getReward5());
                LoggerService.debug("super_cycle_batch_event warId={} user={} recruit5={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getRecruitScore(), recruit.getTarget1(), RewardUtil
                        .convertListToStr(recruit.getReward5()));
            }
        }

        SuperCycleTaskConf farm = conf.getTaskConf(war, SuperCycleType.farm_score, cycle.getUserId());
        if (farm != null && farm.hasValidRewards()) {
            if (farm.getTarget1() > 0 && cycle.getFarmScore() >= farm.getTarget1() && !cycle.isFarmBox1()) {
                cycle.setFarmBox1(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.farm_score, 1, farm.getTarget1(), farm.getReward1());
                LoggerService.debug("super_cycle_batch_event warId={} user={} farm1={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getFarmScore(), farm.getTarget1(), RewardUtil
                        .convertListToStr(farm.getReward1()));
            }
            if (farm.getTarget2() > 0 && cycle.getFarmScore() >= farm.getTarget2() && !cycle.isFarmBox2()) {
                cycle.setFarmBox2(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.farm_score, 2, farm.getTarget2(), farm.getReward2());
                LoggerService.debug("super_cycle_batch_event warId={} user={} farm2={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getFarmScore(), farm.getTarget2(), RewardUtil
                        .convertListToStr(farm.getReward2()));
            }
            if (farm.getTarget3() > 0 && cycle.getFarmScore() >= farm.getTarget3() && !cycle.isFarmBox3()) {
                cycle.setFarmBox3(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.farm_score, 3, farm.getTarget3(), farm.getReward3());
                LoggerService.debug("super_cycle_batch_event warId={} user={} farm3={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getFarmScore(), farm.getTarget3(), RewardUtil
                        .convertListToStr(farm.getReward3()));
            }
            if (farm.getTarget4() > 0 && cycle.getFarmScore() >= farm.getTarget4() && !cycle.isFarmBox4()) {
                cycle.setFarmBox4(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.farm_score, 4, farm.getTarget4(), farm.getReward4());
                LoggerService.debug("super_cycle_batch_event warId={} user={} farm4={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getFarmScore(), farm.getTarget4(), RewardUtil
                        .convertListToStr(farm.getReward4()));
            }
            if (farm.getTarget5() > 0 && cycle.getFarmScore() >= farm.getTarget5() && !cycle.isFarmBox5()) {
                cycle.setFarmBox5(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.farm_score, 5, farm.getTarget5(), farm.getReward5());
                LoggerService.debug("super_cycle_batch_event warId={} user={} farm5={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getFarmScore(), farm.getTarget5(), RewardUtil
                        .convertListToStr(farm.getReward5()));
            }
        }

        SuperCycleTaskConf npc = conf.getTaskConf(war, SuperCycleType.npc_score, cycle.getUserId());
        if (npc != null && npc.hasValidRewards()) {
            if (npc.getTarget1() > 0 && cycle.getNpcScore() >= npc.getTarget1() && !cycle.isNpcBox1()) {
                cycle.setNpcBox1(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.npc_score, 1, npc.getTarget1(), npc.getReward1());
                LoggerService.debug("super_cycle_batch_event warId={} user={} npc1={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getNpcScore(), npc.getTarget1(), RewardUtil
                        .convertListToStr(npc.getReward1()));
            }
            if (npc.getTarget2() > 0 && cycle.getNpcScore() >= npc.getTarget2() && !cycle.isNpcBox2()) {
                cycle.setNpcBox2(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.npc_score, 2, npc.getTarget2(), npc.getReward2());
                LoggerService.debug("super_cycle_batch_event warId={} user={} npc2={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getNpcScore(), npc.getTarget2(), RewardUtil
                        .convertListToStr(npc.getReward2()));
            }
            if (npc.getTarget3() > 0 && cycle.getNpcScore() >= npc.getTarget3() && !cycle.isNpcBox3()) {
                cycle.setNpcBox3(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.npc_score, 3, npc.getTarget3(), npc.getReward3());
                LoggerService.debug("super_cycle_batch_event warId={} user={} npc3={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getNpcScore(), npc.getTarget3(), RewardUtil
                        .convertListToStr(npc.getReward3()));
            }
            if (npc.getTarget4() > 0 && cycle.getNpcScore() >= npc.getTarget4() && !cycle.isNpcBox4()) {
                cycle.setNpcBox4(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.npc_score, 4, npc.getTarget4(), npc.getReward4());
                LoggerService.debug("super_cycle_batch_event warId={} user={} npc4={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getNpcScore(), npc.getTarget4(), RewardUtil
                        .convertListToStr(npc.getReward4()));
            }
            if (npc.getTarget5() > 0 && cycle.getNpcScore() >= npc.getTarget5() && !cycle.isNpcBox5()) {
                cycle.setNpcBox5(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.npc_score, 5, npc.getTarget5(), npc.getReward5());
                LoggerService.debug("super_cycle_batch_event warId={} user={} npc5={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getNpcScore(), npc.getTarget5(), RewardUtil
                        .convertListToStr(npc.getReward5()));
            }
        }

        SuperCycleTaskConf kill = conf.getTaskConf(war, SuperCycleType.kill_score, cycle.getUserId());
        if (kill != null && kill.hasValidRewards()) {
            if (kill.getTarget1() > 0 && cycle.getKillScore() >= kill.getTarget1() && !cycle.isKillBox1()) {
                cycle.setKillBox1(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.kill_score, 1, kill.getTarget1(), kill.getReward1());
                LoggerService.debug("super_cycle_batch_event warId={} user={} kill1={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getKillScore(), kill.getTarget1(), RewardUtil
                        .convertListToStr(kill.getReward1()));
            }
            if (kill.getTarget2() > 0 && cycle.getKillScore() >= kill.getTarget2() && !cycle.isKillBox2()) {
                cycle.setKillBox2(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.kill_score, 2, kill.getTarget2(), kill.getReward2());
                LoggerService.debug("super_cycle_batch_event warId={} user={} kill2={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getKillScore(), kill.getTarget2(), RewardUtil
                        .convertListToStr(kill.getReward2()));
            }
            if (kill.getTarget3() > 0 && cycle.getKillScore() >= kill.getTarget3() && !cycle.isKillBox3()) {
                cycle.setKillBox3(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.kill_score, 3, kill.getTarget3(), kill.getReward3());
                LoggerService.debug("super_cycle_batch_event warId={} user={} kill3={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getKillScore(), kill.getTarget3(), RewardUtil
                        .convertListToStr(kill.getReward3()));
            }
            if (kill.getTarget4() > 0 && cycle.getKillScore() >= kill.getTarget4() && !cycle.isKillBox4()) {
                cycle.setKillBox4(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.kill_score, 4, kill.getTarget4(), kill.getReward4());
                LoggerService.debug("super_cycle_batch_event warId={} user={} kill4={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getKillScore(), kill.getTarget4(), RewardUtil
                        .convertListToStr(kill.getReward4()));
            }
            if (kill.getTarget5() > 0 && cycle.getKillScore() >= kill.getTarget5() && !cycle.isKillBox5()) {
                cycle.setKillBox5(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.kill_score, 5, kill.getTarget5(), kill.getReward5());
                LoggerService.debug("super_cycle_batch_event warId={} user={} kill5={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getKillScore(), kill.getTarget5(), RewardUtil
                        .convertListToStr(kill.getReward5()));
            }
        }

        SuperCycleTaskConf carnival1 = conf.getTaskConf(war, SuperCycleType.carnival1_score, cycle.getUserId());
        if (carnival1 != null && carnival1.hasValidRewards()) {
            if (carnival1.getTarget1() > 0 && cycle.getCarnival1Score() >= carnival1.getTarget1() && !cycle.isCarnival1Box1()) {
                cycle.setCarnival1Box1(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.carnival1_score, 1, carnival1.getTarget1(), carnival1.getReward1());
                LoggerService.debug("super_cycle_batch_event warId={} user={} carnival11={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getCarnival1Score(), carnival1.getTarget1(),
                        RewardUtil.convertListToStr(carnival1.getReward1()));
            }
            if (carnival1.getTarget2() > 0 && cycle.getCarnival1Score() >= carnival1.getTarget2() && !cycle.isCarnival1Box2()) {
                cycle.setCarnival1Box2(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.carnival1_score, 2, carnival1.getTarget2(), carnival1.getReward2());
                LoggerService.debug("super_cycle_batch_event warId={} user={} carnival12={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getCarnival1Score(), carnival1.getTarget2(),
                        RewardUtil.convertListToStr(carnival1.getReward2()));
            }
            if (carnival1.getTarget3() > 0 && cycle.getCarnival1Score() >= carnival1.getTarget3() && !cycle.isCarnival1Box3()) {
                cycle.setCarnival1Box3(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.carnival1_score, 3, carnival1.getTarget3(), carnival1.getReward3());
                LoggerService.debug("super_cycle_batch_event warId={} user={} carnival13={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getCarnival1Score(), carnival1.getTarget3(),
                        RewardUtil.convertListToStr(carnival1.getReward3()));
            }
            if (carnival1.getTarget4() > 0 && cycle.getCarnival1Score() >= carnival1.getTarget4() && !cycle.isCarnival1Box4()) {
                cycle.setCarnival1Box4(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.carnival1_score, 4, carnival1.getTarget4(), carnival1.getReward4());
                LoggerService.debug("super_cycle_batch_event warId={} user={} carnival14={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getCarnival1Score(), carnival1.getTarget4(),
                        RewardUtil.convertListToStr(carnival1.getReward4()));
            }
            if (carnival1.getTarget5() > 0 && cycle.getCarnival1Score() >= carnival1.getTarget5() && !cycle.isCarnival1Box5()) {
                cycle.setCarnival1Box5(true);
                sendStageRewardMail(war, conf, user, SuperCycleType.carnival1_score, 5, carnival1.getTarget5(), carnival1.getReward5());
                LoggerService.debug("super_cycle_batch_event warId={} user={} carnival15={}>{} rewards={}", war.getId(), cycle.getUserId(), cycle.getCarnival1Score(), carnival1.getTarget5(),
                        RewardUtil.convertListToStr(carnival1.getReward5()));
            }
        }

        //BattlePassService.instance.recordSetCount(user.getId(), RealmTaskType.CycleGroupRank, (int) Math.min(Integer.MAX_VALUE, cycle.getTotalScore()));
    }

    private void sendStageRewardMail(SuperCycleWar war, SuperCycleActivityConf conf, WorldUser user, SuperCycleType type, int boxTier, long target, List<Reward> rewards) {
        if (!OpeningSettlementLedger.claimDelivery(OpeningSettlementLedger.ACT_SUPER_CYCLE, war.getId(), user.getId(), "stage_box_" + type.id(), boxTier)) {
            return;
        }
        SuperCycleGroup groupType = SuperCycleGroup.getGroup(war);
        String title = conf.getStageTitle(groupType, type, user.getLanguage());
        String content = conf.getStageRewardMailContent(groupType, type, user.getLanguage(), target);

        ActivityMail mail = new ActivityMail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(MailType.ActivityAnno);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(conf.getId());
        mail.setValue1(type.id());
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }
        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        mail.setValue2((int) target);
        MailService.instance.createRewardMail(mail);
        
        int rewardPopularity = PopularityService.instance.getRewardsPopularityCount(rewards);
        if(rewardPopularity > 0) {
        	PopularityService.instance.log(user.getId(), user.getAllianceId(), PopularityLogType.user, PopularityLogSource.superCycle, rewardPopularity, rewardPopularity);
        }
    }

    private static final class PendingCrossFlags {
        final long warId;
        final int serverId;
        final List<String> flags;

        PendingCrossFlags(long warId, int serverId, List<String> flags) {
            this.warId = warId;
            this.serverId = serverId;
            this.flags = flags;
        }
    }

    private void settleStageRank(SuperCycleActivityConf conf, SuperCycleWar war, SuperCycleWarRealm realm,
            SuperCycleType type, String flagCol, List<String> settledFlags) {
        String stageKind = "rank_" + type.name();
        if (!OpeningSettlementLedger.lockStageAndIsGameCommitted(OpeningSettlementLedger.ACT_SUPER_CYCLE, war.getId(), stageKind)) {
            LoggerService.debug("super_cycle_batch_event warId={}, top_{}_rank", war.getId(), type.name());
            List<Map> topNameRows = checkRankReward(conf, war, realm, type, SuperCycleReward.Stage);
            checkNextMail(conf, war, realm, topNameRows, type, war.getCurType());
            OpeningSettlementLedger.markStageGameCommitted(OpeningSettlementLedger.ACT_SUPER_CYCLE, war.getId(), stageKind);
        }
        settledFlags.add(flagCol);
    }

    /**
     * 检查阶段结束后,各个阶段排名和最终排名奖励邮件
     */
    public void syncRankRewardMail() {
        long time = Time.nowLong() - Time.Minute * 10;
        JdbcDBTool dbTool = SuperCycleDbToolManager.instance.getReadDbTool();
        List<Long> warIds = dbTool.getJdbcTemplate().queryForList("select distinct war_id from " + SuperCycleWarRealm.EntryTableName + " where server_id=" + ConstantConfig.server_id
                        + " and (power_reward=0 or recruit_reward=0 or farm_reward=0 or npc_reward=0 or kill_reward=0 or total_reward=0 or carnival1_reward=0) order by war_id asc",
                Long.class);
        if (warIds.isEmpty()) {
            return;
        }
        Collections.sort(warIds);
        ConcurrentMap<Long, SuperCycleWar> warMap = SuperCycleDbToolManager.instance.loadSpecifyWars(warIds);
        final List<PendingCrossFlags> pendingCrossUpdates = new ArrayList<PendingCrossFlags>();
        for (Long warId : warIds) {
            SuperCycleWar war = warMap.get(warId);
            if (war == null) {
                continue;
            }
            SuperCycleActivityConf conf = war.periodConfig();
            if (conf == null) {
                LoggerService.error("Unbound cycle requires reconciliation, warId={}", war.getId());
                continue;
            }
            SuperCycleWarRealm realm = war.getRealmMap().get(ConstantConfig.server_id);
            if (realm==null) {
                LoggerService.error("Missing settlement realm, review warId={}",war.getId());
                continue;
            }
            List<String> settledFlags = new ArrayList<String>();
            if (!realm.isPowerReward() && war.getPowerStartTime() > 0 && war.getPowerEndTime() > 0 && war.getPowerEndTime() < time) {
                settleStageRank(conf, war, realm, SuperCycleType.power_score, "power_reward", settledFlags);
            }
            if (!realm.isRecruitReward() && war.getRecruitStartTime() > 0 && war.getRecruitEndTime() > 0 && war.getRecruitEndTime() < time) {
                settleStageRank(conf, war, realm, SuperCycleType.recruit_score, "recruit_reward", settledFlags);
            }
            if (!realm.isFarmReward() && war.getFarmStartTime() > 0 && war.getFarmEndTime() > 0 && war.getFarmEndTime() < time) {
                settleStageRank(conf, war, realm, SuperCycleType.farm_score, "farm_reward", settledFlags);
            }
            if (!realm.isNpcReward() && war.getNpcStartTime() > 0 && war.getNpcEndTime() > 0 && war.getNpcEndTime() < time) {
                settleStageRank(conf, war, realm, SuperCycleType.npc_score, "npc_reward", settledFlags);
            }
            if (!realm.isKillReward() && war.getKillStartTime() > 0 && war.getKillEndTime() > 0 && war.getKillEndTime() < time) {
                settleStageRank(conf, war, realm, SuperCycleType.kill_score, "kill_reward", settledFlags);
            }
            if (!realm.isCarnival1Reward() && war.getCarnival1StartTime() > 0 && war.getCarnival1EndTime() > 0 && war.getCarnival1EndTime() < time) {
                settleStageRank(conf, war, realm, SuperCycleType.carnival1_score, "carnival1_reward", settledFlags);
            }
            if (!realm.isTotalReward() && war.getMaxEndTime() > 0 && war.getMaxEndTime() < time) {
                String stageKind = "rank_total";
                if (!OpeningSettlementLedger.lockStageAndIsGameCommitted(OpeningSettlementLedger.ACT_SUPER_CYCLE, war.getId(), stageKind)) {
                    LoggerService.debug("super_cycle_batch_event warId={}, top_user_rank", war.getId());
                    List<Map> topNameRows = checkRankReward(conf, war, realm, null, SuperCycleReward.User);

                    checkNextMail(conf, war, realm, topNameRows, null, null);

                    LoggerService.debug("super_cycle_batch_event warId={}, top_alli_rank", war.getId());
                    checkTopAlli(conf, war);
                    LoggerService.debug("super_cycle_batch_event warId={}, top_realm_rank", war.getId());
                    checkTopRealm(conf, war);
                    OpeningSettlementLedger.markStageGameCommitted(OpeningSettlementLedger.ACT_SUPER_CYCLE, war.getId(), stageKind);
                }
                settledFlags.add("total_reward");
            }
            if (!settledFlags.isEmpty()) {
                pendingCrossUpdates.add(new PendingCrossFlags(war.getId(), ConstantConfig.server_id, settledFlags));
            }
        }
        if (!pendingCrossUpdates.isEmpty()) {
            RequestContext.onAfterCommit(new Runnable() {
                @Override
                public void run() {
                    for (PendingCrossFlags item : pendingCrossUpdates) {
                        SuperCycleDbToolManager.instance.markRealmRewardFlags(item.warId, item.serverId, item.flags);
                    }
                }
            });
        }
    }

    public void checkTopAlli(SuperCycleActivityConf conf, SuperCycleWar war) {
        SuperCycleGroup groupType = SuperCycleGroup.getGroup(war);
        List<String> titleIds = conf.getTopAlliContent(groupType);
        if (titleIds.isEmpty()) {
            return;
        }
        int limitCnt = conf.getRewardConfLimit(SuperCycleGroup.getGroup(war), SuperCycleReward.Alli, null);
        String sql = "select alliance_id, server_id, alli_name from " + SuperCycleWarAlli.EntryTableName + " where war_id=" + war.getId() + " order by total_score desc, alliance_id asc limit "
                + limitCnt;

        List<Map> rows = SuperCycleDbToolManager.instance.getReadDbTool().getList(sql, new Object[] {});
        if (rows.isEmpty()) {
            return;
        }

        List<String> topNames = Lists.newArrayList();
        for (Map row : rows) {
            topNames.add(row.get("alli_name").toString());
        }
        List<String> contentParams = Lists.newArrayList();
        contentParams.add(topNames.get(0));
        for (int i = 1; i <= 10; i++) {
            contentParams.add(topNames.size() >= i ? topNames.get(i - 1) : "");
        }

        LoggerService.debug("SuperCycleBatchOperationEvent.checkTopAlli. war={}, alliance={}", war.getId(), JsonUtils.toString(contentParams));

        Map<Long, List<Reward>> rewardMap = Maps.newHashMap();
        Map<Long, Integer> rankTierMap = Maps.newHashMap();
        for (long userId : this.getActiveUserIds()) {
            rewardMap.put(userId, new ArrayList<Reward>());
            rankTierMap.put(userId, 0);
        }
        int rankIdx = 0;
        for (Map row : rows) {
            rankIdx += 1;
            long allianceId = ((Number) row.get("alliance_id")).longValue();
            int serverId = ((Number) row.get("server_id")).intValue();
            if (serverId != ConstantConfig.server_id) {
                continue;
            }
            Set<Long> userIds = AllianceService.instance.getAllianceMemberIdList(allianceId);
            for (long uid : userIds) {
                rewardMap.put(uid, conf.getRewardRankList(SuperCycleGroup.getGroup(war), SuperCycleReward.Alli, rankIdx, null));
                rankTierMap.put(uid, rankIdx);
            }
        }

        for (long userId : rewardMap.keySet()) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            if (user == null || !user.isLocalUser()) {
                LoggerService.error("SuperCycleBatch AlliReward {} not exist", userId);
                continue;
            }
            List<Reward> rewards = rewardMap.get(userId);
            int userTier = rankTierMap.containsKey(userId) ? rankTierMap.get(userId) : 0;
            String rewardKind = rewards.size() > 0 ? "rank_total_alli" : "anno_total_alli";
            if (!OpeningSettlementLedger.claimDelivery(OpeningSettlementLedger.ACT_SUPER_CYCLE, war.getId(), userId, rewardKind, userTier)) {
                continue;
            }
            String title = conf.getTextById(titleIds.get(0), user.getLanguage());
            String content = MessageFormat.format(conf.getTextById(titleIds.get(1), user.getLanguage()), contentParams.toArray(new String[0]));

            ActivityMail mail = new ActivityMail();
            mail.setReceiver(userId);
            mail.setUserId(userId);
            mail.setMailType(MailType.ActivityAnno);
            mail.setReward(RewardUtil.toList(rewards));
            mail.setActivityId(conf.getId());
            if (title != null) {
                MailText titleText = new MailText();
                titleText.setDefaultLan(user.getLanguage());
                titleText.setText(user.getLanguage(), title);
                titleText.setType(MailTextType.Title);
                TextService.instance.create(titleText);
                mail.setTitle(titleText.getId());
            }
            if (content != null) {
                MailText contentText = new MailText();
                contentText.setDefaultLan(user.getLanguage());
                contentText.setText(user.getLanguage(), content);
                contentText.setType(MailTextType.Content);
                TextService.instance.create(contentText);
                mail.setContent(contentText.getId());
            }
            if (rewards.size() > 0) {
                MailService.instance.createRewardMail(mail);
            } else {
                MailService.instance.createNewMail(mail);
            }
            LoggerService.debug("SuperCycleBatchOperationEvent.checkTopAlli. war={}, user={}, reward={}", war.getId(), userId, RewardUtil.to(rewards));
        }
    }

    public void checkTopRealm(SuperCycleActivityConf conf, SuperCycleWar war) {
        SuperCycleGroup groupType = SuperCycleGroup.getGroup(war);
        List<String> titleIds = conf.getTopRealmContent(groupType);
        if (titleIds.isEmpty()) {
            return;
        }
        String sql = "select server_id from " + SuperCycleWarRealm.EntryTableName + " where war_id=" + war.getId() + " order by total_score desc, server_id asc";
        List<Integer> rows = SuperCycleDbToolManager.instance.getReadDbTool().getJdbcTemplate().queryForList(sql, Integer.class);
        if (rows.isEmpty()) {
            return;
        }
        int rankIdx = 0;
        for (int serverId : rows) {
            rankIdx += 1;
            if (serverId != ConstantConfig.server_id) {
                continue;
            }
            for (long userId : this.getActiveUserIds()) {
                WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                if (user == null || !user.isLocalUser()) {
                    LoggerService.error("SuperCycleBatch RealmReward {} not exist", userId);
                    continue;
                }
                String title = conf.getTextById(rankIdx == 1 ? titleIds.get(0) : titleIds.get(2), user.getLanguage());
                String content = conf.getTextById(rankIdx == 1 ? titleIds.get(1) : titleIds.get(3), user.getLanguage());
                List<Reward> rewards = conf.getRewardRankList(SuperCycleGroup.getGroup(war), SuperCycleReward.Realm, rankIdx, null);
                String rewardKind = rewards.size() > 0 ? "rank_total_realm" : "anno_total_realm";
                if (!OpeningSettlementLedger.claimDelivery(OpeningSettlementLedger.ACT_SUPER_CYCLE, war.getId(), userId, rewardKind, rankIdx)) {
                    continue;
                }
                ActivityMail mail = new ActivityMail();
                mail.setReceiver(userId);
                mail.setUserId(userId);
                mail.setMailType(MailType.ActivityAnno);
                mail.setReward(RewardUtil.toList(rewards));
                mail.setActivityId(conf.getId());
                if (title != null) {
                    MailText titleText = new MailText();
                    titleText.setDefaultLan(user.getLanguage());
                    titleText.setText(user.getLanguage(), title);
                    titleText.setType(MailTextType.Title);
                    TextService.instance.create(titleText);
                    mail.setTitle(titleText.getId());
                }
                if (content != null) {
                    MailText contentText = new MailText();
                    contentText.setDefaultLan(user.getLanguage());
                    contentText.setText(user.getLanguage(), content);
                    contentText.setType(MailTextType.Content);
                    TextService.instance.create(contentText);
                    mail.setContent(contentText.getId());
                }
                if (rewards.size() > 0) {
                    MailService.instance.createRewardMail(mail);
                } else {
                    MailService.instance.createNewMail(mail);
                }
                LoggerService.debug("SuperCycleBatchOperationEvent.checkTopRealm. war={}, user={}, reward={}", war.getId(), userId, RewardUtil.to(rewards));
            }
        }
    }

    /**
     * 阶段排名奖励, 最强领主排名奖励
     */
    private List<Map> checkRankReward(SuperCycleActivityConf conf, SuperCycleWar war, SuperCycleWarRealm realm, SuperCycleType cycleType,
            SuperCycleReward rewardType) {
        SuperCycleGroup groupType = SuperCycleGroup.getGroup(war);
        int limitCnt = conf.getRewardConfLimit(groupType, rewardType, cycleType);
        String scoreName = cycleType == null ? "total_score" : cycleType.name();
        String sql = "select user_id, server_id, " + scoreName + " as score, user_name as un from " + SuperCycleWarUser.EntryTableName + " where war_id=" + war.getId() + " and " + scoreName
                + ">0 order by " + scoreName + " desc, user_id asc limit " + limitCnt;

        List<Map> rows = SuperCycleDbToolManager.instance.getReadDbTool().getList(sql, new Object[] {});
        int rankIdx = 1;

        for (Map row : rows) {
            long userId = ((Number) row.get("user_id")).longValue();
            int serverId = ((Number) row.get("server_id")).intValue();
            long score = Math.min(Integer.MAX_VALUE, ((Number) row.get("score")).longValue());
            if (serverId == realm.getServerId()) {
                WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                if (user == null || !user.isLocalUser()) {
                    LoggerService.error("SuperCycleBatch RankReward {} not exist", userId);
                } else {
                    String title = "";
                    String content = "";
                    if (cycleType != null) {
                        title = conf.getRankRewardMailTitle(groupType, user.getLanguage());
                        content = conf.getRankRewardMailContent(groupType, cycleType, user.getLanguage(), rankIdx);
                    } else {
                        title = conf.getTopTitle(groupType, user.getLanguage());
                        content = conf.getTotalRewardMailContent(groupType, user.getLanguage(), rankIdx);
                    }
                    String rewardKind = cycleType == null ? "rank_total_user" : ("rank_stage_" + cycleType.id());
                    if (OpeningSettlementLedger.claimDelivery(OpeningSettlementLedger.ACT_SUPER_CYCLE, war.getId(), user.getId(), rewardKind, rankIdx)) {
                        List<Reward> rewards = conf.getRewardRankList(groupType, rewardType, rankIdx, cycleType);
                        sendRankRewardMail(conf, user, cycleType, rankIdx, score, rewards, title, content);
                        if (cycleType == null && rewardType == SuperCycleReward.User && war.getCarnival1StartTime() > 0 && war.getCarnival1EndTime() > 0) {
                            UserAchieveService.instance.recordAch(user.getId(), GameEnums.AchieveCate.GodOfScWar, rankIdx, null, null);
                            UserAchieveService.instance.recordAch(user.getId(), GameEnums.AchieveCate.SilverGodOfScWar, rankIdx, null, null);
                        } else if (cycleType == null && rewardType == SuperCycleReward.User && war.getKillStartTime() > 0 && war.getKillEndTime() > 0) {
                            UserAchieveService.instance.recordAch(user.getId(), GameEnums.AchieveCate.GodOfSpWar, rankIdx, null, null);
                            UserAchieveService.instance.recordAch(user.getId(), GameEnums.AchieveCate.SilverGodOfSpWar, rankIdx, null, null);
                        }
                    }
                }
            }
            rankIdx += 1;
        }
        return rows;
    }

    private void sendRankRewardMail(SuperCycleActivityConf conf, final WorldUser user, SuperCycleType type, int rankIdx, long score, List<Reward> rewards,
            String title, String content) {
        ActivityMail mail = new ActivityMail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(MailType.ActivityAnno);

        if (type == null) { //只有总排名阶段才做称号的特殊处理
            final List<Reward> titleRewards = Lists.newArrayList();
            final List<Reward> noTitleRewards = Lists.newArrayList();
            for (Reward r : rewards) {
                if (GlobalType.isTitleSkin(r.getId())) {
                    titleRewards.add(r);
                } else {
                    noTitleRewards.add(r);
                }
            }

            rewards = noTitleRewards;
            if (titleRewards.size() > 0) {
                RequestContext.onAfterCommit(new Runnable() {
                    @Override
                    public void run() {
                        ScheduleEventManager.instance.exeuteEvent(new ScheduleEvent() {
                            @Override
                            public void exec() {
                                for (Reward r : titleRewards) {
                                    CityBuffService.instance.addTitleSkinBuff(AccountService.instance.getUserInfo(user.getId()), GlobalType.get(r.getId()),
                                            r.getLevel());
                                }
                            }
                        });
                    }
                });
            }
        }

        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(conf.getId());
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }
        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        mail.setValue1((int) score);
        mail.setValue1(rankIdx);
        mail.setValue4(type == null ? 19920316 : type.id());
        if (rewards.size() > 0) {
            MailService.instance.createRewardMail(mail);
        } else {
            MailService.instance.createNewMail(mail);
        }
        LoggerService.debug("SuperCycleBatchOperationEvent.sendRankRewardMail user={}, type={}, rankIndex={}, score={}, reward={} ", user.getId(),
                (type != null ? type.toString() : "null"), rankIdx, score, RewardUtil.to(rewards));
        
        int rewardPopularity = PopularityService.instance.getRewardsPopularityCount(rewards);
        if(rewardPopularity > 0) {
        	PopularityService.instance.log(user.getId(), user.getAllianceId(), PopularityLogType.user, PopularityLogSource.superCycle, rewardPopularity, rewardPopularity);
        }
    }

    public void checkNextMail(SuperCycleActivityConf conf, SuperCycleWar war, SuperCycleWarRealm realm, List<Map> topNameRows, SuperCycleType oldType, SuperCycleType newType) {
        List<String> topNames = Lists.newArrayList();
        for (Map row : topNameRows) {
            topNames.add(row.get("un").toString());
        }
        if (topNames.isEmpty()) {
            return;
        }
        SuperCycleGroup groupType = SuperCycleGroup.getGroup(war);
        for (long userId : getActiveUserIds()) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            if (user == null || !user.isLocalUser()) {
                continue;
            }
            String rewardKind = oldType == null ? "anno_next_total" : ("anno_next_" + oldType.id());
            if (!OpeningSettlementLedger.claimDelivery(OpeningSettlementLedger.ACT_SUPER_CYCLE, war.getId(), user.getId(), rewardKind, 0)) {
                continue;
            }
            String title = conf.getTopTitle(groupType, user.getLanguage());
            String content = "";
            List<String> contentParams = Lists.newArrayList();
            if (oldType == null) { // 最强领主排名 222
                content = conf.getTotalTop10Content(groupType, user.getLanguage());
                contentParams.add(topNames.get(0));
            } else {
                if (newType == null) { // 没有下一阶段219
                    content = conf.getStageTop10Content(groupType, user.getLanguage());
                    contentParams.add("" + getStageIdx(war, oldType));
                    contentParams.add(conf.getStageTitle(groupType, oldType, user.getLanguage()));
                } else { // 有下一阶段220
                    content = conf.getLastStageTop10Content(groupType, user.getLanguage());
                    contentParams.add("" + getStageIdx(war, oldType));
                    contentParams.add(conf.getStageTitle(groupType, oldType, user.getLanguage()));
                    contentParams.add("" + getStageIdx(war, newType));
                    contentParams.add(conf.getStageTitle(groupType, newType, user.getLanguage()));
                    contentParams.add("" + getStageIdx(war, oldType));
                    contentParams.add(conf.getStageTitle(groupType, oldType, user.getLanguage()));
                }
            }
            for (int i = 1; i <= 10; i++) {
                contentParams.add(topNames.size() >= i ? topNames.get(i - 1) : "");
            }
            content = MessageFormat.format(content, contentParams.toArray(new String[0]));

            ActivityMail mail = new ActivityMail();
            mail.setReceiver(user.getId());
            mail.setUserId(user.getId());
            mail.setMailType(MailType.ActivityAnno);
            mail.setActivityId(conf.getId());
            if (title != null) {
                MailText titleText = new MailText();
                titleText.setDefaultLan(user.getLanguage());
                titleText.setText(user.getLanguage(), title);
                titleText.setType(MailTextType.Title);
                TextService.instance.create(titleText);
                mail.setTitle(titleText.getId());
            }
            if (content != null) {
                MailText contentText = new MailText();
                contentText.setDefaultLan(user.getLanguage());
                contentText.setText(user.getLanguage(), content);
                contentText.setType(MailTextType.Content);
                TextService.instance.create(contentText);
                mail.setContent(contentText.getId());
            }
            MailService.instance.createNewMail(mail);
        }
    }

    private int getStageIdx(SuperCycleWar war, SuperCycleType type) {
        final Map<SuperCycleType, Long> map = Maps.newHashMap();
        if (war.getPowerStartTime() > 0) {
            map.put(SuperCycleType.power_score, war.getPowerStartTime());
        }
        if (war.getRecruitStartTime() > 0) {
            map.put(SuperCycleType.recruit_score, war.getRecruitStartTime());
        }
        if (war.getFarmStartTime() > 0) {
            map.put(SuperCycleType.farm_score, war.getFarmStartTime());
        }
        if (war.getNpcStartTime() > 0) {
            map.put(SuperCycleType.npc_score, war.getNpcStartTime());
        }
        if (war.getKillStartTime() > 0) {
            map.put(SuperCycleType.kill_score, war.getKillStartTime());
        }
        if (war.getCarnival1StartTime() > 0) {
            map.put(SuperCycleType.carnival1_score, war.getCarnival1StartTime());
        }
        List<SuperCycleType> list = Lists.newArrayList(map.keySet());
        Collections.sort(list, new Comparator<SuperCycleType>() {
            @Override
            public int compare(SuperCycleType arg0, SuperCycleType arg1) {
                return Long.compare(map.get(arg0), map.get(arg1));
            }
        });
        return list.indexOf(type) + 1;
    }

    private void checkSpaceWarTicket(SuperCycleWar cycleWar, SuperCycleWarRealm cycleRealm) {
        SpaceWar spaceWar = SpaceWarService.instance.getCurrentWar();
        if (spaceWar == null || !spaceWar.isFight()) {
            return;
        }
        if (cycleWar.getCurType() != SuperCycleType.kill_score || cycleRealm.isSpaceWarTicket()) {
            return;
        }
        List<Long> activeUserIds = this.getActiveUserIds();
        for (long userId : activeUserIds) {
            SuperCycleTicketService.instance.logSpaceWarTicket(userId, spaceWar.getId());
        }
        cycleRealm.setSpaceWarTicket(true);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
