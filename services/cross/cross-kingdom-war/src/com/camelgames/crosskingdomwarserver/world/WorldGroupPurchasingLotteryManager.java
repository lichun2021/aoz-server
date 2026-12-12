package com.camelgames.crosskingdomwarserver.world;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.crosskingdomwarserver.grouppurchasing.GroupPurchasingService;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.bean.activity.common.GroupPurchasingActivityConf;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingLottery;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingLotteryResult;
import com.google.common.collect.Maps;

public class WorldGroupPurchasingLotteryManager extends WorldEntityProcessor<WorldGroupPurchasingLottery> {

    public static WorldGroupPurchasingLotteryManager instance = null;
    private ConcurrentHashMap<Long, WorldGroupPurchasingLottery> lotteries = new ConcurrentHashMap<>();
    
    public WorldGroupPurchasingLotteryManager() {
        instance = this;
    }
    
    public WorldGroupPurchasingLottery loadLottery(long id) {
        WorldGroupPurchasingLottery worldLottery = null;
        try {
            long activityId = id / 1000;
            int groupId = (int) id % 1000;
            GroupPurchasingLottery lottery = GroupPurchasingService.instance.getLottery(activityId, groupId);
            if (lottery != null) {
                worldLottery = new WorldGroupPurchasingLottery(id);
                worldLottery.create();
                fillData(worldLottery);
            }
        } catch (Exception e) {
            LoggerService.debug("load lottery " + id + " error", e);
        }
        return worldLottery;
    }
    
    @Override
    protected WorldGroupPurchasingLottery get(long id) {
        WorldGroupPurchasingLottery worldLottery = this.lotteries.get(id);
        if (worldLottery == null) {
            worldLottery = loadLottery(id);
        }
        return worldLottery;
    }
    
    public void fillData(WorldGroupPurchasingLottery worldLottery) {
        LoggerService.debug("WorldGroupPurchasingLotteryManager fillData");
        long activityId = worldLottery.getActId();
        int groupId = worldLottery.getGroupId();
        LoggerService.debug("WorldGroupPurchasingLotteryManager activityId {} groupId {}", activityId, groupId);
        GroupPurchasingLottery lottery = GroupPurchasingService.instance.getLottery(activityId, groupId);
        LoggerService.debug("WorldGroupPurchasingLotteryManager fillData {}", lottery.toString());
        worldLottery.setPrizes(lottery.getPrize());
        GroupPurchasingActivityConf conf = GroupPurchasingService.instance.getConf(activityId);
        List<GroupPurchasingLotteryResult> results = GroupPurchasingService.instance.queryLotteryResult(activityId, groupId);
        Map<Integer, Integer> lotteryCountConf =  conf.getLotteryCount();
        Map<Integer, Integer> lotteryResultCount = Maps.newHashMap();
        for (GroupPurchasingLotteryResult result : results) {
            int resultCount = lotteryResultCount.getOrDefault(result.getLotteryType().id(), 0);
            lotteryResultCount.put(result.getLotteryType().id(), resultCount++);
        }
        Map<Integer, Integer> prizeLeftCounts = Maps.newHashMap();
        for (Entry<Integer, Integer> entry : lotteryCountConf.entrySet()) {
            prizeLeftCounts.put(entry.getKey(), entry.getValue() - lotteryResultCount.getOrDefault(entry.getKey(), 0));
        }
        worldLottery.setPrizeLeftCounts(prizeLeftCounts);
        worldLottery.setPrizeIndex(lottery.getPrizeIndex());
        worldLottery.setOpenLotteryCount(results.size());
        LoggerService.debug(" {} {} {}", worldLottery.getPrizeLeftCounts().toString(), worldLottery.getPrizeIndex().toString(), worldLottery.getOpenLotteryCount());
    }

    @Override
    protected void add(WorldGroupPurchasingLottery t) {
        lotteries.put(t.getId(), t);
    }

    @Override
    protected void update(WorldGroupPurchasingLottery t) {
        t.getSource().copyFrom(t);
    }

    @Override
    protected void delete(WorldGroupPurchasingLottery t) {
        lotteries.remove(t.getId());
    }
    
    public WorldGroupPurchasingLottery getLottery(long id, boolean readOnly) {
        WorldGroupPurchasingLottery lottery = WorldEntityManager.instance.getEntity(WorldGroupPurchasingLottery.class, id);
        if (lottery == null) {
            return null;
        }
        return lottery.begin(readOnly);
    }
    
    public WorldGroupPurchasingLottery getLotteryRead(long id) {
        return getLottery(id, true);
    }
    
    public WorldGroupPurchasingLottery getLotteryWrite(long id) {
        return getLottery(id, false);
    }
    
    public void refreshLottery(long id) {
        WorldGroupPurchasingLottery worldLottery = this.getLotteryWrite(id);
        fillData(worldLottery);
        worldLottery.update();
    }

}
