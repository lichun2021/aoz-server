package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@CacheAnnotation(prefix = "build_act_user_shop_")
public class BuildActUserShop extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "build_act_user_shop";

    private long id;
    private long actId;
    private long userId;
    private int score; // 阶段宝箱积分，与排行榜积分相同
    private int floor; // 商店解锁积分，和中心服盖楼层数相同
    private Map<Integer, Integer> buyCount = Maps.newHashMap();
    private Map<Integer, Boolean> pageShow = Maps.newHashMap();
    private Map<Integer, Integer> stageStatus = Maps.newHashMap();
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.actId = rs.getLong("act_id");
        this.userId = rs.getLong("user_id");
        this.score = rs.getInt("score");
        this.floor = rs.getInt("floor");
        this.buyCount = GameUtility.convertListStringToMap(rs.getString("buy_count"));
        this.pageShow = convertPageShow(rs.getString("page_show"));
        stageStatus = GameUtility.convertListStringToMap(rs.getString("stage_status"));
    }

    private Map<Integer, Boolean> convertPageShow(String pageShowStr) {
        Map<Integer, Boolean> ret = Maps.newHashMap();
        if (Strings.isNullOrEmpty(pageShowStr)) {
            return ret;
        }
        String[] strArr = pageShowStr.split(",");
        for (int i = 0; i < strArr.length; i += 2) {
            ret.put(Integer.valueOf(strArr[i]), Integer.valueOf(strArr[i + 1]) == 1);
        }
        return ret;
    }

    private String convertPageShow(Map<Integer, Boolean> pageShow) {
        if (pageShow == null || pageShow.size() == 0) {
            return "";
        }
        List<Integer> lst = Lists.newArrayList();
        for (int k : pageShow.keySet()) {
            lst.add(k);
            lst.add(pageShow.get(k) ? 1 : 0);
        }
        return StringUtils.join(lst, ",");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "act_id", "user_id", "score", "floor", "buy_count", "page_show", "stage_status" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, actId, userId, score, floor, GameUtility.convertIntMapToStr(buyCount), convertPageShow(pageShow),
                GameUtility.convertIntMapToStr(stageStatus) };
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
        return new String[] { "user_id" };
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
        return new long[] { userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void addScore(int score) {
        this.score += score;
    }

    public Map<Integer, Integer> getBuyCount() {
        return buyCount;
    }

    public void setBuyCount(Map<Integer, Integer> buyCount) {
        this.buyCount = buyCount;
    }

    public Map<Integer, Boolean> getPageShow() {
        return pageShow;
    }

    public void setPageShow(Map<Integer, Boolean> pageShow) {
        this.pageShow = pageShow;
    }

    public Map<Integer, Integer> getStageStatus() {
        return stageStatus;
    }

    public void setStageStatus(Map<Integer, Integer> stageStatus) {
        this.stageStatus = stageStatus;
    }

    public int getFloor() {
        return floor;
    }

    public void setFloor(int floor) {
        this.floor = floor;
    }
}
