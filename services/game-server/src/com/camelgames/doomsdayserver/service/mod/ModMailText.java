package com.camelgames.doomsdayserver.service.mod;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "m_m_t")
public class ModMailText extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 7567471785487885638L;
    public static final String EntryTableName = "mod_mail_text";
    private long id;
    private GameLanguage language;
    private String text;
    private MailTextType type;
    transient private Object[] oldValues;
    private int sendTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.language = IdEnum.get(GameLanguage.class, rs.getInt("language"));
        this.text = getDecodeText(rs.getString("text"));
        this.type = IdEnum.get(MailTextType.class, rs.getInt("type"));
        this.sendTime = rs.getInt("send_time");
    }

    private String getDecodeText(String text) {
        String retText = "";
        if (text != null) {
            try {
                retText = URLDecoder.decode(text, "utf8");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return retText;
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "language", "text", "type", "send_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, language.id(), encodeText(), type.id(), sendTime };
    }

    private String encodeText() {
        String retText = "";
        if (text != null) {
            try {
                retText = URLEncoder.encode(text, "utf8");
            } catch (Exception e) {
                retText = text;
            }
        }
        return retText;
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

    public void setType(MailTextType content) {
        this.type = content;

    }

    public void setSendTime(int nowInt) {
        this.sendTime = nowInt;

    }

    public void setText(GameLanguage language2, String content) {
        try {
            text = URLDecoder.decode(URLEncoder.encode(content, "utf8").replaceAll("%EF%B8%8F", ""), "utf8");
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.language = language2;

    }

    public long getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public GameLanguage getLanguage() {
        return language;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
