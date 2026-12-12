package com.camelgames.doomsdayserver.schedule;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserAllianceBountyActivity;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceBounty;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceBountyMatch;
import com.camelgames.doomsdayserver.service.AllianceBountyActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyOrder;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class AllianceBountyActivityBatchRecordEvent extends ScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(1L); 
    private static ConcurrentSkipListMap<Long, AllianceBountyOrder> orderMap = new ConcurrentSkipListMap<>();
    
    public AllianceBountyActivityBatchRecordEvent() {
        super(0);
    }
    
    @Override
    public void exec() {
        List<Long> orderIdxs = Lists.newArrayList(orderMap.keySet());
        Map<Long, Map<Long, List<Long>>> processMap = new HashMap<>(); // <activityId, <allianceId, <bounty, updateTime>>>
        for (long orderId : orderIdxs) {
            AllianceBountyOrder order = orderMap.get(orderId);
            Map<Long, List<Long>> bountyMap = processMap.getOrDefault(order.getActivityId(), Maps.newHashMap()); // <allianceId, bounty>
            List<Long> record = bountyMap.getOrDefault(order.getAllianceId(), new ArrayList<Long>());
            if (record.isEmpty()) {
                record.add(order.getBounty());
                record.add(order.getUpdateTime());
            }
            else {
                record.set(0, record.get(0) + order.getBounty());
                record.set(1, Math.max(record.get(1), order.getUpdateTime()));
            }
            bountyMap.put(order.getAllianceId(), record);
            processMap.put(order.getActivityId(), bountyMap);
            orderMap.remove(orderId);
        }
        for (Entry<Long, Map<Long, List<Long>>> p : processMap.entrySet()) {
            long activityId = p.getKey();
            Map<Long, List<Long>> bountyMap = p.getValue();
            for (Entry<Long, List<Long>> b : bountyMap.entrySet()) {
                long allianceId = b.getKey();
                long bounty = b.getValue().get(0);
                long updateTime = b.getValue().get(1);
                CrossAllianceBounty info = AllianceBountyActivityService.instance.findCrossAllianceBounty(activityId, allianceId);
                if (info == null) {
                    info = new CrossAllianceBounty();
                    info.setActivityId(activityId);
                    info.setServerId(ConstantConfig.server_id);
                    info.setAllianceId(allianceId);
                    info.setBounty(bounty);
                    info.setLastUpdateTime(updateTime);
                    if (AllianceBountyActivityManager.instance.isStartActivity(activityId)) {
                        CrossAllianceBountyMatch match = AllianceBountyActivityService.instance.findCrossAllianceBountyMatch(allianceId, activityId); 
                        if (match != null) {
                            info.setMatchGroupId(match.getId());
                            info.setServerGroupId(match.getServerGroupId());
                            info.setPower(match.getPowerByAllianceId(allianceId));
                        }
                    }
                    AllianceBountyActivityService.instance.createCrossEntry(info);
                }
                else {
                    info.addBounty(bounty);
                    info.setLastUpdateTime(Math.max(info.getLastUpdateTime(), updateTime));
                    if (info.getMatchGroupId() == 0) {
                        if (AllianceBountyActivityManager.instance.isStartActivity(activityId)) {
                            CrossAllianceBountyMatch match = AllianceBountyActivityService.instance.findCrossAllianceBountyMatch(allianceId, activityId); 
                            if (match != null) {
                                info.setMatchGroupId(match.getId());
                                info.setServerGroupId(match.getServerGroupId());
                                info.setPower(match.getPowerByAllianceId(allianceId));
                            }
                        }
                    }
                    AllianceBountyActivityService.instance.updateCrossEntry(info);
                }       
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }
    
    public static void addOrder(long userId, long allianceId, long bounty) {
        if (Bootstrap.isStarted()) {
            LoggerService.debug("AllianceBountyActivityBatchRecordEvent userId {} alliance {} add bounty {}", userId, allianceId, bounty);
            
            List<AllianceBountyActivityConf> configs = AllianceBountyActivityManager.instance.getActiveConf();
            for (AllianceBountyActivityConf conf : configs) {
                UserAllianceBountyActivity entry = AllianceBountyActivityService.instance.findUserAllianceBountyActivity(userId, conf.getBase().getId());
                if (entry == null || entry.getAllianceId() != allianceId) continue;
                AllianceBountyOrder order = new AllianceBountyOrder(conf.getBase().getId(), allianceId, bounty, Time.nowLong());
                orderMap.put(orderIdx.incrementAndGet(), order);
            }
        }
    }
    
}
