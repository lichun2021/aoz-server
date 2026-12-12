package com.camelgames.slg.gmtools.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import com.camelgames.tools.JsonUtils;

public class OperateLog {
    public int id;
    public long time;
    public long userId;
    public String userName;
    public String method;
    public Map<String, Object> data;

    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.time = rs.getLong("time");
        this.method = rs.getString("method");
        this.data = JsonUtils.fromStringToMap(rs.getString("data"));
    }

    public Map toMap() {
        Map map = this.data;
        if (map == null) {
            map = new HashMap<String, Object>();
        }
        map.put("operator", userName);
        map.put("time", time);
        map.put("method", method);
        return map;
    }

}
