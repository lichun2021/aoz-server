package com.camelgames.crosskingdomwarserver.giveflower;

import com.camelgames.crosskingdomwarserver.schedule.ScheduleEvent;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryGiveFlowerConf;
import com.camelgames.doomsdayserver.giveflower.centerdb.GiveFlowerRecord;
import com.camelgames.doomsdayserver.giveflower.centerdb.GiveFlowerUserScore;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

public class ProcessGiveFlowerRecordEvent extends ScheduleEvent {

    @Override
    public String getId() {
        return this.getClass().getName();
    }

    @Override
    public void exec() {
        List<FifthAnniversaryGiveFlowerConf> confs = GiveFlowerActivityManager.instance.getAllActs();
        for (FifthAnniversaryGiveFlowerConf conf : confs) {
            Map<Long, Integer> giveScore = Maps.newHashMap();
            Map<Long, Long> giveRefreshTime = Maps.newHashMap();
            Map<Long, Integer> receiveFreeScore = Maps.newHashMap();
            Map<Long, Integer> receiveScore = Maps.newHashMap();
            Map<Long, Long> receiveRefreshTime = Maps.newHashMap();
            Map<Long, Integer> group = Maps.newHashMap();
            int totalFreeScoreLimit = conf.getLoveScoreLimit();
            List<GiveFlowerRecord> giveFlowerRecords = GiveFlowerActivityService.instance.queryUnprocessedRecord(conf.getBase().getId());
            for (GiveFlowerRecord record : giveFlowerRecords) {
                if (giveScore.containsKey(record.getSender())) {
                    giveScore.put(record.getSender(), record.getGiveScore() + giveScore.get(record.getSender()));
                    giveRefreshTime.put(record.getSender(), Math.max(record.getSendTime(), giveRefreshTime.get(record.getSender())));
                } else {
                    giveScore.put(record.getSender(), record.getGiveScore());
                    giveRefreshTime.put(record.getSender(), record.getSendTime());
                }

                if (receiveScore.containsKey(record.getReceiver())) {
                    receiveScore.put(record.getReceiver(), record.getGiveScore() + receiveScore.get(record.getReceiver()));
                    receiveRefreshTime.put(record.getReceiver(), Math.max(record.getSendTime(), receiveRefreshTime.get(record.getReceiver())));
                } else {
                    receiveScore.put(record.getReceiver(), record.getGiveScore());
                    receiveRefreshTime.put(record.getReceiver(), record.getSendTime());
                }
                if (conf.isLoveEffectId(record.getEffectId())) {
                    if (receiveFreeScore.containsKey(record.getReceiver())) {
                        receiveFreeScore.put(record.getReceiver(), record.getGiveScore() + receiveFreeScore.get(record.getReceiver()));
                    } else {
                        receiveFreeScore.put(record.getReceiver(), record.getGiveScore());
                    }
                }
                group.put(record.getSender(), record.getGroupId());
                group.put(record.getReceiver(), record.getGroupId());
            }
            processRecord(conf.id(), group, giveScore, giveRefreshTime, receiveScore, receiveRefreshTime, receiveFreeScore, totalFreeScoreLimit);
            processRecordProcessedTag(giveFlowerRecords);
            LoggerService.debug("process give flower, actId: {}, count: {}", conf.id(), giveFlowerRecords.size());
        }
    }

