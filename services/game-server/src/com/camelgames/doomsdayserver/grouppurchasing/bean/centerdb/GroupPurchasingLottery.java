package com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums.GroupPurchasingLotteryType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "group_purchasing_lottery_")
public class GroupPurchasingLottery extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "group_purchasing_lottery";
    
    private long id;
    private long actId;
    private int groupId;
    private String firstPrize;
    private String secondPrize;
    private String thirdPrize;
    private List<Integer> firstPrizeIndex;
    private List<Integer> secondPrizeIndex;
    private List<Integer> thirdPrizeIndex;

    private transient Object[] oldColumnValue;
    
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.actId = rs.getLong("act_id");
        this.groupId = rs.getInt("group_id");
        this.firstPrize = rs.getString("first_prize");
        this.secondPrize = rs.getString("second_prize");
        this.thirdPrize = rs.getString("third_prize");
        this.firstPrizeIndex = GameUtility.convertStringToList(rs.getString("first_prize_index"), Integer.class);
        this.secondPrizeIndex = GameUtility.convertStringToList(rs.getString("second_prize_index"), Integer.class); 
        this.thirdPrizeIndex = GameUtility.convertStringToList(rs.getString("third_prize_index"), Integer.class);
    }
    
    @Override
    public String toString() {
        return id + "|" + actId + "|" + groupId + "|" + firstPrize + "|" + secondPrize + "|" + thirdPrize + "|" + firstPrizeIndex + "|" + secondPrizeIndex + "|" + thirdPrizeIndex;
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "act_id", "group_id", "first_prize", "second_prize", "third_prize", "first_prize_index", "second_prize_index", "third_prize_index" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, actId, groupId, firstPrize, secondPrize, thirdPrize, GameUtility.convertListToString(firstPrizeIndex), GameUtility.convertListToString(secondPrizeIndex), 
                GameUtility.convertListToString(thirdPrizeIndex) };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "act_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { actId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public String getFirstPrize() {
        return firstPrize;
    }

    public void setFirstPrize(String firstPrize) {
        this.firstPrize = firstPrize;
    }

    public String getSecondPrize() {
        return secondPrize;
    }

    public void setSecondPrize(String secondPrize) {
        this.secondPrize = secondPrize;
    }

    public String getThirdPrize() {
        return thirdPrize;
    }

    public void setThirdPrize(String thirdPrize) {
        this.thirdPrize = thirdPrize;
    }
    
    public List<Integer> getFirstPrizeIndex() {
        return firstPrizeIndex;
    }

    public void setFirstPrizeIndex(List<Integer> firstPrizeIndex) {
        this.firstPrizeIndex = firstPrizeIndex;
    }

    public List<Integer> getSecondPrizeIndex() {
        return secondPrizeIndex;
    }

    public void setSecondPrizeIndex(List<Integer> secondPrizeIndex) {
        this.secondPrizeIndex = secondPrizeIndex;
    }

    public List<Integer> getThirdPrizeIndex() {
        return thirdPrizeIndex;
    }

    public void setThirdPrizeIndex(List<Integer> thirdPrizeIndex) {
        this.thirdPrizeIndex = thirdPrizeIndex;
    }

    public Map<Integer, String> getPrize() {
        Map<Integer, String> prize = Maps.newHashMap();
        if (this.firstPrize != null) {
            prize.put(GroupPurchasingLotteryType.FirstPrize.id(), firstPrize);
        }
        if (this.secondPrize != null) {
            prize.put(GroupPurchasingLotteryType.SecondPrize.id(), secondPrize);
        }
        if (this.thirdPrize != null) {
            prize.put(GroupPurchasingLotteryType.ThirdPrize.id(), thirdPrize);
        }
        return prize;
    }
    
    public Map<Integer, List<Integer>> getPrizeIndex() {
        Map<Integer, List<Integer>> index = Maps.newHashMap();
        index.put(GroupPurchasingLotteryType.FirstPrize.id(), firstPrizeIndex);
        index.put(GroupPurchasingLotteryType.SecondPrize.id(), secondPrizeIndex);
        index.put(GroupPurchasingLotteryType.ThirdPrize.id(), thirdPrizeIndex);
        return index;
    }
    
}
