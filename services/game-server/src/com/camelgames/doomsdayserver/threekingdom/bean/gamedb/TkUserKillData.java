package com.camelgames.doomsdayserver.threekingdom.bean.gamedb;

public class TkUserKillData {
    private static final long serialVersionUID = 1L;


    private long id;
    private String name;
    private int lang;
    private long  icon;
    private long  customIcon;
    private int serverId;
    private int kingdomMemberGidSimple;
    private int iconBox;
    private long allianceId;
    private String allianceFullName;
    private String allianceShortName;
    private int soldierNum;
    private int curSoldierNum;
    private String allianceFlag;

    private long commnRankScore;
    private int commonRankIndex;


    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getLang() {
        return lang;
    }

    public void setLang(int lang) {
        this.lang = lang;
    }

    public long getIcon() {
        return icon;
    }

    public void setIcon(long icon) {
        this.icon = icon;
    }

    public long getCustomIcon() {
        return customIcon;
    }

    public void setCustomIcon(long customIcon) {
        this.customIcon = customIcon;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getKingdomMemberGidSimple() {
        return kingdomMemberGidSimple;
    }

    public void setKingdomMemberGidSimple(int kingdomMemberGidSimple) {
        this.kingdomMemberGidSimple = kingdomMemberGidSimple;
    }

    public int getIconBox() {
        return iconBox;
    }

    public void setIconBox(int iconBox) {
        this.iconBox = iconBox;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public String getAllianceFullName() {
        return allianceFullName;
    }

    public void setAllianceFullName(String allianceFullName) {
        this.allianceFullName = allianceFullName;
    }

    public String getAllianceShortName() {
        return allianceShortName;
    }

    public void setAllianceShortName(String allianceShortName) {
        this.allianceShortName = allianceShortName;
    }

    public int getSoldierNum() {
        return soldierNum;
    }

    public void setSoldierNum(int soldierNum) {
        this.soldierNum = soldierNum;
    }

    public long getCommnRankScore() {
        return commnRankScore;
    }

    public void setCommnRankScore(long commnRankScore) {
        this.commnRankScore = commnRankScore;
    }

    public int getCommonRankIndex() {
        return commonRankIndex;
    }

    public void setCommonRankIndex(int commonRankIndex) {
        this.commonRankIndex = commonRankIndex;
    }

    public String getAllianceFlag() {
        return allianceFlag;
    }

    public void setAllianceFlag(String allianceFlag) {
        this.allianceFlag = allianceFlag;
    }

    public int getCurSoldierNum() {
        return curSoldierNum;
    }

    public void setCurSoldierNum(int curSoldierNum) {
        this.curSoldierNum = curSoldierNum;
    }
}

/*
userKillData.setId(((Number) resultItem.get("id")).longValue());
        userKillData.setName( (String) resultItem.get("name"));
        userKillData.setLang(((Number) resultItem.get("language")).intValue());
        userKillData.setIcon(((Number) resultItem.get("icon")).longValue());
        userKillData.setCustomIcon( ((Number) resultItem.get("customIcon")).longValue());
        userKillData.setServerId( ((Number) resultItem.get("server_id")).intValue());
        userKillData.setKingdomMemberGidSimple( ((Number) resultItem.get("kingdom_member_gid")).intValue());
        userKillData.setIconBox( ((Number) resultItem.get("icon_box")).intValue());


        userKillData.setAllianceId( ((Number) resultItem.get("alli_id")).longValue());
        userKillData.setAllianceFullName( (String) resultItem.get("alli_name"));
        userKillData.setAllianceShortName((String) resultItem.get("alli_short_name"));
        String flag = (String) resultItem.get("alli_flag");
        long customFlag = ((Number) resultItem.get("alli_cus_flag")).longValue();
        int customFlagEffect = ((Number) resultItem.get("alli_cus_flag_effect")).intValue();

        userKillData.setAllianceFlag(this.getAllianceCustomFlagStr(flag, customFlag, customFlagEffect));
        userKillData.setCommnRankScore(((Number) resultItem.get("score")).longValue());
        //userKillData.commonRankIndex = i+1;
        userKillData.setSoldierNum(WarriorConfManager.getInstance().getWarriorPopulation(oldSclMap));
*/
