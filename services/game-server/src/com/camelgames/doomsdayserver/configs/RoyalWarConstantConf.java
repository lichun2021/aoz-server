package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class RoyalWarConstantConf extends MessageBase {
    private List<Integer> fightTime;
    private Map<Integer, Integer> joinLv = Maps.newHashMap();
    private List<Integer> ticket;
    private int soldierMax;
    private int ticker;
    private int maxMarchTime; // 最大行军时间
    private int royalNoticeTime;
    private int royalCureTimePercent;
    private int airdropPickTime;
    private int bigBattleLimit;
    private int burnHp;
    private List<Double> killPointAtkRatio;
    private List<Double> killPointDefRatio;
    private long needScore;
    private int inspireSeniorCount;
    private int nuclearLimit;
    private int noticeTime;

    private int scoreBase;
    private float scoreRatio;
    private int superUserCost;
    private int superUserDuration;


	public void init(Map<String, Row> rowMap) {
        {
            String fightTimeStr = rowMap.get("fightTime").getCellByName("value").getString();
            if (ConstantConfig.taiqiCN) {
                fightTimeStr = rowMap.get("fightTimeTaiQi").getCellByName("value").getString(fightTimeStr);
            }
            fightTime = GameUtility.convertStringToList(fightTimeStr, Integer.class);
        }
        String[] joinLvArr = rowMap.get("joinLv").getString("value").split(",");
        for (int i = 0; i < joinLvArr.length; i += 2) {
            joinLv.put(Integer.valueOf(joinLvArr[i]), Integer.valueOf(joinLvArr[i + 1]));
        }
        ticket = GameUtility.convertStringToList(rowMap.get("ticket").getString("value"), Integer.class);
        soldierMax = rowMap.get("soldierMax").getInt("value", 2000000);
        ticker = rowMap.get("ticker").getInt("value", 10);
        maxMarchTime = rowMap.get("maxMarchTime").getInt("value", 180);
        royalNoticeTime = rowMap.get("royaleNoticeTime").getInt("value", 300);
        royalCureTimePercent = rowMap.get("royaleCureTimePercent").getInt("value", 1000);
        airdropPickTime = rowMap.get("airdropPickTime").getInt("value", 60);
        bigBattleLimit = rowMap.get("bigBattleLimit").getInt("value", 50000);
        burnHp = rowMap.get("BurnHp").getInt("value", 1000);
        killPointAtkRatio = GameUtility.convertStringToListByDelimiter(rowMap.get("KillPointAtkRatio").getString("value"), ";", Double.class);
        killPointDefRatio = GameUtility.convertStringToListByDelimiter(rowMap.get("KillPointDefRatio").getString("value"), ";", Double.class);
        needScore = rowMap.get("needscore").getInt("value", 3000);
        inspireSeniorCount = rowMap.get("strengthenTimes").getInt("value", 10);
        nuclearLimit = rowMap.get("nuclearLimit").getInt("value", 3);
        noticeTime = rowMap.get("NoticeTime").getInt("value", 300);
        scoreBase = rowMap.get("scorebase").getInt("value", 60000000);
        scoreRatio = rowMap.get("scoreratio").getFloat("value", 0.42f);
        String[] seekcost = rowMap.get("seekcost").getString("value").split(",");
        superUserCost = Integer.valueOf(seekcost[0]);
        superUserDuration = Integer.valueOf(seekcost[1]);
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

    @MessageField(name = "t")
    public List<Integer> getTicket() {
        return ticket;
    }

    @MessageField(name = "s_m")
    public int getSoldierMax() {
        return soldierMax;
    }

    public int getTicker() {
        return ticker;
    }

    @MessageField(name = "m_mt")
    public int getMaxMarchTime() {
        return maxMarchTime;
    }

    public int getRoyalNoticeTime() {
        return royalNoticeTime;
    }

    @MessageField(name = "rctp")
    public int getRoyalCureTimePercentClient() {
        return royalCureTimePercent;
    }

    public float getRoyalCureTimePercent() {
        return ((float) royalCureTimePercent) / ConstantConfig.base_percent_value;
    }

    public int getAirdropPickTime() {
        return airdropPickTime;
    }

    @MessageField(name = "big_b_l")
    public int getBigBattleLimit() {
        return bigBattleLimit;
    }

    public int getBurnHp() {
        return burnHp;
    }

    public List<Double> getKillPointAtkRatio() {
        return killPointAtkRatio;
    }

    public List<Double> getKillPointDefRatio() {
        return killPointDefRatio;
    }

    @MessageField(name = "ns")
    public long getNeedScore() {
        return needScore;
    }

    public int getInspireSeniorCount() {
        return inspireSeniorCount;
    }
    
    @MessageField(name = "nuc_li")
    public int getNuclearLimit() {
		return nuclearLimit;
	}

    public int getNoticeTime() {
        return noticeTime;
    }

    public int getScoreBase() {
        return scoreBase;
    }

    public float getScoreRatio() {
        return scoreRatio;
    }

    @MessageField(name = "su_c")
    public int getSuperUserCost() {
        return superUserCost;
    }

    @MessageField(name = "su_d")
    public int getSuperUserDuration() {
        return superUserDuration;
    }

    public int processScore(int score) {
        return (int) Math.floor(Math.min(Math.pow(scoreBase * 1.0d / Math.max(1, score), scoreRatio), 1) * score);
    }

    public static void main(String[] args) {
        List<Integer> scores = Lists.newArrayList(1, 1000000, 60000000, 61000000, 70000000, 80000000, 90000000,
                110000000, 130000000, 150000000, 170000000, 200000000);
        int base = 60000000;
        float ratio = 0.42f;
        for (int score : scores) {
            int s = (int) Math.floor(Math.min(Math.pow(base * 1.0d / Math.max(1, score), ratio), 1) * score);
            System.out.println(score + " " + s);
        }
    }
}
