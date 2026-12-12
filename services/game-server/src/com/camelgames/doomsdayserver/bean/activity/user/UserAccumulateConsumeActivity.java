package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.lang.StringUtils;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.tools.MathUtils;

@CacheAnnotation(prefix = "uaca")
public class UserAccumulateConsumeActivity extends UserActivityBasic {

    private static final long serialVersionUID = -3590333533689536184L;

    private Map<Integer, Long> mojoRewardMap = new TreeMap<Integer, Long>();
    private int totalMojo;

    public boolean hasGotReward(int mojo) {
        return mojoRewardMap.containsKey(mojo) && mojoRewardMap.get(mojo) > 0;
    }

    public void markReward(int mojo, long time) {
        mojoRewardMap.put(mojo, time);
    }

    public boolean canReward(int mojo) {
        return mojoRewardMap.containsKey(mojo) && mojoRewardMap.get(mojo) == 0;
    }

    public int computeCanRewardCount() {
        int c = 0;
        for (long t : mojoRewardMap.values()) {
            if (t == 0) {
                c++;
            }
        }
        return c;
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
        Map<Integer, Long> retMap = new TreeMap<Integer, Long>();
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
        return "user_accumulate_consume_act";
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
