package com.camelgames.slg.gmtools.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang.StringUtils;

import com.amazonaws.services.iot.model.ThingAttribute;
import com.camelgames.slg.gmtools.bean.Activity.ActivityInfo;
import com.camelgames.superkingserver.configs.Row;

public class GiftReport {
    private long LastTuesday;//上周二
    private long Monday;//本周一
    private List<String> effectiveDuration;
    private int gid;//礼包gid
    private int type;//活动类型（0普通活动，1循环活动）
    private int loopTime;//循环周期
    private int effectiveTime;//循环周期内第vaidTime小时开始
    private int duration;//循环活动每周期内持续时长
    private int activityId;//活动id
    private String gName;//礼包名称
    private String name;//活动的名称
    private long beginTime;//活动开始时间
    private String beginTimeString;//活动开始日期
    private long endTime;//活动结束时间
    private String endTimeString;//活动结束日期
    private String gChannel;//礼包渠道
    private double price;//商品门槛
    private int plies;//礼包层数
    private double totalPrice;//全套总价
    private long interval;//上架时长
    private double giftIncome;//礼包收入
    private double uGiftIncome;//非礼包项总收入
    private Set<Integer> serverIds;//活动关联的服务器
    private List<Integer>serverIdsList;//活动关联的服务器，内容与serverIds相同，多此一举的原因：Set集合在转json的时候有问题
    private double totalIncome;//期间内的总收入
    private int firstNum;//礼包第一层购买人数
    private int secondNum;//礼包第二层购买人数
    private int thirdNum;//礼包第三层购买人数
    private int fourthNum;//礼包第四层购买人数
    private int fifthNum;//礼包第五层购买人数
    private int sixthNum;//礼包第六层购买人数
    private int seventhNum;//礼包第七层购买人数
    private int eighthNum;//礼包第八层购买人数
    private int ninthNum;//礼包第九层购买人数
    private int activeNum;//累计活跃人数
    private int payNum;//累计付费人数
    
    private int packLevel;
    private int numOfRepurchase;//14日复购人数
    private double weeklyAverageFee;//购买此礼包人周平均付费
    private double halfMonthlyAverageFee;//购买此礼包人半月平均付费
    private double monthlyAverageFee;//购买此礼包人月平均付费
    
    public int getSecondNum() {
        return secondNum;
    }
    public void addSecondNum(int secondNum) {
        this.secondNum += secondNum;
    }
    public int getThirdNum() {
        return thirdNum;
    }
    public void addThirdNum(int thirdNum) {
        this.thirdNum += thirdNum;
    }
    public int getFourthNum() {
        return fourthNum;
    }
    public void addFourthNum(int fourthNum) {
        this.fourthNum += fourthNum;
    }
    public int getFifthNum() {
        return fifthNum;
    }
    public void addFifthNum(int fifthNum) {
        this.fifthNum += fifthNum;
    }
    public int getSixthNum() {
        return sixthNum;
    }
    public void addSixthNum(int sixthNum) {
        this.sixthNum += sixthNum;
    }
    public int getSeventhNum() {
        return seventhNum;
    }
    public void addSeventhNum(int seventhNum) {
        this.seventhNum += seventhNum;
    }
    public int getEighthNum() {
        return eighthNum;
    }
    public void addEighthNum(int eighthNum) {
        this.eighthNum += eighthNum;
    }
    public int getNinthNum() {
        return ninthNum;
    }
    public void addNinthNum(int ninthNum) {
        this.ninthNum += ninthNum;
    }
    public int getPackLevel() {
        return packLevel;
    }
    public void setPackLevel(int packLevel) {
        this.packLevel = packLevel;
    }
    public int getNumOfRepurchase() {
        return numOfRepurchase;
    }
    public void setNumOfRepurchase(int numOfRepurchase) {
        this.numOfRepurchase = numOfRepurchase;
    }
    public void addNumOfRepurchase(int numOfRepurchase) {
        this.numOfRepurchase += numOfRepurchase;
    }
    public double getWeeklyAverageFee() {
        return weeklyAverageFee;
    }
    public void setWeeklyAverageFee(double weeklyAverageFee) {
        this.weeklyAverageFee = weeklyAverageFee;
    }
    public void addWeeklyAverageFee(double weeklyAverageFee) {
        this.weeklyAverageFee += weeklyAverageFee;
    }
    
