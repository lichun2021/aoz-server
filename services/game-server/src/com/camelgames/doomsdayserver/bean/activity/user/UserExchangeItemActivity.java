package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
@CacheAnnotation(prefix = "uecia")
public class UserExchangeItemActivity extends UserActivityBasic {
    private static final long serialVersionUID = -3573444284186497089L;
    private Map<Integer, Integer> exchangeCount = new HashMap<Integer, Integer>();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        String countStr = rs.getString("count");
        String[] values = countStr.split(",");
        for (int i = 0; i < values.length / 2; i++) {
            exchangeCount.put(Integer.parseInt(values[i * 2]), Integer.parseInt(values[i * 2 + 1]));
        }
    }

    public int getExchangeCount(int id) {
        if (exchangeCount.containsKey(id)) {
            return exchangeCount.get(id);
        }
        return 0;
    }

    public void addExchangeCount(int id, int count) {
        if (exchangeCount.containsKey(id)) {
            exchangeCount.put(id, exchangeCount.get(id) + count);
        } else {
            exchangeCount.put(id, count);
        }
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "count" };
    }

    @Override
    protected Object[] getExtraValues() {
        String values = "";
        for (Entry<Integer, Integer> entry : exchangeCount.entrySet()) {
            if (values.length() > 0) {
                values = values + ",";
            }
            values = values + entry.getKey() + "," + entry.getValue();
        }
        return new Object[] { values };
    }

    @Override
    public String getEntryTableName() {
        return "user_exchange_act";
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
