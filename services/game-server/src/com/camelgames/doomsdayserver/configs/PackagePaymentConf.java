package com.camelgames.doomsdayserver.configs;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.rewardpool.RewardAlliancePackageRandomPool;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class PackagePaymentConf extends PaymentConf {
    String name;
    int subIndex;
    String icon;
    int mojo;
    List<Reward> rewards;
    int discount;
    String textId;
    List<Reward> allianceRewards;
    String saleTextId;
    String mailIcon;
    String mainUIIcon;
    int popWeight;
    int rankType;
    Integer[] castleLevel;
    RewardAlliancePackageRandomPool allianceRandomRewards;
    Integer[] resourceLimit;// 粮食,木材存量,石头.铁矿
    boolean needIdleBuildQueue;
    Integer[] buildingLevel;// gid,level1,level2
    Integer[] lastBuy;// 是否充值，最后一次充值天数，累计充值金额
    Integer[] resourceUpLimit;// 粮食,木材存量,石头.铁矿 大于满足
    int powerLose;// 战力损失条件
    float[] buyMaxAmmountPackage;
    String packTextId;
    boolean intelligentPack = false;
    long activityId;
    Integer[] openServerLimit;
    int cycleActSubTaskId = 0;

    int showHot = 0;
    int weekofmonth = 0;
    int dayofweek = 0;
    int event = 0;
    Integer[] offset;

    String groupId = null;

    // 支付总额限制，[min,max]
    Integer[] totalPayCurrency = null;

    int oddShow = 0;
    
    // 开服时间
    Integer[] startServer = null;
    boolean free;
    List<Integer> titanQualities = null;
    List<Integer> fighterQualities = null;
    String packIcon;
    
    public PackagePaymentConf() {
        super();
    }

    public static class PackagePaymentConfGroup {
        long activityId;
        int startTime;
        int endTime;
        List<PackagePaymentConf> items;
        int gid;
        int[] loopValidTime;// 循环有效时间 【循环时长，每次有效时间】        

        public long getActivityId() {
            return activityId;
        }

        public long getStartTime() {
            return startTime;
        }

        public long getEndTime() {
            return endTime;
        }

        public List<PackagePaymentConf> getItems() {
            return items;
        }

        public int getGid() {
            return gid;
        }

        public boolean isValid() {
            int[] loopValidTimes = getLiveTimes();
            return (loopValidTimes[0] <= Time.nowInt() && loopValidTimes[1] > Time.nowInt());

        }

        public boolean isLoopGroup() {
            return this.loopValidTime != null;
        }

        public int[] getLiveTimes() {
            if (this.loopValidTime == null || Time.nowInt() < startTime || Time.nowInt() > endTime) {
                return new int[] { startTime, endTime };
            } else {
                int cTime = Time.nowInt();
                int loopStart = cTime - ((cTime - startTime) % loopValidTime[0]);
                return new int[] { loopStart + loopValidTime[1], loopStart + loopValidTime[2] };
            }
        }

        public int getLiveStartTime() {
            return getLiveTimes()[0];
        }

        public int getLiveEndTime() {
            return getLiveTimes()[1];
        }

        public String getItemName(int subIndex) {
            String ret = "";
            if (this.items != null) {
                for (PackagePaymentConf item : this.items) {
                    if (item.getSubIndex() == subIndex && !Strings.isNullOrEmpty(item.getName())) {
                        ret = item.getName();
                    }
                }
            }
            return ret;
        }

        public boolean hasFreeItem() {
            for (PackagePaymentConf conf : this.items) {
                if (conf.isFree()) {
                    return true;
                }
            }
            return false;
        }

    }

    public PackagePaymentConf(Row row, int index) {
        super(row, index);
        this.name = row.getCellByName("name").getString();
        this.subIndex = row.getCellByName("order").getInt();
        this.icon = row.getCellByName("icon").getString();
        this.mojo = row.getCellByName("mojo").getInt();
        this.rewards = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
        this.allianceRewards = ConfUtil.parseRewardStr(row.getCellByName("allianceRewards").getString());
        this.discount = row.getCellByName("discount").getInt();
        this.textId = row.getCellByName("text").getString();
        this.saleTextId = row.getCellByName("saletext").getString();
        this.mailIcon = row.getCellByName("iconmail").getString(null);
        this.popWeight = row.getCellByName("show").getInt(0);
        this.mainUIIcon = row.getCellByName("showicon").getString();
        this.rankType = row.getCellByName("rank_type").getInt(0);
        this.packIcon = row.getString("packIcon");
        {
            String titanQualityStr = row.getCellByName("titan_quality").getString(null);
            List<Integer> list = GameUtility.convertStringToList(titanQualityStr, Integer.class);
            if (list.size() > 0) {
                this.titanQualities = new ArrayList<>();
                for (int quality : list) {
                    this.titanQualities.add(ConfUtil.getDataLevel(quality));
                }
            }
        }
        {
            String fighterQualityStr = row.getCellByName("warplane_quality").getString(null);
            List<Integer> list = GameUtility.convertStringToList(fighterQualityStr, Integer.class);
            if (list.size() > 0) {
                this.fighterQualities = new ArrayList<>();
                for (int quality : list) {
                    this.fighterQualities.add(ConfUtil.getDataLevel(quality));
                }
            }
        }
        for (Reward rwd : allianceRewards) {
            Assertion.isFalse(GlobalType.isAllianceGiftItem(rwd.getId()), RPCErrorType.ErrorDataError, "payment conf %d alliance_rewards contains alliance gift item conf error", gid);
        }

        String randomReward = row.getCellByName("allianceRewardsPool").getString();
        String randomCount = row.getCellByName("PoolRandom").getString();
        if (!StringUtils.isEmpty(randomReward) && !StringUtils.isEmpty(randomCount)) {
            RewardAlliancePackageRandomPool pool = new RewardAlliancePackageRandomPool();
            pool.setRewardProbability(randomReward, randomCount.contains(",") ? randomCount.trim() : randomCount.trim() + ",10000");
            allianceRandomRewards = pool;
        }
        
        if (allianceRandomRewards != null && allianceRandomRewards.countProbs != null) {
            for (int[] countProbs : allianceRandomRewards.countProbs) {
                for (int j : countProbs) {
                    Assertion.isFalse(GlobalType.isAllianceGiftItem(j), RPCErrorType.ErrorDataError, "payment conf %d alliance_rewards contains alliance gift item conf error", gid);
                }
            }
        }
        String castleLevelStr = row.getCellByName("CastleLevel").getString();
        if (!StringUtils.isEmpty(castleLevelStr)) {
            this.castleLevel = GameUtility.splitAsIntegerArray(castleLevelStr, ",");
        }
        String resourceString = row.getCellByName("Resources").getString();

        if (!StringUtils.isEmpty(resourceString)) {
            Integer[] resourceArray = GameUtility.splitAsIntegerArray(resourceString.trim(), ",");
            if (resourceArray.length == 4) {
                this.resourceLimit = resourceArray;
            }
        }
        this.needIdleBuildQueue = row.getCellByName("Need_Queue").getInt(0) == 1;

        String buildingLevelString = row.getCellByName("Building_Level").getString();
        if (!StringUtils.isEmpty(buildingLevelString)) {
            Integer[] buildingLevelArray = GameUtility.splitAsIntegerArray(buildingLevelString.trim(), ",");
            if (buildingLevelArray.length == 3) {
                this.buildingLevel = buildingLevelArray;
            }
        }

        String lastBuyString = row.getCellByName("Last_Buy").getString();
        if (!StringUtils.isEmpty(lastBuyString)) {
            Integer[] lastBuyArray = GameUtility.splitAsIntegerArray(lastBuyString.trim(), ",");
            if (lastBuyArray.length == 3) {
                this.lastBuy = lastBuyArray;
            }
        }
        String resourceUpString = row.getCellByName("ResourcesUp").getString();

        if (!StringUtils.isEmpty(resourceUpString)) {
            Integer[] resourceArray = GameUtility.splitAsIntegerArray(resourceUpString.trim(), ",");
            if (resourceArray.length == 4) {
                this.resourceUpLimit = resourceArray;
            }
        }
        packTextId = row.getCellByName("PackText").getString();
        int intelligentP = row.getCellByName("Intelligent_Pack").getInt(0);
        this.intelligentPack = intelligentP == 1;
        this.powerLose = row.getCellByName("Battle_Loss").getInt(0);

        String buyMaxMojoPackageString = row.getCellByName("Max_value").getString();
        if (!StringUtils.isEmpty(buyMaxMojoPackageString)) {
            String[] buyMaxStrArray = buyMaxMojoPackageString.split(",");
            float[] buyMaxArray = new float[buyMaxStrArray.length];
            for (int i = 0; i < buyMaxStrArray.length; i++) {
                buyMaxArray[i] = Float.parseFloat(buyMaxStrArray[i]);
            }
            if (buyMaxArray.length == 2) {
                this.buyMaxAmmountPackage = buyMaxArray;
            }
        }
        String openServerStr = row.getCellByName("Open_server").getString();
        if (!StringUtils.isEmpty(openServerStr) && openServerStr.contains(",")) {
            String[] dt = openServerStr.split(",");
            openServerLimit = new Integer[] { Integer.parseInt(dt[0]), Integer.parseInt(dt[1]) };
        }
        this.cycleActSubTaskId = row.getCellByName("CycleTask").getInt(0);
        this.showHot = row.getCellByName("ShowHot").getInt(0);

        weekofmonth = row.getCellByName("Weekofmonth").getInt(0);
        dayofweek = row.getCellByName("Dayofweek").getInt(0);
        event = row.getCellByName("Event").getInt(0);
        String offsetStr = row.getCellByName("Offset").getString();
        if (!StringUtils.isEmpty(offsetStr) && openServerStr.contains(",")) {
            offset = GameUtility.splitAsIntegerArray(offsetStr, ",");
        }

        groupId = row.getCellByName("GroupId").getString();
        if (!StringUtils.isEmpty(groupId)) {
            groupId = groupId.trim();
        }

        String totalCurrencyStr = row.getCellByName("Total_currency").getString();
        if (!StringUtils.isEmpty(totalCurrencyStr) && totalCurrencyStr.contains(",")) {
            totalPayCurrency = GameUtility.splitAsIntegerArray(totalCurrencyStr, ",");
        }
        
        oddShow = row.getCellByName("Odd_show").getInt(0);
        
        String startServerStr = row.getCellByName("Start_server").getString();
        if (!StringUtils.isEmpty(startServerStr) && startServerStr.contains(",")) {
            startServer = GameUtility.splitAsIntegerArray(startServerStr, ",");
        }

        this.free = row.getCellByName("Free_collection").getInt(0) == 1;
    }

    public int getMojo() {
        return mojo;
    }

    public String getName() {
        return name;
    }

    public int getSubIndex() {
        return subIndex;
    }

    public String getIcon() {
        return icon;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public int getDiscount() {
        return discount;
    }

    public String getTextId() {
        return textId;
    }

    public String getSaleTextId() {
        return saleTextId;
    }

    public List<Reward> getAllianceRewards() {
        return allianceRewards;
    }

    public boolean isIntelligentPack() {
        return intelligentPack;
    }

    public List<Reward> getAllianceRandomRewards() {
        List<Reward> result = new ArrayList<Reward>();
        if (allianceRandomRewards != null) {
            result.addAll(allianceRandomRewards.getRandomReward());
        }
        return result;
    }

    public Integer[] getCastleLevel() {
        return castleLevel;
    }

    public boolean isCastlePackage() {
        return castleLevel != null && castleLevel.length == 2;
    }

    public Integer[] getResourceLimit() {
        return resourceLimit;
    }

    public boolean isNeedIdleBuildQueue() {
        return needIdleBuildQueue;
    }

    public Integer[] getBuildingLevel() {
        return buildingLevel;
    }

    public Integer[] getLastBuy() {
        return lastBuy;
    }

    public Integer[] getResourceUpLimit() {
        return resourceUpLimit;
    }

    public String getPackTextId() {
        return packTextId;
    }

    public long getActivityId() {
        return activityId;
    }

    public int getPowerLose() {
        return powerLose;
    }

    public float[] getBuyMaxAmmountPackage() {
        return buyMaxAmmountPackage;
    }

    public Integer[] getOpenServerLimit() {
        return openServerLimit;
    }
    
    public boolean isCyclePackage() {
        return this.cycleActSubTaskId > 0;
    }

    public int getCycleActSubTaskId() {
        return cycleActSubTaskId;
    }

    public int getWeekofmonth() {
        return weekofmonth;
    }

    public int getDayofweek() {
        return dayofweek;
    }

    public int getEvent() {
        return event;
    }

    public Integer[] getOffset() {
        return offset;
    }

    public String getGroupId() {
        return groupId;
    }

    public int getShowHot() {
        return showHot;
    }

    public Integer[] getTotalPayCurrency() {
        return totalPayCurrency;
    }

    public int getOddShow() {
        return oddShow;
    }
    
    public Integer[] getStartServer() {
        return startServer;
    }

    public boolean isFree() {
        return free;
    }

    public List<Integer> getTitanQualities() {
        return titanQualities;
    }

    public List<Integer> getFighterQualities() {
        return fighterQualities;
    }

    public String getPackIcon() {
        return packIcon;
    }
}
