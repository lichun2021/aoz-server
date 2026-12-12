package com.camelgames.slg.gmtools.service.report.bean;

import java.util.HashMap;
import java.util.Map;

/**
 * 付费基础报告
 * */
public class PaymentBaseBean {
    private int serverId;
    private String openServerTime;
    private String queryDate;
    private double dayLen;//寿命
    private int totalAfDevCount;//累计新增
    private int afDevice;//活跃设备数
    private int afDevicePay;//付费设备登录
    private int uidCountPay;//登录付费uid
    private int totalNewUid;//累计新增uid
    private int uidCountLogin;//登录uid
    private int afDevPay;//付费设备数
    private int payUidCount;//付费人数
    private double totalPay;//累计付费量
    private double pay;//付费量
    private double payRate;//付费率
    private double arppu;//ARPPU
    private int payTimes;//付费笔数
    private double notJumpPay;//本服付费总量
    private double jumpPay;//跳服付费总量
    private double organicPay;//自然量付费量
    private double notOrganicPay;//买量付费量
    private int type1Pay;//付费量第一礼包
    private int type2Pay;//付费量第二礼包
    private int type3Pay;//付费量第三礼包
    private int type1Times;//付费人数第一礼包
    private int type2Times;//付费人数第二礼包
    private int type3Times;//付费人数第三礼包
    public int getServerId() {
        return serverId;
    }
    public void setServerId(int serverId) {
        this.serverId = serverId;
    }
    public String getOpenServerTime() {
        return openServerTime;
    }
    public void setOpenServerTime(String openServerTime) {
        this.openServerTime = openServerTime;
    }
    public String getQueryDate() {
        return queryDate;
    }
    public void setQueryDate(String queryDate) {
        this.queryDate = queryDate;
    }
    public double getDayLen() {
        return dayLen;
    }
    public void setDayLen(double dayLen) {
        this.dayLen = dayLen;
    }
    public int getTotalAfDevCount() {
        return totalAfDevCount;
    }
    public void setTotalAfDevCount(int totalAfDevCount) {
        this.totalAfDevCount = totalAfDevCount;
    }
    public int getAfDevice() {
        return afDevice;
    }
    public void setAfDevice(int afDevice) {
        this.afDevice = afDevice;
    }
    public int getAfDevicePay() {
        return afDevicePay;
    }
    public void setAfDevicePay(int afDevicePay) {
        this.afDevicePay = afDevicePay;
    }
    public int getUidCountPay() {
        return uidCountPay;
    }
    public void setUidCountPay(int uidCountPay) {
        this.uidCountPay = uidCountPay;
    }
    public int getTotalNewUid() {
        return totalNewUid;
    }
    public void setTotalNewUid(int totalNewUid) {
        this.totalNewUid = totalNewUid;
    }
    public int getUidCountLogin() {
        return uidCountLogin;
    }
    public void setUidCountLogin(int uidCountLogin) {
        this.uidCountLogin = uidCountLogin;
    }
    public int getAfDevPay() {
        return afDevPay;
    }
    public void setAfDevPay(int afDevPay) {
        this.afDevPay = afDevPay;
    }
    public int getPayUidCount() {
        return payUidCount;
    }
    public void setPayUidCount(int payUidCount) {
        this.payUidCount = payUidCount;
    }
    public double getTotalPay() {
        return totalPay;
    }
    public void setTotalPay(double totalPay) {
        this.totalPay = totalPay;
    }
    public double getPay() {
        return pay;
    }
    public void setPay(double pay) {
        this.pay = pay;
    }
    public double getPayRate() {
        return payRate;
    }
    public void setPayRate(double payRate) {
        this.payRate = payRate;
    }
    public double getArppu() {
        return arppu;
    }
    public void setArppu(double arppu) {
        this.arppu = arppu;
    }
    public int getPayTimes() {
        return payTimes;
    }
    public void setPayTimes(int payTimes) {
        this.payTimes = payTimes;
    }
    public double getNotJumpPay() {
        return notJumpPay;
    }
    public void setNotJumpPay(double notJumpPay) {
        this.notJumpPay = notJumpPay;
    }
    public double getJumpPay() {
        return jumpPay;
    }
    public void setJumpPay(double jumpPay) {
        this.jumpPay = jumpPay;
    }
    public double getOrganicPay() {
        return organicPay;
    }
    public void setOrganicPay(double organicPay) {
        this.organicPay = organicPay;
    }
    public double getNotOrganicPay() {
        return notOrganicPay;
    }
    public void setNotOrganicPay(double notOrganicPay) {
        this.notOrganicPay = notOrganicPay;
    }
    public int getType1Pay() {
        return type1Pay;
    }
    public void setType1Pay(int type1Pay) {
        this.type1Pay = type1Pay;
    }
    public int getType2Pay() {
        return type2Pay;
    }
    public void setType2Pay(int type2Pay) {
        this.type2Pay = type2Pay;
    }
    public int getType3Pay() {
        return type3Pay;
    }
    public void setType3Pay(int type3Pay) {
        this.type3Pay = type3Pay;
    }
    public int getType1Times() {
        return type1Times;
    }
    public void setType1Times(int type1Times) {
        this.type1Times = type1Times;
    }
    public int getType2Times() {
        return type2Times;
    }
    public void setType2Times(int type2Times) {
        this.type2Times = type2Times;
    }
    public int getType3Times() {
        return type3Times;
    }
    public void setType3Times(int type3Times) {
        this.type3Times = type3Times;
    }
    
    /**
     * 转换为map，以便于模板使用
     * */
    public Map<String,String>toMap(){
        Map<String,String> map=new HashMap<String,String>();
        map.put("serverId", Integer.toString(this.serverId));
        map.put("openServerTime", this.openServerTime);
        map.put("queryDate", this.queryDate);
        map.put("dayLen", Double.toString(this.dayLen));
        map.put("totalAfDevCount", Integer.toString(this.totalAfDevCount));
        map.put("afDevice", Integer.toString(this.afDevice));
        map.put("afDevicePay", Integer.toString(this.afDevicePay));
        map.put("uidCountPay", Integer.toString(this.uidCountPay));
        map.put("totalNewUid", Integer.toString(this.totalNewUid));
        map.put("uidCountLogin", Integer.toString(this.uidCountLogin));
        map.put("afDevPay", Integer.toString(this.afDevPay));
        map.put("payUidCount", Integer.toString(this.payUidCount));
        map.put("totalPay", Double.toString(this.totalPay));
        map.put("pay", Double.toString(this.pay));
        map.put("payRate", Double.toString(this.payRate));
        map.put("arppu", Double.toString(this.arppu));
        map.put("payTimes", Integer.toString(this.payTimes));
        map.put("notJumpPay", Double.toString(this.notJumpPay));
        map.put("jumpPay", Double.toString(this.jumpPay));
        map.put("organicPay", Double.toString(this.organicPay));
        map.put("notOrganicPay", Double.toString(this.notOrganicPay));
        map.put("type1Pay", Integer.toString(this.type1Pay));
        map.put("type2Pay", Integer.toString(this.type2Pay));
        map.put("type3Pay", Integer.toString(this.type3Pay));
        map.put("type1Times", Integer.toString(this.type1Times));
        map.put("type2Times", Integer.toString(this.type2Times));
        map.put("type3Times", Integer.toString(this.type3Times));
        return map;
    }
    
    public void toPaymentBaseBean(Map<String,String> data){
        
        
        
    }
    
    
}
