package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.GameEnums.WarriorType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Army;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.SpaceWarHospital;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.ZombiePetHospital;
import com.camelgames.doomsdayserver.bean.activity.user.UserSlaughterCarnivalActivity;
import com.camelgames.doomsdayserver.bean.supercarnival.SuperCarnivalWarHospital;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalHospitalService;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class GuardianService {

    public static GuardianService instance = new GuardianService();

    public boolean buildGuardianTemple(UserInfo user) {
        Building guardian = CityService.instance.getBuilding(user, GlobalType.zombiePetBuilding.id());
        return guardian != null && guardian.getStatus() != BuildingStatus.construct;
    }

    public GuardianConvertResult convertGuardianXp(UserInfo user, Map<Integer, Integer> deadMap) {
        refreshGuardianXp(user);

        GuardianConvertResult result = new GuardianConvertResult();
        if (buildGuardianTemple(user)) {
            int convertXp = 0;
            float rate = GlobalConf.instance.getInitGuardianConvertRate() + CityService.instance.getUserEffectValue(user, TechEffectType.guardianConvertRate) / ConstantConfig.base_percent_value;
            for (Entry<Integer, Integer> ent : deadMap.entrySet()) {
                WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
                if (conf == null || conf.getWtype() == WarriorType.angel) {
                    continue;
                }
                if (GlobalConf.instance.getInitGuardianSolider().containsKey(conf.getLevel())) {
                    convertXp += ent.getValue() * GlobalConf.instance.getInitGuardianSolider().get(conf.getLevel()) * WarriorConfManager.getInstance().getWarriorPopulation(ent.getKey());
                }
            }

            if (convertXp == 0) {
                result.setConvertType(GuardianConvertResult.ConvertNormal);
            } else {
                convertXp = (int) (Math.ceil(convertXp * rate));
                int maxXp = GlobalConf.instance.getInitGuardianLimit() + CityService.instance.getUserEffectValue(user, TechEffectType.guardianLimit);
                int leftXp = maxXp - user.getGuardianXpConvert();
                int xp = Math.max(0, Math.min(leftXp, convertXp));
                if (xp > 0) {
                    user.setGuardianXpConvert(user.getGuardianXpConvert() + xp);
                    user.setGuardianXpTime(Time.nowInt());
                    AccountService.instance.update(user);
                    RewardService.getInstance().giveReward(user, GlobalType.guardianXp.id(), xp);
                }
                result.setConvertXp(xp);
                if (leftXp > xp) {
                    result.setConvertType(GuardianConvertResult.ConvertNormal);
                } else {
                    result.setConvertType(GuardianConvertResult.ConvertLimit);
                }
                LoggerService.debug("user " + user.getId() + "  convertXp :" + convertXp + "  todayMaxXp:" + maxXp + "  leftXp:" + leftXp + "  actuallyAddXp:" + xp);
            }
        } else {
            result.setConvertType(GuardianConvertResult.ConvertFailed);
        }
        return result;
    }

    public void processLogin(UserInfo user) {
        this.refreshGuardianXp(user);
        logAngleLimit(user);
    }

    public void refreshGuardianXp(UserInfo user) {
        if (!Time.isSameDay(Time.nowLong(), user.getGuardianXpTime() * Time.Second)) {
            user.setGuardianXpConvert(0);
            user.setGuardianXpTime(Time.nowInt());
            AccountService.instance.update(user);
        }
    }

    public static class GuardianConvertResult {

        public static final int ConvertFailed = 0;
        public static final int ConvertLimit = 1;
        public static final int ConvertNormal = 2;

        private int convertType;
        private int convertXp;

        public int getConvertType() {
            return convertType;
        }

        public int getConvertXp() {
            return convertXp;
        }

        public GuardianConvertResult setConvertType(int convertType) {
            this.convertType = convertType;
            return this;
        }

        public GuardianConvertResult setConvertXp(int convertXp) {
            this.convertXp = convertXp;
            return this;
        }

    }

    public int getAngleLeftNum(UserInfo user) {
        return Math.max(0, getAngleMaxNum(user) - getAngleCurNum(user));
    }

    private int getAngleMaxNum(UserInfo user) {
        int max = CityService.instance.getUserEffectValue(user, TechEffectType.angleLimit);
        return max;
    }

    public int getAngleCurNum(UserInfo user) {
        List<String> logs = Lists.newArrayList();
        int oldNum = 0;
        int current = 0;
        Army army = ArmyService.instance.getUserArmy(user.getId());
        List<TroopInfo> troops = TroopService.instance.getTroopInfoList(user.getId());
        for (TroopInfo troop : troops) {
            for (Entry<Integer, Integer> ent : troop.getSoldiers().entrySet()) {
                WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
                if (conf.getWtype() == WarriorType.angel) {
                    current += ent.getValue();
                }
            }
        }
        if (logs != null) {
            logs.add("troop=" + (current - oldNum));
            oldNum = current;
        }
        
        for (Entry<Integer, Integer> ent : army.getWoundedMap().entrySet()) {
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
            if (conf.getWtype() == WarriorType.angel) {
                current += ent.getValue();
            }
        }
        if (logs != null) {
            logs.add("wounded=" + (current - oldNum));
            oldNum = current;
        }
        
        for (Entry<Integer, Integer> ent : army.getSoldierMap().entrySet()) {
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
            if (conf.getWtype() == WarriorType.angel) {
                current += ent.getValue();
            }
        }
        if (logs != null) {
            logs.add("soldier=" + (current - oldNum));
            oldNum = current;
        }
        
        List<UserSlaughterCarnivalActivity> infos = SlaughterCarnivalActivityService.instance.findUserSlaughterList(user.getId());
        for (UserSlaughterCarnivalActivity info : infos) {
            for (Entry<Integer, Integer> ent : info.getWoundMap().entrySet()) {
                WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
                if (conf.getWtype() == WarriorType.angel) {
                    current += ent.getValue();
                }
            }
        }
        if (logs != null) {
            logs.add("SlaughterCarnival=" + (current - oldNum));
            oldNum = current;
        }
        // 时空医院伤兵
        SpaceWarHospital swHospital = SpaceWarService.instance.getSWHospital(user.getId());
        if (swHospital != null && swHospital.isValid()) {
            for (Entry<Integer, Integer> ent : swHospital.getDeadMap().entrySet()) {
                WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
                if (conf.getWtype() == WarriorType.angel) {
                    current += ent.getValue();
                }
            }
        }
        if (logs != null) {
            logs.add("SpaceWarHospital=" + (current - oldNum));
            oldNum = current;
        }
        // 正在招募或晋升的丧尸兵
        List<Building> buildings = CityService.instance.getBuildings(user.getId());
        for (Building building : buildings) {
            if (building.getGid() == GlobalType.zombiePetBuilding.id() || building.getGid() == GlobalType.cityDrillField.id()) {
                if (building.getTimeLeft() <= 0) {
                    continue;
                }
                Map<Integer, Integer> zombieMap = GameUtility.convertIntListToMap(building.getProductionData());
                for (Entry<Integer, Integer> zombie : zombieMap.entrySet()) {
                    WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(zombie.getKey());
                    if (conf.getWtype() == WarriorType.angel) {
                        current += zombie.getValue();
                    }
                }
            }
        }
        if (logs != null) {
            logs.add("recruit or upgrade=" + (current - oldNum));
            oldNum = current;
        }
        
        Map<Integer, Integer> undeadSoldierMap = UserUndeadSoldierService.instance.getUserUndeadSoldierMap(user.getId());
        for (Entry<Integer, Integer> undead : undeadSoldierMap.entrySet()) {
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(undead.getKey());
            if (conf.getWtype() == WarriorType.angel) {
                current += undead.getValue();
            }
        }
        if (logs != null) {
            logs.add("alliance undead=" + (current - oldNum));
            oldNum = current;
        }
        
        List<SuperCarnivalWarHospital> superCarnivalHospitals = SuperCarnivalHospitalService.instance.findHospitalList(user.getId());
        for (SuperCarnivalWarHospital superCarnivalWarHospital : superCarnivalHospitals) {
            Map<Integer, Integer> woundMap = superCarnivalWarHospital.getWoundMap();
            for (Entry<Integer, Integer> undead : woundMap.entrySet()) {
                WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(undead.getKey());
                if (conf.getWtype() == WarriorType.angel) {
                    current += undead.getValue();
                }
            }
        }
        if (logs != null) {
            logs.add("SuperCarnivalWarHospital=" + (current - oldNum));
            oldNum = current;
        }
        ZombiePetHospital zombiePetHospital = ZombiePetService.instance.getZombiePetHospital(user.getId());
        if(zombiePetHospital != null) {
        	Map<Integer, Integer> woundMap = zombiePetHospital.getWoundedMap();
            for (Entry<Integer, Integer> undead : woundMap.entrySet()) {
                WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(undead.getKey());
                if (conf.getWtype() == WarriorType.angel) {
                    current += undead.getValue();
                }
            }
        }
        if (logs != null) {
            logs.add("zombiePetHospital=" + (current - oldNum));
            oldNum = current;
        }
        LoggerService.debug("getAngleCurNum user {} count={}. {}", user.getId(), current, JsonUtils.toString(logs));
        return current;
    }

    public void logAngleLimit(UserInfo user) {
        try {
            int max = getAngleMaxNum(user);
            int cur = getAngleCurNum(user);
            if (max > 0 || cur > 0) {
                RewardLog log = new RewardLog(max, cur, 0);
                log.setLogName("login_angle_limit");
                RequestContext.addRewardLog(user.getId(), log);
            }
        } catch (Exception e) {
            LoggerService.error("add building timeleft log error");
        }
    }

}
