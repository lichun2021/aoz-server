package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "a_am")
public class AllianceAgenda extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7482299942757534553L;

    public static final String EntryTableName = "alliance_agenda";

    private long id;
    private long allianceId;
    private int createTime;
    private int modifyTime;
    private int expireTime;
    private String title;
    private String content;
    private boolean needOfflineMessage;
    private boolean sendOfflineMessage;
    
    private long titleTextId;
	private long contentTextId;
	
	private boolean istop;//是否置顶

	private transient Object[] oldValues;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        allianceId = rs.getLong("alliance_id");
        createTime = rs.getInt("create_time");
        modifyTime = rs.getInt("modify_time");
        expireTime = rs.getInt("expire_time");
        title = rs.getString("title");
        content = rs.getString("content");
        needOfflineMessage = rs.getBoolean("need_offline_message");
        sendOfflineMessage = rs.getBoolean("send_offline_message");
        this.titleTextId = rs.getLong("title_text_id");
        this.contentTextId = rs.getLong("content_text_id");
        this.istop = rs.getBoolean("istop");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "create_time", "modify_time", "expire_time", "title", "content", "need_offline_message",
                "send_offline_message" , "title_text_id","content_text_id","istop"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, allianceId, createTime, modifyTime, expireTime, title, content, needOfflineMessage, sendOfflineMessage ,titleTextId, contentTextId,istop };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldValues;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldValues = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "alliance_id" };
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
        return new long[] { allianceId };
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getCreateTime() {
        return createTime;
    }

    public void setCreateTime(int createTime) {
        this.createTime = createTime;
    }

    public int getModifyTime() {
        return modifyTime;
    }

    public void setModifyTime(int modifyTime) {
        this.modifyTime = modifyTime;
    }

    public int getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(int expireTime) {
        this.expireTime = expireTime;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isNeedOfflineMessage() {
        return needOfflineMessage;
    }

    public void setNeedOfflineMessage(boolean needOfflineMessage) {
        this.needOfflineMessage = needOfflineMessage;
    }

    public long getId() {
        return id;
    }

    public boolean isSendOfflineMessage() {
        return sendOfflineMessage;
    }

    public void setSendOfflineMessage(boolean sendOfflineMessage) {
        this.sendOfflineMessage = sendOfflineMessage;
    }
    
    public long getTitleTextId() {
		return titleTextId;
	}

	public void setTitleTextId(long titleTextId) {
		this.titleTextId = titleTextId;
	}

	public long getContentTextId() {
		return contentTextId;
	}

	public void setContentTextId(long contentTextId) {
		this.contentTextId = contentTextId;
	}
    
	public boolean isIstop() {
		return istop;
	}

	public void setIstop(boolean istop) {
		this.istop = istop;
	}


}
