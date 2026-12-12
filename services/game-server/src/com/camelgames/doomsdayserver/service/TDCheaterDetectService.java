package com.camelgames.doomsdayserver.service;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.TowerConf;
import com.camelgames.doomsdayserver.configs.TowerDefenceEndlessWaveConf;
import com.camelgames.doomsdayserver.configs.TowerDefenceLevelConf;
import com.camelgames.doomsdayserver.configs.TowerDefenceMonsterConf;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TDCheaterDetectService {
    public static TDCheaterDetectService instance;
    protected GameStorageManager storageManager;
    JdbcDBTool dbTool;
    private ConcurrentHashMap<Long, UserInfTDRecord> records = new ConcurrentHashMap<>();

    public TDCheaterDetectService() {
        instance = this;
        ScheduleEventManager.instance.submitatFixedRate(new ScheduleEvent() {

            @Override
            public void exec() {
                if (Bootstrap.isStarted()) {
                    reset();
                }
            }
        }, Time.Day, Time.Day);
    }

    public void reset() {
        records.clear();
        LoggerService.debug("TDCheaterDetectService clear all records!");
    }

    public boolean addInfTDRecordWithKillData(long userId, int wave, List<Integer> killData, List<Integer> monsterData) {
        if (!SystemConfigService.instance.isOpenTDCheaterDetect()) {
            return false;
        }
        UserInfTDRecord record = records.computeIfAbsent(userId, r -> new UserInfTDRecord());
        if (!record.bCheater()) {
            record.killCheck(wave, killData, monsterData);
            if (record.bCheater()) {
                logCheater(userId, wave, record);
            }
        }
        return record.bCheater();
    }

    public boolean addInfTDRecordWithTowerCheck(long userId, int wave, List<Map> towersCheck) {
        if (!SystemConfigService.instance.isOpenTDCheaterDetect()) {
            return false;
        }
        UserInfTDRecord record = records.computeIfAbsent(userId, r -> new UserInfTDRecord());
        if (!record.bCheater()) {
            record.towerCheck(wave, towersCheck);
            if (record.bCheater()) {
                logCheater(userId, wave, record);
            }
        }
        return record.bCheater();
    }

    public boolean addInfTDRecordWithMoney(long userId, int wave, int oldMoney, List<Integer> oldTower, List<Integer> itemData,
                                           List<Integer> bornItemData, int newMoney, List<Integer> newTower, List<Integer> killData) {
        if (!SystemConfigService.instance.isOpenTDCheaterDetect()) {
            return false;
        }
        UserInfTDRecord record = records.computeIfAbsent(userId, r -> new UserInfTDRecord());
        if (!record.bCheater()) {
            record.moneyCheck(wave, oldMoney, oldTower, itemData, bornItemData, newMoney, newTower, killData);
            if (record.bCheater()) {
                logCheater(userId, wave, record);
            }
        }
        return record.bCheater();
    }

    public boolean addInfTDRecordWithHP(long userId, int wave, List<Number> bornHP, List<Integer> monsterData) {
        if (!SystemConfigService.instance.isOpenTDCheaterDetect()) {
            return false;
        }
        UserInfTDRecord record = records.computeIfAbsent(userId, r -> new UserInfTDRecord());
        if (!record.bCheater()) {
            record.hpCheck(wave, bornHP, monsterData);
            if (record.bCheater()) {
                logCheater(userId, wave, record);
            }
        }
        return record.bCheater();
    }

    private void logCheater(long userId, int wave, UserInfTDRecord record) {
        try {
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            int cityLevel = user.getCityLevel();
            TDCheatType type = IdEnum.get(TDCheatType.class, record.cheatType);
            RewardLog log = new RewardLog(cityLevel, wave, 0, "发现无尽塔防作弊", type.toString(), record.getCheatMsg());
            log.setLogName("td_cheater_detect");
            RequestContext.addRewardLog(userId, log);
            LoggerService.debug("find td cheater! user={}, cityLevel={}, wave={}, cheatType={}, cheatMsg={}",
                    userId, cityLevel, wave, record.cheatType, record.getCheatMsg());
        } catch (Exception e) {
            LoggerService.error("log error", e);
        }
    }

    static enum TDCheatType implements GameEnum {
        TOWER_LEVEL(1), // 塔等级异常
        TOWER_ATTACK_DATA(2), // 塔的攻击数据异常
        KILL_MONSTER_COUNT_ERROR(3), // 击杀数错误
        MONEY_INVALID(4), // 非法剩余资源
        MONSTER_HP(5), // 丧尸血量异常
        ;

        int id;

        TDCheatType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    static class UserInfTDRecord {
        int cheatType;

        String msg;

        public boolean bCheater() {
            return cheatType > 0;
        }

        public String getCheatMsg() {
            return msg;
        }

        public void towerCheck(int wave, List<Map> towersCheck) {
            if (bCheater()) {
                return;
            }
            int maxLevel = 0;
            for (Map m : towersCheck) {
                int level = (int) m.get("level");
                int type = (int) m.get("type");
                maxLevel = Math.max(maxLevel, level);
                List<TowerConf> confs = ConfigManager.getInstance().getTowerConfMap().get(type);
                TowerConf conf = confs.get(ConfUtil.getDataLevel(level));
                int size = conf.getAttackData().size();
                List attackData = (List) m.get("attackData");
                List<Double> ad = Lists.newArrayList();
                for (int i = 0; i < size; i++) {
                    double cd = conf.getAttackData().get(i).doubleValue();
                    double d = ((Number) attackData.get(i)).doubleValue();
                    ad.add(d);
                    if (!bCheater() && Math.abs(cd - d) > 0.01f) {
                        cheatType = TDCheatType.TOWER_ATTACK_DATA.id();
                        msg = "Type:" + type + " AttackData:" + attackData.toString() + " ConfData:" + conf.getAttackData().toString();
                        break;
                    }
                }
                List damageBuff = (List) m.get("damageBuff");
                List<Double> db = Lists.newArrayList();
                for (Object d : damageBuff) {
                    db.add(((Number) d).doubleValue());
                }
            }
            if (!bCheater() && wave >= 8 && maxLevel <= 2) {
                cheatType = TDCheatType.TOWER_LEVEL.id();
                msg = "Wave:" + wave + " TowerMaxLeve:" + maxLevel;
            }
        }

        public void killCheck(int wave, List<Integer> killData, List<Integer> monsterData) {
            if (bCheater()) {
                return;
            }
            List<TowerDefenceEndlessWaveConf> waveConfs = ConfigManager.getInstance().getTowerDefenceEndlessWaveConfMap().get(wave);
            Map<Integer, Integer> maxMonsterCount = new HashMap<Integer, Integer>();
            for (int i = 0; i < monsterData.size(); ++i) {
                if (i >= waveConfs.size()) {//有时候配置会发生更改，导致原来保存的出问题
                    LoggerService.error("find invalid conf & data, maybe update! wave={}, monsterData={}", wave, JsonUtils.toString(monsterData));
                    break;
                }
                TowerDefenceEndlessWaveConf conf = waveConfs.get(i);
                List<Integer> list = conf.getMonsterInfo(monsterData.get(i)); //三元组， gid, count, entry
                for (int j = 0; j < list.size(); j += 3) {
                    int gid = list.get(j);
                    int count = list.get(j + 1);
                    GameUtility.addAnyValue(maxMonsterCount, gid, count);
                    TowerDefenceMonsterConf monsterConf = ConfigManager.getInstance().getTowerDefenceMonsterConfMap().get(gid);
                    List<Integer> deathCallData = monsterConf.getDeathCallData();
                    for (int k = 0; k < deathCallData.size(); k += 2) {
                        GameUtility.addAnyValue(maxMonsterCount, deathCallData.get(k), deathCallData.get(k + 1) * count);
                    }
                }
            }
            for (int i = 0; i < killData.size(); i += 2) {
                int gid = killData.get(i);
                int count = killData.get(i + 1);
                int maxCount = maxMonsterCount.getOrDefault(gid, 0);
                if (!bCheater() && count > maxCount) {
                    cheatType = TDCheatType.KILL_MONSTER_COUNT_ERROR.id();
                    msg = "Wave:" + wave + " Kill[" + gid + ":" + count + "] Conf[" + gid + ":" + maxCount + "]";
                    break;
                }
            }
        }

        public void moneyCheck(int wave, int oldMoney, List<Integer> oldTower, List<Integer> itemData, List<Integer> bornItemData,
                               int newMoney, List<Integer> newTower, List<Integer> killData) {
            if (bCheater()) {
                return;
            }
            if (newMoney < 0) {
                cheatType = TDCheatType.MONEY_INVALID.id();
                msg = "Wave:" + wave + " Money:" + newMoney;
                return;
            }
            int oldTowerMoney = TowerDefenceService.instance.computeTowerMoney(oldTower);
            int newTowerMoney = TowerDefenceService.instance.computeTowerMoney(newTower);
            int killMoney = TowerDefenceService.instance.computeKillDataMoney(itemData, bornItemData, killData);
            int tolerance = ConstantConfig.is_allow_test_api ? 10 : 100; //防止精度计算误差的容忍度

            if (oldTowerMoney + oldMoney + tolerance + killMoney < newMoney + newTowerMoney) {
                cheatType = TDCheatType.MONEY_INVALID.id();
                msg = "Wave:" + wave + " oldMoney(" + oldMoney + ")+killMoney(" + killMoney + ")<newMoney(" + newMoney + ")";
            }
        }

        public void hpCheck(int wave, List<Number> bornHP, List<Integer> monsterData) {
            if (bCheater()) {
                return;
            }
            List<TowerDefenceEndlessWaveConf> waveConfs = ConfigManager.getInstance().getTowerDefenceEndlessWaveConfMap().get(wave);
            TowerDefenceLevelConf levelConf = ConfigManager.getInstance().getTowerDefenceLevelConfMap().get(wave);
            float hpBuff = levelConf.getBloodAdd() + 1;

            Map<Integer, Long> monsterHps = Maps.newHashMap();

            for (int i = 0; i < monsterData.size(); ++i) {
                if (i >= waveConfs.size()) {//有时候配置会发生更改，导致原来保存的出问题
                    LoggerService.error("find invalid conf & data, maybe update! wave={}, monsterData={}", wave, JsonUtils.toString(monsterData));
                    return;
                }
                TowerDefenceEndlessWaveConf conf = waveConfs.get(i);
                List<Integer> list = conf.getMonsterInfo(monsterData.get(i)); //三元组， gid, count, entry
                float bloodAdd = conf.getBloodAdd();
                for (int j = 0; j < list.size(); j += 3) {
                    int gid = list.get(j);
                    int count = list.get(j + 1);
                    TowerDefenceMonsterConf monsterConf = ConfigManager.getInstance().getTowerDefenceMonsterConfMap().get(gid);
                    long configHP = Math.round(monsterConf.getHp() * (bloodAdd + hpBuff)) * count;
                    monsterHps.put(gid, monsterHps.getOrDefault(gid, 0l) + configHP);
                    List<Integer> deathCallData = monsterConf.getDeathCallData();
                    for (int k = 0; k < deathCallData.size(); k += 2) {
                        int dcGid = deathCallData.get(k);
                        int dcCount = deathCallData.get(k + 1) * count;
                        TowerDefenceMonsterConf dcMonsterConf = ConfigManager.getInstance().getTowerDefenceMonsterConfMap().get(dcGid);
                        long dcConfigHP = Math.round(dcMonsterConf.getHp() * (bloodAdd + hpBuff)) * dcCount;
                        monsterHps.put(dcGid, monsterHps.getOrDefault(dcGid, 0l) + dcConfigHP);
                    }
                }
            }

            for (int i = 0; i < bornHP.size(); i += 3) {
                int gid = bornHP.get(i).intValue();
                long totalHP = bornHP.get(i + 2).longValue();
                long configHP = monsterHps.getOrDefault(gid, 0l);
                if (Math.abs(totalHP - configHP) / (double) totalHP > 0.01) {
                    cheatType = TDCheatType.MONSTER_HP.id();
                    msg = "Wave:" + wave + " Gid:" + gid + " HP:" + totalHP + " ConfigHP:" + configHP;
                    break;
                }
            }
        }
    }
}
