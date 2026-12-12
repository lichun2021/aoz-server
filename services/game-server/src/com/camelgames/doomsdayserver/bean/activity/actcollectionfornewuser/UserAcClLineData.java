package com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "user_accl_line_data")
public class UserAcClLineData extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -6531362161485747895L;
    public static final transient String EntryTableName = "user_accl_line_data";
    private long id;

    private long userId;
    private long actId;
    /**
     * 任务状态list<任务ID, 任务状态,当前进度>
     */
    private List<Integer> lineIds = Lists.newArrayList();

    private HashMap<Integer, Integer> starStatue = new HashMap<Integer, Integer>();
    List<Integer> lvlRwds = Lists.newArrayList();

    //已经完成星星数目
    private int starNum;


    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.actId = rs.getLong("act_id");
        this.lineIds = GameUtility.convertStringToList(rs.getString("task_ids"), Integer.class);
        this.lvlRwds = GameUtility.convertStringToList(rs.getString("lvl_rwds"), Integer.class);
        this.starStatue = GameUtility.parseTypeCountStringToMap(rs.getString("states"));
        this.starNum = rs.getInt("star_num");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "act_id", "task_ids", "lvl_rwds", "states", "star_num"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{id, userId, actId, GameUtility.convertListToString(lineIds), GameUtility.convertListToString(this.lvlRwds), GameUtility.parseTypeCountMapToString(starStatue), starNum};
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[]{"user_id"};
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
        return new long[]{this.userId};
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public List<Integer> getLineIds() {
        return lineIds;
    }

    public void setLineIds(List<Integer> lineIds) {
        this.lineIds = lineIds;
    }

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public HashMap<Integer, Integer> getStarStatue() {
        return starStatue;
    }

    public void setStarStatue(HashMap<Integer, Integer> starStatue) {
        this.starStatue = starStatue;
    }

    public List<Integer> getLvlRwds() {
        return lvlRwds;
    }

    public void setLvlRwds(List<Integer> lvlRwds) {
        this.lvlRwds = lvlRwds;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public boolean hasRewardLvl(int lvl) {
        return this.lvlRwds.contains(lvl);
    }

    public int getStarNum() {
        return starNum;
    }

    public void setStarNum(int starNum) {
        this.starNum = starNum;
    }
}