    private void processRecord(long activityId, Map<Long, Integer> group, Map<Long, Integer> giveScore, Map<Long, Long> giveRefreshTime, Map<Long, Integer> reveiveScore,
                               Map<Long, Long> receiveRefreshTime, Map<Long, Integer> receiveFreeScore, int totalFreeScoreLimit) {
        for (Long sender : giveScore.keySet()) {
            GiveFlowerUserScore userScore = GiveFlowerActivityService.instance.getGiveFlowerUserScore(sender, activityId);
            if (userScore == null) {
                userScore = new GiveFlowerUserScore();
                userScore.setUserId(sender);
                userScore.setActivityId(activityId);
                userScore.setGroupId(group.getOrDefault(sender, -1));
                userScore.setGiveFlowerScore(giveScore.get(sender));
                userScore.setGiveFlowerRefreshTime(giveRefreshTime.get(sender));
                if (reveiveScore.containsKey(sender)) {
                    int addScore = reveiveScore.get(sender);
                    int addFreeScore = receiveFreeScore.getOrDefault(sender, 0);
                    if (userScore.getFreeScore() + addFreeScore <= totalFreeScoreLimit) {
                        userScore.setFlowerScore(addScore + userScore.getFlowerScore());
                        userScore.setFreeScore(addFreeScore + userScore.getFreeScore());
                        userScore.setFlowerRefreshTime(receiveRefreshTime.get(sender));
                    } else {
                        int extraScore = userScore.getFreeScore() + addFreeScore - totalFreeScoreLimit;
                        int realAddScore = addScore - extraScore;
                        userScore.setFlowerScore(realAddScore + userScore.getFlowerScore());
                        userScore.setFreeScore(totalFreeScoreLimit);
                        if (realAddScore > 0) {
                            userScore.setFlowerRefreshTime(receiveRefreshTime.get(sender));
                        }
                    }
                    reveiveScore.remove(sender);
                } else {
                    userScore.setFlowerScore(0);
                    userScore.setGiveFlowerRefreshTime(0L);
                }
                GiveFlowerActivityService.instance.createEntryObject(userScore);
            } else {
                userScore.setGiveFlowerScore(giveScore.get(sender) + userScore.getGiveFlowerScore());
                userScore.setGiveFlowerRefreshTime(giveRefreshTime.get(sender));
                if (reveiveScore.containsKey(sender)) {
                    int addScore = reveiveScore.get(sender);
                    int addFreeScore = receiveFreeScore.getOrDefault(sender, 0);
                    if (userScore.getFreeScore() + addFreeScore <= totalFreeScoreLimit) {
                        userScore.setFlowerScore(addScore + userScore.getFlowerScore());
                        userScore.setFreeScore(addFreeScore + userScore.getFreeScore());
                        userScore.setFlowerRefreshTime(receiveRefreshTime.get(sender));
                    } else {
                        int extraScore = userScore.getFreeScore() + addFreeScore - totalFreeScoreLimit;
                        int realAddScore = addScore - extraScore;
                        userScore.setFlowerScore(realAddScore + userScore.getFlowerScore());
                        userScore.setFreeScore(totalFreeScoreLimit);
                        if (realAddScore > 0) {
                            userScore.setFlowerRefreshTime(receiveRefreshTime.get(sender));
                        }
                    }
                    reveiveScore.remove(sender);
                }
                GiveFlowerActivityService.instance.updateEntryObject(userScore);
            }
        }
        for (Long receiver : reveiveScore.keySet()) {
            GiveFlowerUserScore userScore = GiveFlowerActivityService.instance.getGiveFlowerUserScore(receiver, activityId);
            if (userScore == null) {
                userScore = new GiveFlowerUserScore();
                userScore.setUserId(receiver);
                userScore.setActivityId(activityId);
                userScore.setGroupId(group.getOrDefault(receiver, -1));
                userScore.setGiveFlowerScore(0);
                userScore.setGiveFlowerRefreshTime(0L);
                int addScore = reveiveScore.get(receiver);
                int addFreeScore = receiveFreeScore.getOrDefault(receiver, 0);
                if (userScore.getFreeScore() + addFreeScore <= totalFreeScoreLimit) {
                    userScore.setFlowerScore(addScore + userScore.getFlowerScore());
                    userScore.setFreeScore(addFreeScore + userScore.getFreeScore());
                    userScore.setFlowerRefreshTime(receiveRefreshTime.get(receiver));
                } else {
                    int extraScore = userScore.getFreeScore() + addFreeScore - totalFreeScoreLimit;
                    int realAddScore = addScore - extraScore;
                    userScore.setFlowerScore(realAddScore + userScore.getFlowerScore());
                    userScore.setFreeScore(totalFreeScoreLimit);
                    if (realAddScore > 0) {
                        userScore.setFlowerRefreshTime(receiveRefreshTime.get(receiver));
                    }
                }
                GiveFlowerActivityService.instance.createEntryObject(userScore);
            } else {
                int addScore = reveiveScore.get(receiver);
                int addFreeScore = receiveFreeScore.getOrDefault(receiver, 0);
                if (userScore.getFreeScore() + addFreeScore <= totalFreeScoreLimit) {
                    userScore.setFlowerScore(addScore + userScore.getFlowerScore());
                    userScore.setFreeScore(addFreeScore + userScore.getFreeScore());
                    userScore.setFlowerRefreshTime(receiveRefreshTime.get(receiver));
                } else {
                    int extraScore = userScore.getFreeScore() + addFreeScore - totalFreeScoreLimit;
                    int realAddScore = addScore - extraScore;
                    userScore.setFlowerScore(realAddScore + userScore.getFlowerScore());
                    userScore.setFreeScore(totalFreeScoreLimit);
                    if (realAddScore > 0) {
                        userScore.setFlowerRefreshTime(receiveRefreshTime.get(receiver));
                    }
                }
                GiveFlowerActivityService.instance.updateEntryObject(userScore);
            }
        }
    }

    private void processRecordProcessedTag(List<GiveFlowerRecord> giveFlowerRecords) {
        for (GiveFlowerRecord giveFlowerRecord : giveFlowerRecords) {
            giveFlowerRecord.setProcessed(true);
            GiveFlowerActivityService.instance.updateEntryObject(giveFlowerRecord);
        }
    }
}
