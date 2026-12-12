package com.camelgames.doomsdayserver.bean.mail;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import com.alibaba.fastjson.annotation.JSONField;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class ReinforceUser implements Serializable {
    private static final long serialVersionUID = -6046335111944522785L;

    @JSONField(name = "uid")
    private long userId;
    @JSONField(name = "name")
    private String name;
    @JSONField(name = "cus_icon")
    private long customIcon;
    @JSONField(name = "sys_icon")
    private long systemIcon;
    @JSONField(name = "level")
    private int level;
    @JSONField(name = "solider")
    private Map<Integer, Integer> soliders = Maps.newHashMap();
    @JSONField(name = "p")
    private List<Integer> pet = Lists.newArrayList();
    @JSONField(name = "ps")
    private List<Integer> petSkills = Lists.newArrayList();
    @JSONField(name = "bb")
    private List<Integer> badgeBuffs = Lists.newArrayList();
    @JSONField(name = "pn")
    private String petName = "";
    @JSONField(name = "fd")
    private int fullData = 0;
    @JSONField(name = "cl")
    private int cityLevel = 0;

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getCustomIcon() {
        return customIcon;
    }

    public void setCustomIcon(long customIcon) {
        this.customIcon = customIcon;
    }

    public long getSystemIcon() {
        return systemIcon;
    }

    public void setSystemIcon(long systemIcon) {
        this.systemIcon = systemIcon;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public Map<Integer, Integer> getSoliders() {
        return soliders;
    }

    public void setSoliders(Map<Integer, Integer> soliders) {
        this.soliders = soliders;
    }

    public List<Integer> getPet() {
        return pet;
    }

    public List<Integer> getPetSkills() {
        return petSkills;
    }

    public List<Integer> getBadgeBuffs() {
        return badgeBuffs;
    }

    public void setPet(List<Integer> pet) {
        this.pet = pet;
    }

    public void setPetSkills(List<Integer> petSkills) {
        this.petSkills = petSkills;
    }

    public void setBadgeBuffs(List<Integer> badgeBuffs) {
        this.badgeBuffs = badgeBuffs;
    }

    public String getPetName() {
        return petName;
    }

    public void setPetName(String petName) {
        this.petName = petName;
    }

    public int getFullData() {
        return fullData;
    }

    public int getCityLevel() {
        return cityLevel;
    }

    public void setFullData(int fullData) {
        this.fullData = fullData;
    }

    public void setCityLevel(int cityLevel) {
        this.cityLevel = cityLevel;
    }

}
