package com.camelgames.crosslabaserver.world;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.crosslabaserver.service.CrossLabaService;
import com.camelgames.crosslabaserver.service.LoggerService;
import com.camelgames.doomsdayserver.bean.activity.common.CrossLabaActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.CrossLabaActivityConf.CrossLabaGroupConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaActInfo;
import com.google.common.collect.Maps;

public class WorldLabaActManager extends WorldLabaEntityProcessor<WorldLabaAct> {

    public int[][] rewardCountMap = new int[][] { { 1, 3 }, { 2, 4 }, { 5, 5 } };

    private ConcurrentHashMap<Long, ReentrantLock> lockMap = new ConcurrentHashMap<Long, ReentrantLock>();
    private ConcurrentHashMap<Long, WorldLabaAct> actMap = new ConcurrentHashMap<Long, WorldLabaAct>();
    private ConcurrentHashMap<Long, CrossLabaActivityConf> confMap = new ConcurrentHashMap<Long, CrossLabaActivityConf>();
    private ConcurrentHashMap<Long, Map<Long, Random>> randomMap = new ConcurrentHashMap<Long, Map<Long, Random>>();
    private ConcurrentHashMap<Long, Map<Long, Integer>> gemAwardCountMap = new ConcurrentHashMap<Long, Map<Long, Integer>>();

    private WorldLabaAct getLabaAct(long id, boolean readOnly) {
        WorldLabaAct act = WorldLabaEntityManager.instance.getEntity(WorldLabaAct.class, id, WorldLabaEntity.NoWar);
        if (act == null) {
            return null;
        }
        return act.begin(readOnly);
    }

    public WorldLabaAct getActRead(long id) {
        return getLabaAct(id, true);
    }

    public WorldLabaAct getActWrite(long id) {
        return getLabaAct(id, false);
    }

    public WorldLabaAct loadAct(long id) {
        WorldLabaAct act = null;
        try {
            act = new WorldLabaAct(id);
            act.create();
            fillData(act);
        } catch (Exception e) {
            LoggerService.error("load act " + id + " error ", e);
        }
        return act;
    }

    private void fillData(WorldLabaAct act) {

    }

    @Override
    protected WorldLabaAct get(long id) {
        WorldLabaAct act = this.actMap.get(id);
        if (act == null) {
            synchronized (this) {
                act = this.loadAct(id);
            }
        }
        return act;
    }

    @Override
    protected void add(WorldLabaAct t) {
        actMap.put(t.getId(), t);
    }

    @Override
    protected void update(WorldLabaAct t) {
        t.getSource().copyFrom(t);
    }

    @Override
    protected void delete(WorldLabaAct t) {
        actMap.remove(t.getId());
    }

    @Override
    protected long getWarId() {
        return WorldLabaEntity.NoWar;
    }

    public void refreshAct(long actId) {
        WorldLabaAct alliance = this.getActWrite(actId);
        fillData(alliance);
        alliance.update();
    }

    public static WorldLabaActManager getIntance() {
        return WorldLabaEntityManager.instance.getProcessor(WorldLabaAct.class, WorldLabaEntity.NoWar);
    }

    public ReentrantLock getActLock(long id) {
        ReentrantLock lock = this.lockMap.get(id);
        if (lock == null) {
            lock = new ReentrantLock(true);
            this.lockMap.put(id, lock);
        }
        return lock;
    }

    public void addConf(CrossLabaActivityConf conf) {
        this.confMap.put(conf.getId(), conf);

        for (CrossLabaGroupConf groupConf : conf.getGroupMap().values()) {
            if (groupConf.getBattleServerId() != ConstantConfig.server_id) {
                continue;
            }
            CrossLabaActInfo info = CrossLabaService.instance.findActInfo(conf.getId(), groupConf.getGroupId());
            if (info != null) {
                continue;
            }
            info = new CrossLabaActInfo();
            info.setActivityId(conf.getId());
            info.setMojo(conf.getInitMojo());
            info.setHistroyReward(0);
            info.setGroupId(groupConf.getGroupId());
            info.setServerIds(groupConf.getServerIds());
            info.setBattleServerId(groupConf.getBattleServerId());
            CrossLabaService.instance.createActInfo(info);
        }
    }

    public CrossLabaActivityConf getConf(long activityId) {
        return this.confMap.get(activityId);
    }

    public synchronized Random getRandom(long activityId, long groupId) {
        Map<Long, Random> temp = this.randomMap.get(activityId);
        if (temp == null) {
            temp = Maps.newConcurrentMap();
            this.randomMap.put(activityId, temp);
        }
        Random rdm = temp.get(groupId);
        if (rdm == null) {
            rdm = new Random();
            temp.put(groupId, rdm);
        }
        return rdm;
    }

    public synchronized int getGemAwardCount(long activityId, long groupId) {
        Map<Long, Integer> temp = this.gemAwardCountMap.get(activityId);
        if (temp == null) {
            temp = Maps.newConcurrentMap();
            this.gemAwardCountMap.put(activityId, temp);
        }
        return temp.containsKey(groupId) ? temp.get(groupId) : 0;
    }

    public synchronized void setGemAwardCount(long activityId, long groupId, int cnt) {
        Map<Long, Integer> temp = this.gemAwardCountMap.get(activityId);
        if (temp == null) {
            temp = Maps.newConcurrentMap();
            this.gemAwardCountMap.put(activityId, temp);
        }
        temp.put(groupId, cnt);
    }

}
