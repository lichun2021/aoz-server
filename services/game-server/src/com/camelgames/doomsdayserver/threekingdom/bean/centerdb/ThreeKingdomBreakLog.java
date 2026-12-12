package com.camelgames.doomsdayserver.threekingdom.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.threekingdom.TKGVGBreakConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKGVGInspireConf;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKBreakLog;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "tk_break_log_")
public class ThreeKingdomBreakLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "three_kingdom_break_log";
    
    private long id;
    private long actId;
    private long warId;
    private long allianceId;
    private int type;
    private int timestamp;
    private String alliName;
    private String userName;
    private int inspireId;
    private long userId;
    
    private transient Object[] oldColumnValue;
    
    public ThreeKingdomBreakLog() {
        
    }
    
    public ThreeKingdomBreakLog(long actId, long warId, long allianceId, int type, String alliName, String userName, int inspireId, long userId) {
        this.actId = actId;
        this.warId = warId;
        this.allianceId = allianceId;
        this.type = type;
        this.alliName = alliName;
        this.userName = userName;
        this.inspireId = inspireId;
        this.timestamp = Time.nowInt();
        this.userId = userId;
    }
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.actId = rs.getLong("act_id");
        this.warId = rs.getLong("war_id");
        this.allianceId = rs.getLong("alliance_id");
        this.type = rs.getInt("inspire_type");
        this.timestamp = rs.getInt("timestamp");
        this.alliName = rs.getString("alli_name");
        this.userName = rs.getString("user_name");
        this.inspireId = rs.getInt("inspire_id");
        this.userId = rs.getLong("user_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "act_id", "war_id", "alliance_id", "inspire_type", "timestamp", "alli_name", "user_name", "inspire_id", "user_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, actId, warId, allianceId, type, timestamp, alliName, userName, inspireId , userId};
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

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(int timestamp) {
        this.timestamp = timestamp;
    }

    public String getAlliName() {
        return alliName;
    }

    public void setAlliName(String alliName) {
        this.alliName = alliName;
    }

    public int getInspireId() {
        return inspireId;
    }

    public void setInspireId(int inspireId) {
        this.inspireId = inspireId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public ViewTKBreakLog toView() {
        ViewTKBreakLog view = new ViewTKBreakLog();
        TKGVGInspireConf conf = ConfigManager.getInstance().getTKGVGInspireConfMap().get(inspireId);
        TKGVGBreakConf dConf = ConfigManager.getInstance().getTKGVGBreakConfMap().get(inspireId);
        view.type = type;
        view.time = timestamp;
        view.alliName = alliName;
        view.userName = userName;
        view.id = inspireId;
        view.msg = conf.getText();
        view.value = dConf.getLvValue();
        view.name = conf.getName();
        return view;
    }
    
}
