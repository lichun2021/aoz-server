package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.messagepack.messages.view.emergency.ViewETReport;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "u_e_t_report_")
public class UserEmergencyTrainingReport extends EntryObject implements SqlObject {
    private static final long serialVersionUID = - 7120254335691776996L;

    private long id;
    private long userId;
    private long activityId;
    private int stageId;
    private int nodeId;
    private int star;
    private boolean win;
    private int atkSurvive;
    private int atkKill;
    private int atkDead;
    private int atkWound;
    private int defSurvive;
    private int defKill;
    private int defDead;
    private int defWound;
    private int itemId;
    private int timestamp;
    private long playBackId;

    transient Object[] oldColumnValue;
    public static final String EntryTableName = "user_et_report";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        activityId = rs.getLong("activity_id");
        stageId = rs.getInt("stage_id");
        nodeId = rs.getInt("node_id");
        star = rs.getInt("star");
        win = rs.getBoolean("win");
        timestamp = rs.getInt("timestamp");
        atkSurvive = rs.getInt("atk_survive");
        atkKill = rs.getInt("atk_kill");
        atkDead = rs.getInt("atk_dead");
        atkWound = rs.getInt("atk_wound");
        defSurvive = rs.getInt("def_survive");
        defKill = rs.getInt("def_kill");
        defDead = rs.getInt("def_dead");
        defWound = rs.getInt("def_wound");
        itemId = rs.getInt("item_id");
        playBackId = rs.getLong("playback_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "activity_id", "stage_id", "node_id", "star", "win", "timestamp", "atk_survive", "atk_kill", "atk_dead", "atk_wound",
                "def_survive", "def_kill", "def_dead", "def_wound", "item_id", "playback_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, activityId, stageId, nodeId, star, win, timestamp, atkSurvive, atkKill, atkDead, atkWound, defSurvive, defKill, defDead, defWound,
                itemId, playBackId };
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
    public String getEntryTableName() {
        return EntryTableName;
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
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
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

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getStageId() {
        return stageId;
    }

    public void setStageId(int stageId) {
        this.stageId = stageId;
    }

    public int getNodeId() {
        return nodeId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public int getStar() {
        return star;
    }

    public void setStar(int star) {
        this.star = star;
    }

    public boolean isWin() {
        return win;
    }

    public void setWin(boolean win) {
        this.win = win;
    }

    public int getAtkSurvive() {
        return atkSurvive;
    }

    public void setAtkSurvive(int atkSurvive) {
        this.atkSurvive = atkSurvive;
    }

    public int getAtkKill() {
        return atkKill;
    }

    public void setAtkKill(int atkKill) {
        this.atkKill = atkKill;
    }

    public int getAtkDead() {
        return atkDead;
    }

    public void setAtkDead(int atkDead) {
        this.atkDead = atkDead;
    }

    public int getAtkWound() {
        return atkWound;
    }

    public void setAtkWound(int atkWound) {
        this.atkWound = atkWound;
    }

    public int getDefSurvive() {
        return defSurvive;
    }

    public void setDefSurvive(int defSurvive) {
        this.defSurvive = defSurvive;
    }

    public int getDefKill() {
        return defKill;
    }

    public void setDefKill(int defKill) {
        this.defKill = defKill;
    }

    public int getDefDead() {
        return defDead;
    }

    public void setDefDead(int defDead) {
        this.defDead = defDead;
    }

    public int getDefWound() {
        return defWound;
    }

    public void setDefWound(int defWound) {
        this.defWound = defWound;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(int timestamp) {
        this.timestamp = timestamp;
    }

    public long getPlayBackId() {
        return playBackId;
    }

    public void setPlayBackId(long playBackId) {
        this.playBackId = playBackId;
    }

    public ViewETReport toView() {
        ViewETReport view = new ViewETReport();
        view.stageId = stageId;
        view.nodeId = nodeId;
        view.star = star;
        view.isWin = win;
        view.playBackId = playBackId;
        view.atkSurvive = atkSurvive;
        view.atkKill = atkKill;
        view.atkWound = atkWound;
        view.atkDead = atkDead;
        view.defSurvive = defSurvive;
        view.defKill = defKill;
        view.defWound = defWound;
        view.defDead = defDead;
        view.itemId = itemId;
        view.timestamp = timestamp;
        return view;
    }
}
