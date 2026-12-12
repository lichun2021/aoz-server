package com.camelgames.doomsdayserver.bean.trans;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.SqlObject;

public abstract class TransBasic extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1365494393629896471L;

    public static final long NO_TEXT = 0;

    protected long id;
    protected int sendTime;
    protected GameLanguage defaultLan;

    protected Map<GameLanguage, String> texts = Collections.synchronizedMap(new HashMap<GameLanguage, String>());

    protected transient Object[] oldColumnValue;
    static String[] columns;
    static {
        List<String> colList = new ArrayList<String>();
        colList.add("id");
        colList.add("send_time");
        colList.add("default_lan");
        for (GameLanguage lan : GameLanguage.values()) {
            colList.add(lan.toString());
        }
        columns = colList.toArray(new String[0]);
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.sendTime = rs.getInt("send_time");
        int lanId = rs.getInt("default_lan");
        if (GameLanguage.getIds().contains(lanId)) {
            this.defaultLan = IdEnum.get(GameLanguage.class, rs.getInt("default_lan"));
        }
        for (GameLanguage lan : GameLanguage.values()) {
            String text = rs.getString(lan.toString());
            if (text == null) {
                texts.put(lan, text);
            } else {
                try {
                    texts.put(lan, URLDecoder.decode(text, "utf8"));
                } catch (Exception e) {
                    texts.put(lan, text);
                }
            }
        }
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return columns;
    }

    protected void addTexts(List<Object> values) {
        for (GameLanguage lan : GameLanguage.values()) {
            String text = texts.get(lan);
            if (text != null) {
                try {
                    values.add(URLEncoder.encode(text, "utf8"));
                } catch (Exception e) {
                    values.add(texts.get(lan));
                }
            } else {
                values.add(null);
            }
        }
    }

    @Override
    public Object[] getEntryColunmValues() {
        List<Object> values = new ArrayList<Object>();
        values.add(id);
        values.add(sendTime);
        values.add(defaultLan == null ? 0 : defaultLan.id());
        addTexts(values);
        return values.toArray(new Object[0]);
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
        return new long[] { this.id };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getSendTime() {
        return sendTime;
    }

    public void setSendTime(int sendTime) {
        this.sendTime = sendTime;
    }

    public String getText(GameLanguage lan) {
        return texts.get(lan);
    }

    public void setText(GameLanguage lan, String text) {
        try {
            text = URLDecoder.decode(URLEncoder.encode(text, "utf8").replaceAll("%EF%B8%8F", ""), "utf8");
        } catch (Exception e) {
            e.printStackTrace();
        }
        texts.put(lan, text);
    }

    public boolean hasText(GameLanguage lan) {
        return texts.get(lan) != null;
    }

    public GameLanguage getDefaultLan() {
        if (defaultLan == null) {
            if (texts.containsKey(GameLanguage.en_US) || texts.isEmpty()) {
                return GameLanguage.en_US;
            } else {
                GameLanguage[] lans = texts.keySet().toArray(new GameLanguage[0]);
                return lans[0];
            }
        } else {
            return defaultLan;
        }
    }

    public void setDefaultLan(GameLanguage defaultLan) {
        this.defaultLan = defaultLan;
    }

    public boolean containsText(String text) {
        try {
            text = URLDecoder.decode(URLEncoder.encode(text, "utf8").replaceAll("%EF%B8%8F", ""), "utf8");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return this.texts.values().contains(text);
    }

    public Map<GameLanguage, String> getTexts() {
        return texts;
    }

}