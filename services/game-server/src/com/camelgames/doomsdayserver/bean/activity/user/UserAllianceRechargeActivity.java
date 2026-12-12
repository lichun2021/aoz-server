package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "u_alliance_r_a")
public class UserAllianceRechargeActivity extends UserActivityBasic {

    /**
     * 
     */
    private static final long serialVersionUID = -83555802006672844L;
    private List<Integer> rewardLogs = Lists.newArrayList(); //

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.rewardLogs = GameUtility.splitAsIntegerList(rs.getString("reward_logs"), ",");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "reward_logs"};
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { StringUtils.join(rewardLogs, ",") };
    }

    @Override
    public String getEntryTableName() {
        return "user_alliance_recharge_activity";
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public void addRewardLogs(int id) {
        this.rewardLogs.add(id);
    }
    
    public int reward(int id){
        if(this.rewardLogs.contains(id)){
            return 1;
        }
        return 0;
    }
    
    public List<Integer> getRewardLogs() {
        return rewardLogs;
    }

    public void setRewardLogs(List<Integer> rewardLogs) {
        this.rewardLogs = rewardLogs;
    }
    
}
