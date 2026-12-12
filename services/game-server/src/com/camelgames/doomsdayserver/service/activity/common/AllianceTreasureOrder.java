package com.camelgames.doomsdayserver.service.activity.common;

public class AllianceTreasureOrder {

    private long activityId;
    private long allianceId;
    private int addBoundMember;
    private int addMojoMember;
    private int addQuestOne;
    private int addQuestTwo;
    private long addBasicScore;
    private float addAmount;
    
    public AllianceTreasureOrder() {}
    
    public AllianceTreasureOrder (long activityId, long allianceId) {
        this.activityId = activityId;
        this.allianceId = allianceId;
    }
    
    public AllianceTreasureOrder(AllianceTreasureOrder obj) {
        this.activityId = obj.getActivityId();
        this.allianceId = obj.getAllianceId();
        this.addBoundMember = obj.getBoundMember();
        this.addMojoMember = obj.getMojoMember();
        this.addQuestOne = obj.getQuestOne();
        this.addQuestTwo = obj.getQuestTwo();
        this.addBasicScore = obj.getBasicScore();
        this.addAmount = obj.getAmount();
    }
    
    public long getActivityId() {
        return activityId;
    }
    
    public long getAllianceId() {
        return allianceId;
    }
    
    public int getBoundMember() {
        return addBoundMember;
    }
    
    public void setBoundMember(int m) {
        addBoundMember = m;
    }
    
    public int getMojoMember() {
        return addMojoMember;
    }
    
    public void setMojoMember(int m) {
        addMojoMember = m;
    }
    
    public int getQuestOne() {
        return addQuestOne;
    }
    
    public void setQuestOne(int q) {
        addQuestOne = q;
    }
    
    public int getQuestTwo() {
        return addQuestTwo;
    }
    
    public void setQuestTwo(int q) {
        addQuestTwo = q;
    }
    
    public long getBasicScore() {
        return addBasicScore;
    }
    
    public void setBasicScore(long s) {
        addBasicScore = s;
    }
    
    public float getAmount() {
        return addAmount;
    }
    
    public void setAmount(float a) {
        addAmount = a;
    }
    
    public void addBoundMember(int n) {
        this.addBoundMember += n;
    }
    
    public void addMojoMember(int n) {
        this.addMojoMember += n;
    }
    
    public void addQuestOne(int n) {
        this.addQuestOne += n;
    }
    
    public void addQuestTwo(int n) {
        this.addQuestTwo += n;
    }
    
    public void addBasicScore(long c) {
        this.addBasicScore += c;
    }
    
    public void addAmount(float a) {
        this.addAmount += a;
    }
}
