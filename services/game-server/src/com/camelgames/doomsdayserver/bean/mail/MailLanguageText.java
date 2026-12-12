package com.camelgames.doomsdayserver.bean.mail;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "m_l_t", timeout = 3600)
public class MailLanguageText extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1365494393629896471L;

    public static transient String EntryTableName = "mail_lan_text";

    long id;
    long textId;
    GameLanguage language;
    String text;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.textId = rs.getInt("text_id");
        int lanId = rs.getInt("lan");
        this.language = IdEnum.get(GameLanguage.class, lanId);
        String text = rs.getString("text");

        try {
            this.text = URLDecoder.decode(text, "utf8");
        } catch (Exception e) {
            this.text = text;
        }
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "text_id", "lan", "text" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        String saveText = text;
        try {
            saveText = URLEncoder.encode(text, "utf8");
        } catch (Exception e) {
        }
        return new Object[] { id, textId, language.id(), saveText };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public Object[] getOldColumnValue() {
        return null;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {

    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "text_id" };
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
        return new long[] { textId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getTextId() {
        return textId;
    }

    public void setTextId(long textId) {
        this.textId = textId;
    }

    public GameLanguage getLanguage() {
        return language;
    }

    public void setLanguage(GameLanguage language) {
        this.language = language;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        try {
            text = URLDecoder.decode(URLEncoder.encode(text, "utf8").replaceAll("%EF%B8%8F", ""), "utf8");
        } catch (Exception e) {
        }
        this.text = text;
        
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
}
