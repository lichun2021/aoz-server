package com.camelgames.doomsdayserver.schedule;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.alliance.AllianceTreasureActivity;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceTreasureActivityConf;
import com.camelgames.doomsdayserver.configs.AllianceTreasureMilestoneRewardConf;
import com.camelgames.doomsdayserver.service.AllianceTreasureActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TickerNoticeService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceTreasureActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AllianceTreasureOrder;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuffService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

public class AllianceTreasureActivityRecordEvent extends ScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(1L); 
    private static ConcurrentSkipListMap<Long, AllianceTreasureOrder> orderMap = new ConcurrentSkipListMap<>();
    
    public AllianceTreasureActivityRecordEvent() {
        super(0);
    }
    
    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }
    
    @Override
    public void exec() {
        Map<Long, AllianceTreasureOrder> recordMap = new HashMap<>();
        AllianceTreasureActivityConf conf = AllianceTreasureActivityManager.instance.getCurrentActivityConf();
        if (conf == null || !conf.getBase().isValid()) {
            return;
        }
        List<Long> orderIds = Lists.newArrayList(orderMap.keySet());
        for (long orderId : orderIds) {
            AllianceTreasureOrder order = orderMap.get(orderId);
            if (order.getActivityId() != conf.getBase().getId()) {
                LoggerService.error("AllianceTreasureActivityRecordEvent current activityId {} processing activityId {}",
                        conf.getBase().getId(), order.getActivityId());
                orderMap.remove(orderId);
                return;
            }
            
            if (!recordMap.containsKey(order.getAllianceId())) {
                recordMap.put(order.getAllianceId(), new AllianceTreasureOrder(order));
            }
            else {
                AllianceTreasureOrder old = recordMap.get(order.getAllianceId());
                old.addBoundMember(order.getBoundMember());
                old.addMojoMember(order.getMojoMember());
                old.addQuestOne(order.getQuestOne());
                old.addQuestTwo(order.getQuestTwo());
                old.addBasicScore(order.getBasicScore());
                old.addAmount(order.getAmount());
            }
            orderMap.remove(orderId);
        }
        for (Entry<Long, AllianceTreasureOrder> entry : recordMap.entrySet()) {
            long allianceId = entry.getKey();
            AllianceTreasureOrder order = entry.getValue();
            AllianceTreasureActivity allianceEntry = AllianceTreasureActivityService.instance.findAllianceTreasureActivity(allianceId, order.getActivityId());
            if (allianceEntry == null) {
                allianceEntry = new AllianceTreasureActivity();
                allianceEntry.setAllianceId(allianceId);
                allianceEntry.setActivityId(order.getActivityId());
                allianceEntry.setCreateTime(Time.nowLong());
                int maxMembers = AllianceService.instance.getAllianceMemberMaxCount(allianceId);
                allianceEntry.setMaxMembers(maxMembers);
                WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
                allianceEntry.setBoundTotalMembers(alliance == null ? 0 : alliance.getMemberCount()); // 原有的联盟成员都默认绑定在本盟
                allianceEntry.setBoundMojoMembers(order.getMojoMember());
                long basicScore = order.getBasicScore();
                double bonus = AllianceTreasureActivityManager.instance.getAllianceScoreBonus(conf, allianceEntry.getBoundMojoMembers());
                long totalScore = Math.round(basicScore * (1 + bonus));
                allianceEntry.setBasicScore(basicScore);
                allianceEntry.setTotalScore(totalScore);
                allianceEntry.setTotalAmount(order.getAmount());
                allianceEntry.setQuestOne(order.getQuestOne());
                allianceEntry.setQuestTwo(order.getQuestTwo());
                int newLevel = conf.getMilestoneRewardsLevel(totalScore);
                if (newLevel > allianceEntry.getTreasureLevel()) {
                    openNewAllianceTreasureLevel(allianceEntry, conf, newLevel);
                }
                allianceEntry.setTreasureLevel(newLevel);
                AllianceTreasureActivityService.instance.getStorageManager().create(allianceEntry);
            }
            else {
                int maxMembers = AllianceService.instance.getAllianceMemberMaxCount(allianceId);
                allianceEntry.setMaxMembers(maxMembers);
                allianceEntry.setBoundTotalMembers(allianceEntry.getBoundTotalMembers() + order.getBoundMember());
                allianceEntry.setBoundMojoMembers(allianceEntry.getBoundMojoMembers() + order.getMojoMember());
                allianceEntry.setQuestOne(allianceEntry.getQuestOne() + order.getQuestOne());
                allianceEntry.setQuestTwo(allianceEntry.getQuestTwo() + order.getQuestTwo());     
                long basicScore = allianceEntry.getBasicScore() + order.getBasicScore();
                double bonus = AllianceTreasureActivityManager.instance.getAllianceScoreBonus(conf, allianceEntry.getBoundMojoMembers());
                long totalScore = Math.round(basicScore * (1 + bonus));
                allianceEntry.setBasicScore(basicScore);
                allianceEntry.setTotalScore(totalScore);
                int newLevel = conf.getMilestoneRewardsLevel(totalScore);
                if (newLevel > allianceEntry.getTreasureLevel()) {
                    openNewAllianceTreasureLevel(allianceEntry, conf, newLevel);
                }
                allianceEntry.setTreasureLevel(newLevel);
                AllianceTreasureActivityService.instance.getStorageManager().update(allianceEntry);
            }
        }
    }
    
    public static void openNewAllianceTreasureLevel(AllianceTreasureActivity allianceEntry, AllianceTreasureActivityConf conf, int newLevel) {
        AllianceTreasureActivityService service = AllianceTreasureActivityService.instance;
        List<AllianceTreasureMilestoneRewardConf> milestoneRewards = conf.getAllMilstoneRewards();
        service.openAllianceRewardForUsers(allianceEntry.getAllianceId(), allianceEntry.getActivityId(), newLevel);
        if (newLevel == milestoneRewards.size()) { // 最终大奖
            int hallGid = conf.getHallBoostGid();
            int flagGid = conf.getFlagBoostGid();
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceEntry.getAllianceId());
            Assertion.notNull(alliance, RPCErrorType.ErrorDataError, "allianceId="+allianceEntry.getAllianceId()+" does not exist");
            String allianceName = alliance.getName();
            String allianceShortName = alliance.getShortName();
            AllianceBuffService.instance.asyncAddAllianceBuff(allianceEntry.getAllianceId(), hallGid, 0);
            AllianceBuffService.instance.asyncAddAllianceBuff(allianceEntry.getAllianceId(), flagGid, 0);
            allianceEntry.setBuffRewardTime(Time.nowInt());
            AllianceTreasureActivityService.instance.getStorageManager().update(allianceEntry);
            Map<Long, GameLanguage> userMap = service.getAllianceUsersWithLanguage(allianceEntry.getAllianceId(),  allianceEntry.getActivityId());
            AllianceTreasureActivityManager.instance.sendTopRewardMailToAll(userMap, allianceEntry.getActivityId(), allianceName, allianceShortName);
            TickerNoticeService.instance.addAllianceTreasureTopRewardNotice(allianceEntry.getAllianceId());
        }
    }
    
    public static void addScore(long activityId, long allianceId, long addScore, float addAmount) {
        if (Bootstrap.isStarted()) {
            LoggerService.debug("AllianceTreasureActivityRecordEvent addScore activityId {} alliance {} addScore {} addAmount {}", 
                    activityId, allianceId, addScore, addAmount);
            
            AllianceTreasureOrder order = new AllianceTreasureOrder(activityId, allianceId);
            order.setQuestOne(0);
            order.setQuestTwo(0);
            order.setBoundMember(0);
            order.setMojoMember(0);
            order.setBasicScore(addScore);
            order.setAmount(addAmount);
            orderMap.put(orderIdx.incrementAndGet(), order);
        }
    }
    
    public static void addAllianceEntry(long activityId, long allianceId) {
        if (Bootstrap.isStarted()) {
            AllianceTreasureOrder order = new AllianceTreasureOrder(activityId, allianceId);
            order.setQuestOne(0);
            order.setQuestTwo(0);
            order.setBoundMember(0);
            order.setMojoMember(0);
            order.setBasicScore(0);
            order.setAmount(0);
            orderMap.put(orderIdx.incrementAndGet(), order);
        }
    }
    
    public static void addQuestOne(long activityId, long allianceId, int addQuestOne) {
        if (Bootstrap.isStarted()) {
            LoggerService.debug("AllianceTreasureActivityRecordEvent addQuestOne activityId {} alliance {} ", 
                    activityId, allianceId);
            
            AllianceTreasureOrder order = new AllianceTreasureOrder(activityId, allianceId);
            order.setQuestOne(addQuestOne);
            order.setQuestTwo(0);
            order.setBoundMember(0);
            order.setMojoMember(0);
            order.setBasicScore(0);
            order.setAmount(0);
            orderMap.put(orderIdx.incrementAndGet(), order);
        }
    }
    
    public static void addQuestTwo(long activityId, long allianceId, int addQuestTwo) {
        if (Bootstrap.isStarted()) {
            LoggerService.debug("AllianceTreasureActivityRecordEvent addQuestTwo activityId {} alliance {} ", 
                    activityId, allianceId);
            
            AllianceTreasureOrder order = new AllianceTreasureOrder(activityId, allianceId);
            order.setQuestOne(0);
            order.setQuestTwo(addQuestTwo);
            order.setBoundMember(0);
            order.setMojoMember(0);
            order.setBasicScore(0);
            order.setAmount(0);
            orderMap.put(orderIdx.incrementAndGet(), order);
        }
    }
    
    public static void addBoundTotalMember(long activityId, long allianceId, int addNumber) {
        if (Bootstrap.isStarted()) {
            LoggerService.debug("AllianceTreasureActivityRecordEvent addBoundTotalMember activityId {} alliance {} ", 
                    activityId, allianceId);
            
            AllianceTreasureOrder order = new AllianceTreasureOrder(activityId, allianceId);
            order.setQuestOne(0);
            order.setQuestTwo(0);
            order.setBoundMember(addNumber);
            order.setMojoMember(0);
            order.setBasicScore(0);
            order.setAmount(0);
            orderMap.put(orderIdx.incrementAndGet(), order);
        }
    }
    
    public static void addBoundMojoMember(long activityId, long allianceId, int addNumber) {
        if (Bootstrap.isStarted()) {
            LoggerService.debug("AllianceTreasureActivityRecordEvent addBoundMojoMember activityId {} alliance {} ", 
                    activityId, allianceId);
            
            AllianceTreasureOrder order = new AllianceTreasureOrder(activityId, allianceId);
            order.setQuestOne(0);
            order.setQuestTwo(0);
            order.setBoundMember(0);
            order.setMojoMember(addNumber);
            order.setBasicScore(0);
            order.setAmount(0);
            orderMap.put(orderIdx.incrementAndGet(), order);
        }
    }
}
