package com.camelgames.doomsdayserver.bean.activity.teamracing;

import java.io.Serializable;

/**
 * @ClassName TeamRacingMemberBeanOfGlobal
 * @BelongPackage com.camelgames.doomsdayserver.bean.activity.teamracing
 * @Description: 跨服的成员信息表
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/6/22
 * @Version V1.1.0
 */
public class TeamRacingMemberBeanOfGlobal implements Serializable {
    private static final long serialVersionUID = 8694400138439754812L;

    private long userId;
    private String name;
    private String alliName;
    private String allShortName;
    private int userRank;
    private int mLevel;
    private int color;
    private long maxScore;
    private long iconId;
    private long customIconId;
    private int iconBox;
    private int serverId;
    private int mvp;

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

    public String getAlliName() {
        return alliName;
    }

    public void setAlliName(String alliName) {
        this.alliName = alliName;
    }

    public String getAllShortName() {
        return allShortName;
    }

    public void setAllShortName(String allShortName) {
        this.allShortName = allShortName;
    }

    public int getmLevel() {
        return mLevel;
    }

    public void setmLevel(int mLevel) {
        this.mLevel = mLevel;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public long getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(long maxScore) {
        this.maxScore = maxScore;
    }

    public long getIconId() {
        return iconId;
    }

    public void setIconId(long iconId) {
        this.iconId = iconId;
    }

    public int getUserRank() {
        return userRank;
    }

    public void setUserRank(int userRank) {
        this.userRank = userRank;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getMvp() {
        return mvp;
    }

    public void setMvp(int mvp) {
        this.mvp = mvp;
    }

    public long getCustomIconId() {
        return customIconId;
    }

    public void setCustomIconId(long customIconId) {
        this.customIconId = customIconId;
    }

    public int getIconBox() {
        return iconBox;
    }

    public void setIconBox(int iconBox) {
        this.iconBox = iconBox;
    }
}
