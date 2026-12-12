package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.tools.MathUtils;

/**
 * 日冲新增的累积充值
 * 
 */
@CacheAnnotation(prefix = "ucapa")
public class UserContinueAccPayActivity extends UserActivityBasic {

    /**
     * 
     */
    private static final long serialVersionUID = -6574775319707807444L;
    private Map<Integer, Long> mojoRewardMap = new HashMap<Integer, Long>();
    private int totalMojo;

    public boolean hasGotReward(int rank) {
        return mojoRewardMap.containsKey(rank) && mojoRewardMap.get(rank) > 0;
    }
    
    public boolean canReward(int rank) {
        return mojoRewardMap.containsKey(rank) && mojoRewardMap.get(rank) == 0;
    }

    public void markReward(int rank,long time) {
        mojoRewardMap.put(rank, time);
    }
    

    public void addMojo(int mojo) {
        this.totalMojo = this.totalMojo + mojo;
    }

    public int getMojo() {
        return this.totalMojo;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.totalMojo = rs.getInt("total_mojo");
        this.mojoRewardMap = getMojoRewardMap(rs.getString("mojo_reward"));
    }

    private Map<Integer, Long> getMojoRewardMap(String string) {
        Map<Integer, Long> retMap = new HashMap<Integer, Long>();
        if (!StringUtils.isEmpty(string)) {
            String[] arr = string.split(",");
            for (int index = 0; index < arr.length; index += 2) {
                retMap.put(MathUtils.parseInt(arr[index]), MathUtils.parseLong(arr[index + 1]));
            }
        }
        return retMap;
    }
    

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "total_mojo", "mojo_reward" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { totalMojo, getMojoRewardStr() };
    }

    private String getMojoRewardStr() {
        List<String> list = new ArrayList<String>();
        for (Integer key : mojoRewardMap.keySet()) {
            list.add(key + "");
            list.add(mojoRewardMap.get(key) + "");
        }
        return StringUtils.join(list, ",");
    }
    

    @Override
    public String getEntryTableName() {
        return "user_continue_acc_payment_act";
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
