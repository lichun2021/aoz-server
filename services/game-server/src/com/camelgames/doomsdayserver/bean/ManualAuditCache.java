package com.camelgames.doomsdayserver.bean;

import java.nio.charset.Charset;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.AllianceAgendaType;
import com.camelgames.doomsdayserver.GameEnums.ManualAuditType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCreateAllianceAgenda;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateAllianceAgenda;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateAllianceInfo;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "m_a_c")
public class ManualAuditCache extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 7296295084705805109L;

    public static final transient String EntryTableName = "manual_audit_cache";

    private long id;
    private long userId;
    private int auditType;
    private int sendTime;
    private String contentStr;
    private boolean blocked;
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
    //default constructor for MysqlStorageProvider
    public ManualAuditCache() {}
    
    // for personal signature
    public ManualAuditCache(UserInfo user, String signature, int timeNow, boolean blocked) {
        this.setUserId(user.getId());
        this.setContentStr(signature);
        this.setAuditType(ManualAuditType.Signature.id());
        this.setSendTime(timeNow);
        this.setBlocked(blocked);
        this.setProcessed(false);
        
        this.setRequestLanguage(user.getLanguage().id());
        this.setRequestAnnouncement("");
        this.setRequestName("");
        this.setRequestShortName("");
        this.setRequestNeedVerify(false);
        this.setRequestMinPower(0);
        this.setRequestMinUserLevel(0);
        this.setRequestMinCityLevel(0);
        this.setAllianceId(user.getAllianceId());
        
        this.setRequestTime(0);
        this.setAgendaType(AllianceAgendaType.Create.id());
        this.setRequestTitle("");
        this.setRequestNeedOfflineMsg(false);
    }
    // for alliance info 
    public ManualAuditCache(UserInfo user, RPCUpdateAllianceInfo.Request request, int timeNow, boolean blocked) { //updateAllianceInfo
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(user);
        this.setUserId(user.getId());
        this.setContentStr(request.announcement != null ? request.announcement : allianceInfo.getAnnouncement());
        this.setAuditType(ManualAuditType.AllianceInfo.id());
        this.setSendTime(timeNow);
        this.setBlocked(blocked);
        this.setProcessed(false);
        
        this.setRequestLanguage( request.needVerify != null ? request.language : allianceInfo.getLanguage().id());
        this.setRequestAnnouncement(request.announcement != null ? request.announcement : allianceInfo.getAnnouncement());
        this.setRequestName(request.name != null ? request.name : allianceInfo.getName());
        this.setRequestShortName(request.shortName != null ? request.shortName : allianceInfo.getShortName());
        this.setRequestNeedVerify(request.needVerify != null ? request.needVerify : allianceInfo.isNeedVerify());
        this.setRequestMinPower(request.minPower != null ? request.minPower : allianceInfo.getMinPower());
        this.setRequestMinUserLevel(request.minUserLevel != null ? request.minUserLevel : allianceInfo.getMinUserLevel());
        this.setRequestMinCityLevel(request.minCityLevel != null ? request.minCityLevel : allianceInfo.getMinCityLevel());
        this.setAllianceId(user.getAllianceId());
        
        this.setRequestTime(0);
        this.setAgendaType(AllianceAgendaType.Create.id());
        this.setRequestTitle("");
        this.setRequestNeedOfflineMsg(false);
    }
    // for alliance agenda
    public ManualAuditCache(UserInfo user, RPCCreateAllianceAgenda.Request request, int timeNow, boolean blocked) {
        this.setUserId(user.getId());
        this.setAuditType(ManualAuditType.AllianceAgenda.id());
        this.setSendTime(timeNow);
        this.setBlocked(blocked);
        this.setProcessed(false);
        
        this.setRequestLanguage(user.getLanguage().id());
        this.setRequestAnnouncement("");
        this.setRequestName("");
        this.setRequestShortName("");
        this.setRequestNeedVerify(false);
        this.setRequestMinPower(0);
        this.setRequestMinUserLevel(0);
        this.setRequestMinCityLevel(0);
        
        this.setRequestTime(request.time);
        this.setAgendaType(AllianceAgendaType.Create.id());
        this.setRequestTitle(request.title != null ? request.title : "");
        this.setContentStr(request.content != null ? request.content : "");
        this.setContentStr(this.getRequestTitle()+" "+this.getContentStr()); // 给运营展示的content_str包含了title和content
        this.setRequestNeedOfflineMsg(request.needOfflineMsg);
        this.setAllianceId(user.getAllianceId());
    }
    public ManualAuditCache(UserInfo user, RPCUpdateAllianceAgenda.Request request, int timeNow, boolean blocked) {
        this.setUserId(user.getId());
        this.setAuditType(ManualAuditType.AllianceAgenda.id());
        this.setSendTime(timeNow);
        this.setBlocked(blocked);
        this.setProcessed(false);

        this.setRequestLanguage(user.getLanguage().id());
        this.setRequestAnnouncement("");
        this.setRequestName("");
        this.setRequestShortName("");
        this.setRequestNeedVerify(false);
        this.setRequestMinPower(0);
        this.setRequestMinUserLevel(0);
        this.setRequestMinCityLevel(0);
        
        this.setRequestId(request.id != 0 ? request.id : 0);
        this.setAgendaType(AllianceAgendaType.Update.id());
        this.setRequestTitle(request.title != null ? request.title : "");
        this.setContentStr(request.content != null ? request.content : "");
        this.setRequestTime(request.time != null ? request.time : 0);
        this.setContentStr(this.getRequestTitle()+" "+this.getContentStr()); // 给运营展示的content_str包含了title和content
        this.setRequestNeedOfflineMsg(request.needOfflineMsg != null ? request.needOfflineMsg : false);
        this.setAllianceId(user.getAllianceId());
    }
    
    public ManualAudit correspondManualAuditObject(ManualAuditCache mac) {
        ManualAudit ma = new ManualAudit();
        ma.setUserId(mac.getUserId());
        ma.setSendTime(mac.getSendTime());
        ma.setAuditType(mac.getAuditType());
        ma.setContentStr(mac.getContentStr());
        ma.setProcessed(false);
        
        ma.setRequestLanguage(mac.getRequestLanguage());
        ma.setRequestAnnouncement(mac.getRequestAnnoucement());
        ma.setRequestName(mac.getRequestName());
        ma.setRequestShortName(mac.getRequestShortName());
        ma.setRequestNeedVerify(mac.getRequestNeedVerify());
        ma.setRequestMinPower(mac.getRequestMinPower());
        ma.setRequestMinUserLevel(mac.getRequestMinUserLevel());
        ma.setRequestMinCityLevel(mac.getRequestMinCityLevel());
        ma.setAllianceId(mac.getAllianceId());
        
        ma.setRequestTime(mac.getRequestTime());
        ma.setAgendaType(mac.getAgendaType());
        ma.setRequestTitle(mac.getRequestTitle());
        ma.setRequestNeedOfflineMsg(mac.getRequestNeedOfflineMsg());
        
        return ma;
    }
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.auditType = rs.getInt("audit_type");
        this.sendTime = rs.getInt("send_time");
        this.contentStr = rs.getString("content_str");
        this.blocked = rs.getBoolean("blocked");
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
        return new String[] { "id", "user_id", "audit_type", "send_time", "content_str", "blocked", "processed",
                "language", "announcement", "name", "short_name", "need_verify", "min_power", "min_user_level", "min_city_level",
                "request_id", "agenda_type", "title", "request_time", "need_offline_msg", "alliance_id"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, auditType, sendTime, contentStr, blocked, processed,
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
    
    public void setAuditType(int type) {
        this.auditType = type;
    }
    
    public void setUserId(long id) {
        this.userId = id;
    }
    
    public void setSendTime(int time) {
        this.sendTime = time;
    }
    
    public void setContentStr(String contentStr) {
        this.contentStr = Base64.getEncoder().encodeToString(contentStr.getBytes(Charset.forName("utf-8")));
    }
    
    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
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
    
    public void setRequestTitle(String title) {
        this.title = title;
    }
    
    public void setRequestTime(int time) {
        this.requestTime = time;
    }
    
    public void setAgendaType(int agendaType) {
        this.agendaType= agendaType;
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
    
    public boolean getBlocked() {
        return blocked;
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


