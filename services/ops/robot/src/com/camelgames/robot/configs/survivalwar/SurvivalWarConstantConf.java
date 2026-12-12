package com.camelgames.robot.configs.survivalwar;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.robot.configs.Row;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class SurvivalWarConstantConf extends MessageBase {
    private List<Integer> fightTime;
    private List<Integer> matchCoefficient;//匹配分系数abcdefg
    private int juniorRound;//有陪玩的轮次
    private int matchInterval;//匹配区间
    private Map<Integer, Integer> joinLv = Maps.newHashMap();
    private int soldierMax;
    private int queue;//可用队列数（和局外的那个队列数无关）
    private List<Double> marchTime;//行军速度全局系数，算出的时间*该系数
    private int royalCureTimePercent;//战场内治疗伤兵系数（千分比）
    private int investigatePrice;//侦查价格黄金
    private int investigateTime;//侦查效果持续时间（秒）
    private List<Integer> alliBase = new ArrayList<>();
    private List<Integer> airdropTime = new ArrayList<>();
    private int survivalWarFightTime;
    private int joinRankRequirement = 4;
    private int lostRate;
    private int woundRate;
    private int appearTime;
    private int joinLimit;//联盟参与人数上限
    private int noticeTime;//战场开始后几分钟播报战场内跑马灯

    public void init(Map<String, Row> rowMap) {
        String fightTimeStr = rowMap.get("fightTime").getCellByName("value").getString();
        if (ConstantConfig.taiqiCN) {
            fightTimeStr = rowMap.get("fightTimeTaiQi").getCellByName("value").getString(fightTimeStr);
        }
        fightTime = GameUtility.convertStringToList(fightTimeStr, Integer.class);
        matchCoefficient = GameUtility.convertStringToList(rowMap.get("matchCoefficient").getCellByName("value").getString(), Integer.class);
        juniorRound = rowMap.get("juniorRound").getCellByName("value").getInt();
        matchInterval = rowMap.get("matchInterval").getCellByName("value").getInt();
        String[] joinLvArr = rowMap.get("joinLv").getString("value").split(",");
        for (int i = 0; i < joinLvArr.length; i += 2) {
            joinLv.put(Integer.valueOf(joinLvArr[i]), Integer.valueOf(joinLvArr[i + 1]));
        }
        soldierMax = rowMap.get("soldierMax").getInt("value", 2000000);
        queue = rowMap.get("queue").getCellByName("value").getInt();
        marchTime = GameUtility.convertStringToList(rowMap.get("marchTime").getCellByName("value").getString(), Double.class);
        royalCureTimePercent = rowMap.get("royaleCureTimePercent").getCellByName("value").getInt();
        investigatePrice = rowMap.get("investigatePrice").getCellByName("value").getInt();
        investigateTime = rowMap.get("investigateTime").getCellByName("value").getInt();
        alliBase = GameUtility.convertStringToList(rowMap.get("allibase").getCellByName("value").getString(), Integer.class);
        airdropTime = GameUtility.convertStringToList(rowMap.get("airdropTime").getCellByName("value").getString(), Integer.class);
        survivalWarFightTime = rowMap.get("survialWarFightTime").getCellByName("value").getInt(60);
        joinRankRequirement = rowMap.get("joinRankRequirement").getCellByName("value").getInt(4);
        lostRate = rowMap.get("lostRate").getCellByName("value").getInt(1000);
        woundRate = rowMap.get("woundRate").getCellByName("value").getInt(1000);
        appearTime = rowMap.get("appearTime").getCellByName("value").getInt();
        joinLimit = rowMap.get("joinlimit").getCellByName("value").getInt();
        noticeTime = rowMap.get("noticeTime").getCellByName("value").getInt();
    }

    public List<Integer> getFightTime() {
        return fightTime;
    }

    public Map<Integer, Integer> getJoinLv() {
        return joinLv;
    }

    public int getJoinCityLv() {
        long serverOpenTime = Time.startOfDay(ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second);
        long now = Time.startOfDay(Time.nowLong());
        int day = (int) ((now - serverOpenTime) / Time.Day);
        List<Integer> days = Lists.newArrayList(getJoinLv().keySet());
        days.sort(Comparator.naturalOrder());
        int serverDay = days.get(0);
        for (int i = 1; i < days.size(); i++) {
            int d = days.get(i);
            if (day < d) {
                break;
            }
            serverDay = d;
        }
        return joinLv.get(serverDay);
    }

    public List<Integer> getMatchCoefficient() {
        return matchCoefficient;
    }

    public int getJuniorRound() {
        return juniorRound;
    }

    public int getMatchInterval() {
        return matchInterval;
    }

    @MessageField(name = "queue")
    public int getQueue() {
        return queue;
    }

    @MessageField(name = "mar_ti")
    public List<Double> getMarchTime() {
        return marchTime;
    }

    @MessageField(name = "sw_c_time_per")
    public int getRoyalCureTimePercent() {
        return royalCureTimePercent;
    }

    @MessageField(name = "inv_price")
    public int getInvestigatePrice() {
        return investigatePrice;
    }

    @MessageField(name = "inv_time")
    public int getInvestigateTime() {
        return investigateTime;
    }

    @MessageField(name = "s_m")
    public int getSoldierMax() {
        return soldierMax;
    }

    @MessageField(name = "sw_fight_time_len")
    public int getSurvivalWarFightTime() {
        return survivalWarFightTime;
    }

    public List<Integer> getAlliBase() {
        return alliBase;
    }

    @MessageField(name = "air_dt")
    public List<Integer> getAirdropTime() {
        return airdropTime;
    }

    public int getJoinRankRequirement() {
        return joinRankRequirement;
    }

    public int getLostRate() {
        return lostRate;
    }

    public int getWoundRate() {
        return woundRate;
    }

    @MessageField(name = "app_t")
    public int getAppearTime() {
        return appearTime;
    }

    @MessageField(name = "j_lim", comments = "联盟参与人数上限")
    public int getJoinLimit() {
        return joinLimit;
    }

    public int getNoticeTime() {
        return noticeTime;
    }

    public void setNoticeTime(int noticeTime) {
        this.noticeTime = noticeTime;
    }

}
