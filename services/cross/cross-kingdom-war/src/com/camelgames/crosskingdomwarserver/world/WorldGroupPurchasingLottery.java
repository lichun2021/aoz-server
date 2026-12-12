package com.camelgames.crosskingdomwarserver.world;

import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

import com.google.common.collect.Maps;

public class WorldGroupPurchasingLottery extends WorldEntity {
    
    private Map<Integer, String> prizes = Maps.newHashMap();
    private Map<Integer, Integer> prizeLeftCounts = Maps.newHashMap();
    private Map<Integer, List<Integer>> prizeIndex = Maps.newHashMap();
    private int openLotteryCount; // 已刮奖人数
    
    public static final int LOTTERY_FAKE_TURN = 50;
    public static final int LOTTERY_FAKE_TURN_COUNT = 10;
    
    ReentrantLock lock = new ReentrantLock();
    
    public WorldGroupPurchasingLottery(long id) {
        this.id = id;
    }
    
    @Override
    protected WorldEntity copyTo() {
        WorldGroupPurchasingLottery obj = new WorldGroupPurchasingLottery(this.id);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        WorldGroupPurchasingLottery obj = (WorldGroupPurchasingLottery) entity;
        this.id = obj.id;
        this.prizes = obj.prizes;
        this.prizeLeftCounts = obj.prizeLeftCounts;
        this.prizeIndex = obj.prizeIndex;
        this.openLotteryCount = obj.openLotteryCount;
    }

    @Override
    protected ReentrantLock getLock() {
        synchronized (this) {
            return lock;
        }
    }

    public Map<Integer, String> getPrizes() {
        return prizes;
    }

    public void setPrizes(Map<Integer, String> prizes) {
        this.prizes = prizes;
    }

    public Map<Integer, Integer> getPrizeLeftCounts() {
        return prizeLeftCounts;
    }

    public void setPrizeLeftCounts(Map<Integer, Integer> prizeLeftCounts) {
        this.prizeLeftCounts = prizeLeftCounts;
    }

    public Map<Integer, List<Integer>> getPrizeIndex() {
        return prizeIndex;
    }

    public void setPrizeIndex(Map<Integer, List<Integer>> prizeIndex) {
        this.prizeIndex = prizeIndex;
    }

    public int getOpenLotteryCount() {
        return openLotteryCount;
    }

    public void setOpenLotteryCount(int openLotteryCount) {
        this.openLotteryCount = openLotteryCount;
    }
    
    public static long toId(long actId, int groupId) {
        return actId * 1000 + groupId;
    }
    
    public long getActId() {
        return id / 1000;
    }
    
    public int getGroupId() {
        return (int) id % 1000;
    }
    
}
