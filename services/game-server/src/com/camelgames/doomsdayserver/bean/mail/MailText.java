package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.trans.TransBasic;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "m_c_t", timeout = 3600)
public class MailText extends TransBasic {

    private static final long serialVersionUID = -1365494393629896471L;

    public static transient String EntryTableName = "mail_text";

    private MailTextType type = MailTextType.Title;

    static String[] columns;
    static {
        List<String> colList = new ArrayList<String>();
        colList.add("id");
        colList.add("type");
        colList.add("send_time");
        colList.add("default_lan");
        for (GameLanguage lan : GameLanguage.values()) {
            colList.add(lan.toString());
        }
        columns = colList.toArray(new String[0]);
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        type = IdEnum.get(MailTextType.class, rs.getInt("type"));
    }

    @Override
    public String[] getEntryColunms() {
        return columns;
    }

    @Override
    public Object[] getEntryColunmValues() {
        List<Object> values = new ArrayList<Object>();
        values.add(id);
        values.add(type.id());
        values.add(sendTime);
        values.add(defaultLan.id());
        addTexts(values);
        return values.toArray(new Object[0]);
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public MailTextType getType() {
        return type;
    }

    public void setType(MailTextType type) {
        this.type = type;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
