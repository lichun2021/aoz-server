package com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameEnums.ActCollectionRwdState;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.activity.user.UserActivityBasic;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "user_act_collection_")
public class UserActCollectionData extends UserActivityBasic {
    private static final long serialVersionUID = -7120254335691776906L;

    public static final String EntryTableName = "user_act_collection_data";

    /**
     * 子任务完成状态数据
     */
    private Map<Integer, Integer> subActData = Maps.newHashMap();

    /**
     * 最终大奖状态
     */
    private int finalRwdState;
    /**
     * 当前活动结束时间
     */
    private long endTime;

    private Map<Integer, Integer> subStartTimeMap = Maps.newHashMap();
    private Map<Integer, Integer> subEndTimeMap = Maps.newHashMap();

    private long lastPopTime;





    public UserActCollectionData() {
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[]{"sub_act_data", "final_rwd_state", "end_time", "sub_start_time", "sub_end_time", "last_pop_time"};
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[]{GameUtility.convertIntMapToStr(subActData), finalRwdState, endTime, GameUtility.convertIntMapToStr(subStartTimeMap), GameUtility.convertIntMapToStr(subEndTimeMap), this.lastPopTime};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.subActData = GameUtility.convertListStringToMap(rs.getString("sub_act_data"));
        this.finalRwdState = rs.getInt("final_rwd_state");
        this.endTime = rs.getLong("end_time");
        this.subStartTimeMap = GameUtility.convertListStringToMap(rs.getString("sub_start_time"));
        this.subEndTimeMap = GameUtility.convertListStringToMap(rs.getString("sub_end_time"));
        this.lastPopTime = rs.getLong("last_pop_time");
    }

    public Map<Integer, Integer> getSubActData() {
        return subActData;
    }

    public void setSubActData(Map<Integer, Integer> subActData) {
        this.subActData = subActData;
    }

    public int getFinalRwdState() {
        return finalRwdState;
    }

    public void setFinalRwdState(int finalRwdState) {
        this.finalRwdState = finalRwdState;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public Map<Integer, Integer> getSubStartTimeMap() {
        return subStartTimeMap;
    }

    public void setSubStartTimeMap(Map<Integer, Integer> subStartTimeMap) {
        this.subStartTimeMap = subStartTimeMap;
    }

    public Map<Integer, Integer> getSubEndTimeMap() {
        return subEndTimeMap;
    }

    public void setSubEndTimeMap(Map<Integer, Integer> subEndTimeMap) {
        this.subEndTimeMap = subEndTimeMap;
    }

    public long getLastPopTime() {
        return lastPopTime;
    }

    public void setLastPopTime(long lastPopTime) {
        this.lastPopTime = lastPopTime;
    }

    public boolean isAllSubComplete(){
        for(Entry<Integer, Integer> e:subActData.entrySet()){
            if(e.getValue() == ActCollectionRwdState.UnComplete.id()){
                return false;
            }
        }
        return true;
    }

    public boolean isEnable(){
        return Time.nowInt() < getEndTime();
    }
}
