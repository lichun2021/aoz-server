package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserPowerAssess;
import com.camelgames.rpc.RPCErrorType;

public class UserPowerAssessService {
    
    public static UserPowerAssessService instance;
    protected GameStorageManager storageManager;
    
    public UserPowerAssessService() {
        instance = this;
    }
    
    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }
    
    public void create(UserPowerAssess upa) {
        storageManager.create(upa);
    }
    
    public void update(UserPowerAssess upa) {
        storageManager.update(upa);
    }
    
    public UserPowerAssess getOrCreateUserPowerAssess(long userId) {
        UserPowerAssess upa = storageManager.get(UserPowerAssess.class, userId);
        if (upa == null) {
            upa = new UserPowerAssess();
            upa.setUserId(userId);
            create(upa);
        }
        return upa;
    }
    
    public void updateAssessPower(UserPowerAssess upa, int power) {
        upa.setAssessPower(power);
    }
    
    public void updatePartPower(UserPowerAssess upa, List<String> partPower) {
        Assertion.isTrue(partPower != null, RPCErrorType.ErrorDataError, "partPower == null");
        Assertion.isTrue(partPower.size() % 2 == 0, RPCErrorType.ErrorDataError, "partPower size="+partPower.size());
        for (int i = 0; i < partPower.size(); i += 2) {
            String key = partPower.get(i);
            Integer val = Integer.valueOf(partPower.get(i+1));
            upa.setPartPower(key, val);
        }
    }
    
    public void updateBuildings(UserPowerAssess upa, List<Integer> buildingPower) {
        Assertion.isTrue(buildingPower != null, RPCErrorType.ErrorDataError, "buildingPower == null");
        Assertion.isTrue(buildingPower.size() % 3 == 0, RPCErrorType.ErrorDataError, "buildingPower size="+buildingPower.size());
        for (int i = 0; i < buildingPower.size(); i += 3) {
            Integer key = buildingPower.get(i);
            Integer level = buildingPower.get(i+1);
            Integer power = buildingPower.get(i+2);
            upa.setBuildingLevels(key, level);
            upa.setBuildingPowers(key, power);
        }
    }
    
    public void updateEquips(UserPowerAssess upa, List<Integer> equipPower) {
        Assertion.isTrue(equipPower != null, RPCErrorType.ErrorDataError, "equipPower == null");
        Assertion.isTrue(equipPower.size() % 3 == 0, RPCErrorType.ErrorDataError, "equipPower size="+equipPower.size());
        for (int i = 0; i < equipPower.size(); i += 3) {
            Integer key = equipPower.get(i);
            Integer level = equipPower.get(i+1);
            Integer power = equipPower.get(i+2);
            upa.setEquipLevels(key, level);
            upa.setEquipPowers(key, power);
        }
    }
    
    public void updateTitans(UserPowerAssess upa, List<Integer> titanPower) {
        Assertion.isTrue(titanPower != null, RPCErrorType.ErrorDataError, "titanPower == null");
        Assertion.isTrue(titanPower.size() % 3 == 0, RPCErrorType.ErrorDataError, "titanPower size="+titanPower.size());
        for (int i = 0; i < titanPower.size(); i += 3) {
            Integer key = titanPower.get(i);
            Integer level = titanPower.get(i+1);
            Integer power = titanPower.get(i+2);
            upa.setTitanLevels(key, level);
            upa.setTitanPowers(key, power);
        }
    }
    
    public void updateZombies(UserPowerAssess upa, List<Integer> zombiePower) {
        Assertion.isTrue(zombiePower != null, RPCErrorType.ErrorDataError, "zombiePower == null");
        Assertion.isTrue(zombiePower.size() % 3 == 0, RPCErrorType.ErrorDataError, "zombiePower size="+zombiePower.size());
        for (int i = 0; i < zombiePower.size(); i += 3) {
            Integer key = zombiePower.get(i);
            Integer level = zombiePower.get(i+1);
            Integer power = zombiePower.get(i+2);
            upa.setZombieLevels(key, level);
            upa.setZombiePowers(key, power);
        }
    }
    
    public void updateHeroes(UserPowerAssess upa, List<Integer> heroPower) {
        Assertion.isTrue(heroPower != null, RPCErrorType.ErrorDataError, "heroPower == null");
        Assertion.isTrue(heroPower.size() % 3 == 0, RPCErrorType.ErrorDataError, "heroPower size="+heroPower.size());
        for (int i = 0; i < heroPower.size(); i += 3) {
            Integer key = heroPower.get(i);
            Integer level = heroPower.get(i+1);
            Integer power = heroPower.get(i+2);
            upa.setHeroLevels(key, level);
            upa.setHeroPowers(key, power);
        }
    }

    public void updateFighters(UserPowerAssess upa, List<Integer> fighterPower) {
        Assertion.isTrue(fighterPower != null, RPCErrorType.ErrorDataError, "fighterPower == null");
        Assertion.isTrue(fighterPower.size() % 3 == 0, RPCErrorType.ErrorDataError, "heroPower size=" + fighterPower.size());
        for (int i = 0; i < fighterPower.size(); i += 3) {
            Integer key = fighterPower.get(i);
            Integer level = fighterPower.get(i+1);
            Integer power = fighterPower.get(i+2);
            upa.setFighterLevels(key, level);
            upa.setFighterPowers(key, power);
        }
    }
}
