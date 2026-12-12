package com.camelgames.legendwarserver.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.legendwarserver.GameStorageManager;
import com.camelgames.legendwarserver.bean.LegendWarNodeCity;
import com.camelgames.legendwarserver.world.WorldLegendUser;
import com.camelgames.legendwarserver.world.WorldLegendUserManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPet;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPetSkill;
import com.google.common.collect.Lists;

public class LegendPetService {

    public static LegendPetService instance;

    protected GameStorageManager storageManager;

    public LegendPetService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public List<Integer> getPetBattleInfo(long userId) {
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(userId);
        return GameUtility.convertMapToIntList(city.getPetSkill());
    }

    public void petToBattle(long userId, long troopId) {
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(userId);
        city.setPetTroopId(troopId);
        LegendCityNodeService.instance.updateCity(city);
    }

    public void petBack(long userId, long troopId) {
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(userId);
        if (city != null && city.getPetTroopId() == troopId) {
            city.setPetTroopId(0);
            LegendCityNodeService.instance.updateCity(city);
        }
    }

    public boolean soldiersConstainsPet(Map<Integer, Integer> soldiers) {
        return false;
    }

    public String getSpyPetName(long userId) {
        WorldLegendUser worldUser = WorldLegendUserManager.getInstance().getUserRead(userId);
        return worldUser.getPetName();
    }

    public List<Integer> getSpyPetList(long userId) {
        List<Integer> ret = Lists.newArrayList();
        WorldLegendUser worldUser = WorldLegendUserManager.getInstance().getUserRead(userId);
        if (worldUser.getPetGid() > 0) {
            ret.add(worldUser.getPetGid());
            ret.add(worldUser.getPetAdvanceLevel());
        }
        return ret;
    }

    public ViewPet createPetView(long userId) {
        WorldLegendUser worldUser = WorldLegendUserManager.getInstance().getUserRead(userId);
        if (worldUser.getPetGid() > 0) {
            ViewPet view = new ViewPet();
            view.gid = worldUser.getPetGid();
            view.advanceLevel = worldUser.getPetAdvanceLevel();
            view.name = worldUser.getPetName();
        }
        return null;
    }

    public List<ViewPetSkill> createPetSkillView(long userId) {
        WorldLegendUser worldUser = WorldLegendUserManager.getInstance().getUserRead(userId);
        List<ViewPetSkill> skills = new ArrayList<ViewPetSkill>();
        int idx = 0;
        for (Entry<Integer, Integer> ent : worldUser.getPetSkill().entrySet()) {
            ViewPetSkill view = new ViewPetSkill();
            view.id = ++idx;
            view.gid = ent.getKey();
            view.level = ent.getValue();
            skills.add(view);
        }
        return skills;
    }

    public List<Integer> getSpyPetSkillList(long userId) {
        List<Integer> ret = Lists.newArrayList();
        List<ViewPetSkill> skills = this.createPetSkillView(userId);
        for (ViewPetSkill skill : skills) {
            ret.add(skill.gid);
            ret.add(skill.level);
        }
        return ret;
    }

}