    public double getHalfMonthlyAverageFee() {
        return halfMonthlyAverageFee;
    }
    public void setHalfMonthlyAverageFee(double halfMonthlyAverageFee) {
        this.halfMonthlyAverageFee = halfMonthlyAverageFee;
    }
    public void addHalfMonthlyAverageFee(double halfMonthlyAverageFee) {
        this.halfMonthlyAverageFee += halfMonthlyAverageFee;
    }
    public double getMonthlyAverageFee() {
        return monthlyAverageFee;
    }
    public void setMonthlyAverageFee(double monthlyAverageFee) {
        this.monthlyAverageFee = monthlyAverageFee;
    }
    public void addMonthlyAverageFee(double monthlyAverageFee) {
        this.monthlyAverageFee += monthlyAverageFee;
    }
    
    
    public int getPayNum() {
        return payNum;
    }
    public void setPayNum(int payNum) {
        this.payNum = payNum;
    }
    public void addPayNum(int payNum){
        this.payNum+=payNum;
    }
    public int getActiveNum() {
        return activeNum;
    }
    public void setActiveNum(int activeNum) {
        this.activeNum = activeNum;
    }
    public void addActiveNum(int activeNum){
        this.activeNum+=activeNum;
    }
    public List<String> getEffectiveDuration() {
        return effectiveDuration;
    }
    public void setEffectiveDuration(List<String> effectiveDuration) {
        this.effectiveDuration = effectiveDuration;
    }
    public long getLastTuesday() {
        return LastTuesday;
    }
    public void setLastTuesday(long lastTuesday) {
        LastTuesday = lastTuesday;
    }
    public long getMonday() {
        return Monday;
    }
    public void setMonday(long monday) {
        Monday = monday;
    }
    public List<Integer> getServerIdsList() {
        if(serverIdsList==null&&this.serverIds!=null){
            this.serverIdsList=new ArrayList<Integer>(this.serverIds);
        }
        return this.serverIdsList;
    }
    public void setServerIdsList(List<Integer> serverIdsList) {
        if(this.serverIdsList==null){
            this.serverIdsList = serverIdsList;
        }
    }
    public int getGid() {
        return gid;
    }
    public void setGid(int gid) {
        this.gid = gid;
    }
    public int getActivityId() {
        return activityId;
    }
    public void setActivityId(int activityId) {
        this.activityId = activityId;
    }
    public String getgName() {
        return gName;
    }
    public void setgName(String gName) {
        this.gName =gName;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public long getBeginTime() {
        return beginTime;
    }
    public void setBeginTime(long beginTime) {
        this.beginTime = beginTime;
    }
    public long getEndTime() {
        return endTime;
    }
    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }
    public String getgChannel() {
        return gChannel;
    }
    public void setgChannel(String gChannel) {
        this.gChannel = gChannel;
    }
    public double getPrice() {
        return price;
    }
    public void setPrice(double price) {
        this.price = price;
    }
    public int getPlies() {
        return plies;
    }
    public void setPlies(int plies) {
        this.plies = plies;
    }
    public void addPlies(int plies) {
        this.plies = this.plies+plies;
    }
    public double getTotalPrice() {
        return totalPrice;
    }
    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }
    public void addTotalPrice(double totalPrice){
        this.totalPrice=this.totalPrice+totalPrice;
    }
    public long getInterval() {
        return interval;
    }
    public void addInterval(long interval) {
        this.interval += interval;
    }
    public double getGiftIncome() {
        return giftIncome;
    }
    public void setGiftIncome(double giftIncome) {
        this.giftIncome = giftIncome;
    }
    public void addGiftCome(double giftIncome){
        this.giftIncome+=giftIncome;
    }
    public double getuGiftIncome() {
        return uGiftIncome;
    }
    public void setuGiftIncome(double uGiftIncome) {
        this.uGiftIncome = uGiftIncome;
    }
    public void adduGiftIncome(double uGiftIncome){
        this.uGiftIncome += uGiftIncome;
    }
    public Set<Integer> getServerIds() {
        return serverIds;
    }
    public void setServerIds(Set<Integer> serverIds) {
        this.serverIds = serverIds;
    }
    public void addServerId(int serverId){
        if(this.serverIds!=null){
            this.serverIds.add(serverId);
        }
    }
    public double getTotalIncome() {
        return totalIncome;
    }
    public void setTotalIncome(double totalIncome) {
        this.totalIncome = totalIncome;
    }
    public void addTotalIncome(double totalIncome){
        this.totalIncome+=totalIncome;
    }
    public int getFirstNum() {
        return firstNum;
    }
    public void setFirstNum(int firstNum) {
        this.firstNum = firstNum;
    }
    public void addFirstNum(int firstNum){
        this.firstNum+=firstNum;
    }
    public int getType() {
        return type;
    }
    public void setType(int type) {
        this.type = type;
    }
    public int getLoopTime() {
        return loopTime;
    }
    public void setLoopTime(int loopTime) {
        this.loopTime = loopTime;
    }
    public int getDuration() {
        return duration;
    }
    public void setDuration(int duration) {
        this.duration = duration;
    }
    public String getBeginTimeString() {
        return beginTimeString;
    }
    public void setBeginTimeString(String beginTimeString) {
        this.beginTimeString = beginTimeString;
    }
    public String getEndTimeString() {
        return endTimeString;
    }
    public void setEndTimeString(String endTimeString) {
        this.endTimeString = endTimeString;
    }
    public int getEffectiveTime() {
        return effectiveTime;
    }
    public void setEffectiveTime(int effectiveTime) {
        this.effectiveTime = effectiveTime;
    }
    public void setRow(Row row){
        this.gid=Integer.valueOf(row.getCellByName("gid").getString());
        this.gChannel=row.getCellByName("channel").getString();
        this.price=Double.valueOf(row.getCellByName("price").getString());
        String gName=row.getCellByName("name").getString();
        this.gName=gName.contains("Lv")?gName.substring(0, gName.lastIndexOf("Lv")):gName;
        this.addTotalPrice(this.price);
    }
    
    public void setActivityInfo(ActivityInfo actInfo){
        this.activityId=actInfo.id;
        this.setBeginTime(actInfo.beginTime);
        this.setEndTime(actInfo.endTime);
        this.name=actInfo.name;
    }
    //合并
    public void merge(GiftReport report){
        if(this.gid!=report.gid){ 
            return;
        }
        if(this.activityId<=0&&report.activityId>0){
            this.activityId=report.activityId;
        }
        if(this.gName==null&&report.gName!=null){
            this.gName=report.gName;
        }
        if(this.name==null&&report.name!=null){
            this.name=report.name;
        }
        if(this.beginTime<=0&&report.beginTime>0){
            this.beginTime=report.beginTime;
        }
        if(this.endTime<=0&&report.endTime>0){
            this.endTime=report.endTime;
        }
        if(this.gChannel==null&&report.gChannel!=null){
            this.gChannel=report.gChannel;
        }
        if(this.price<=0&&report.price>0){
            this.price=report.price;
        }
        if(this.plies<=0&&report.plies>0){
            this.plies=report.plies;
        }
        if(this.totalPrice<=0&&report.totalPrice>0){
            this.totalPrice=report.totalPrice;
        }
        if(this.interval<=0&&report.interval>0){
            this.interval=report.interval;
        }
        if(this.giftIncome<=0&&report.giftIncome>0){
            this.giftIncome=report.giftIncome;
        }
        if(this.uGiftIncome<=0&&report.uGiftIncome>0){
            this.uGiftIncome=report.uGiftIncome;
        }
        report=null;
    }
    
    public Map toMap(){
        Map map=new HashMap();
        map.put("商品GID", this.getGid());
        map.put("名称", this.getName());
        map.put("上架时长", this.getInterval());
        map.put("渠道", this.getgChannel());
        map.put("商品门槛", this.getPrice());
        map.put("礼包层数", this.getPlies());
        map.put("全套总价", this.getTotalPrice());
        map.put("礼包收入", this.getGiftIncome());
        map.put("非礼包项总收入", this.getuGiftIncome());
        if(this.getTotalIncome()!=0){
            map.put("该礼包收入占覆盖期总收入比例", this.getGiftIncome()/this.getTotalIncome());
        }else{
            map.put("该礼包收入占覆盖期总收入比例", null);
        }
        if(this.getServerIds()!=null){
            map.put("服务器数量", this.getServerIds().size());
        }else{
            map.put("服务器数量", null);
        }
        map.put("排重购买人数", this.getFirstNum());
        map.put("覆盖人群", this.getActiveNum());
        if(this.activeNum>0){
            map.put("购买率", this.firstNum/(this.activeNum+0.0));
        }else{
            map.put("购买率", null); 
        }
        map.put("付费人数", this.getPayNum());
        map.put("两周重复购买人数" ,this.getNumOfRepurchase());
        map.put("购买此礼包人周平均付费", this.getWeeklyAverageFee());
        map.put("购买此礼包人半月平均付费", this.getHalfMonthlyAverageFee());
        map.put("购买此礼包人月平均付费", this.getMonthlyAverageFee());
        map.put("礼包第二层购买人数", this.getSecondNum());
        map.put("礼包第三层购买人数", this.getThirdNum());
        map.put("礼包第四层购买人数", this.getFourthNum());
        map.put("礼包第五层购买人数", this.getFifthNum());
        map.put("礼包第六层购买人数", this.getSixthNum());
        map.put("礼包第七层购买人数", this.getSeventhNum());
        map.put("礼包第八层购买人数", this.getEighthNum());
        map.put("礼包第九层购买人数", this.getNinthNum());
        if(this.firstNum>0){
            map.put("第2层转化率", this.secondNum/(this.firstNum+0.0));
        }else{
            map.put("第2层转化率", null);
        }
        if(this.secondNum>0){
            map.put("第3层转化率", this.thirdNum/(this.secondNum+0.0));
        }else{
            map.put("第3层转化率", null);
        }
        if(this.thirdNum>0){
            map.put("第4层转化率", this.fourthNum/(this.thirdNum+0.0)); 
        }else{
            map.put("第4层转化率", null);
        }
        if(this.fourthNum>0){
            map.put("第5层转化率", this.fifthNum/(this.fourthNum+0.0));       
        }else{
            map.put("第5层转化率", null);       
        }
        if(this.fifthNum>0){
            map.put("第6层转化率", this.sixthNum/(this.fifthNum+0.0));
        }else{
            map.put("第6层转化率", null); 
        }
        if(this.sixthNum>0){
            map.put("第7层转化率", this.seventhNum/(this.sixthNum+0.0));
        }else{
            map.put("第7层转化率", null);
        }
        if(this.seventhNum>0){
            map.put("第8层转化率", this.eighthNum/(this.seventhNum+0.0));
        }else{
            map.put("第8层转化率", null);
        }
        if(this.eighthNum>0){
            map.put("第9层转化率", this.ninthNum/(this.eighthNum+0.0));
        }else{
            map.put("第9层转化率", null);
        }
        if(this.serverIds!=null&&this.serverIds.size()>0){
            map.put("serverIds", StringUtils.join(this.serverIds, ","));
        }
        map.put("总收入", this.totalIncome);
        if(this.effectiveDuration!=null&&this.effectiveDuration.size()>0){
            map.put("有效区间", StringUtils.join(this.effectiveDuration, "|"));
        }
        return map;
    }
}
