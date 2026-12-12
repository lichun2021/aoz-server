package com.camelgames.doomsdayserver.bean;

import java.nio.charset.Charset;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "m_a")
public class ManualAudit extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 7296295084705805109L;

    public static final transient String EntryTableName = "manual_audit";

    private long id;
    private long userId;
    private int auditType;
    private int sendTime;
    private String contentStr;
    private boolean processed;
    
    private int language;
    private String announcement;
    private String name;
    private String shortName;
    private boolean needVerify;
    private long minPower;
    private int minUserLevel;
    private int minCityLevel;
    
    private long requestId;
    private int agendaType;
    private String title;
    private int requestTime;
    private boolean needOfflineMsg;
    private long allianceId;
    
    transient Object[] oldColumnValue;
    
    public ManualAudit() {}
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.auditType = rs.getInt("audit_type");
        this.sendTime = rs.getInt("send_time");
        this.contentStr = rs.getString("content_str");
        this.processed = rs.getBoolean("processed");
        
        this.language = rs.getInt("language");
        this.announcement = rs.getString("announcement");
        this.name = rs.getString("name");
        this.shortName = rs.getString("short_name");
        this.needVerify = rs.getBoolean("need_verify");
        this.minPower = rs.getLong("min_power");
        this.minUserLevel = rs.getInt("min_user_level");
        this.minCityLevel = rs.getInt("min_city_level");
        
        this.requestId = rs.getLong("request_id");
        this.agendaType = rs.getInt("agenda_type");
        this.title = rs.getString("title");
        this.requestTime = rs.getInt("request_time");
        this.needOfflineMsg = rs.getBoolean("need_offline_msg");
        this.allianceId = rs.getLong("alliance_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "audit_type", "send_time", "content_str", "processed",
                "language", "announcement", "name", "short_name", "need_verify", "min_power", "min_user_level", "min_city_level",
                "request_id", "agenda_type", "title", "request_time", "need_offline_msg", "alliance_id"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, auditType, sendTime, contentStr, processed,
                language, announcement, name, shortName, needVerify, minPower, minUserLevel, minCityLevel,
                requestId, agendaType, title, requestTime, needOfflineMsg, allianceId};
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
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { id };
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
    
    public void setId(long id) {
        this.id = id;
    }
    
    public void setUserId(long id) {
        this.userId = id;
    }
    
    public void setAuditType(int type) {
        this.auditType = type;
    }
    
    public void setSendTime(int time) {
        this.sendTime = time;
    }
    
    public void setContentStr(String contentStr) {
        this.contentStr = Base64.getEncoder().encodeToString(contentStr.getBytes(Charset.forName("utf-8")));
    }
    
    public void setProcessed(boolean processed) {
        this.processed = processed;
    }
    
    public void setRequestLanguage(int language) {
        this.language = language;
    }
    
    public void setRequestAnnouncement(String announcement) {
        this.announcement = Base64.getEncoder().encodeToString(announcement.getBytes(Charset.forName("utf-8")));
    }
    
    public void setRequestName(String name) {
        this.name = GameUtility.eraseEmojis(name);
    }
    
    public void setRequestShortName(String shortName) {
        this.shortName = GameUtility.eraseEmojis(shortName);
    }
    
    public void setRequestNeedVerify(boolean needVerify) {
        this.needVerify = needVerify;
    }
    
    public void setRequestMinPower(long minPower) {
        this.minPower = minPower;
    }
    
    public void setRequestMinUserLevel(int minLevel) {
        this.minUserLevel = minLevel;
    }
    
    public void setRequestMinCityLevel(int minLevel) {
        this.minCityLevel = minLevel;
    }
    
    public void setRequestId(long id) {
        this.requestId = id;
    }
    
    public void setAgendaType(int agendaType) {
        this.agendaType = agendaType;
    }
    
    public void setRequestTitle(String title) {
        this.title = title;
    }
    
    public void setRequestTime(int time) {
        this.requestTime = time;
    }
    
    public void setRequestNeedOfflineMsg(boolean need) {
        this.needOfflineMsg = need;
    }
    
    public void setAllianceId(long id) {
        this.allianceId = id;
    }
    
    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }
    
    public int getAuditType() {
        return auditType;
    }
    
    public int getSendTime() {
        return sendTime;
    }
    
    public String getContentStr() {
        return new String(Base64.getDecoder().decode(contentStr), Charset.forName("utf-8"));
    }
    
    public boolean getProcessed() {
        return processed;
    }
    
    public int getRequestLanguage() {
        return language;
    }
    
    public String getRequestAnnoucement() {
        return new String(Base64.getDecoder().decode(announcement), Charset.forName("utf-8"));
    }
    
    public String getRequestName() {
        return name;
    }
    
    public String getRequestShortName() {
        return shortName;
    } 
    
    public boolean getRequestNeedVerify() {
        return needVerify;
    }
    
    public long getRequestMinPower() {
        return minPower;
    }
    
    public int getRequestMinUserLevel() {
        return minUserLevel;
    }
    
    public int getRequestMinCityLevel() {
        return minCityLevel;
    }
    
    public long getRequestId() {
        return requestId;
    }
    
    public int getAgendaType() {
        return agendaType;
    }
    
    public String getRequestTitle() {
        return title;
    }
    
    public int getRequestTime() {
        return requestTime;
    }
    
    public boolean getRequestNeedOfflineMsg() {
        return needOfflineMsg;
    }
    
    public long getAllianceId() {
        return allianceId;
    }
    
    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}

