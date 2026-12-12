package com.camelgames.slg.gmtools.bean.Activity;

import java.io.UnsupportedEncodingException;
import java.sql.Blob;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ActivityData {
    private int activityId;
    private String xmlData;
    private long lastChangeTime;
    public int getActivityId() {
        return activityId;
    }
    public void setActivityId(int activityId) {
        this.activityId = activityId;
    }
    public String getXmlData() {
        return xmlData;
    }
    public void setXmlData(String xmlData) {
        this.xmlData = xmlData;
    }
        
    public long getLastChangeTime() {
        return lastChangeTime;
    }
    public void setLastChangeTime(long lastChangeTime) {
        this.lastChangeTime = lastChangeTime;
    }
    public void processRow(ResultSet rs) throws SQLException {  
        this.activityId= rs.getInt("activity_id"); 
        this.lastChangeTime = rs.getLong("last_change_time");
        Blob b  = rs.getBlob("xml_data");
        if(b!=null){
            String value= null;
            try {
                value = new String(b.getBytes(1, (int) b.length()), "utf-8");
            } catch (UnsupportedEncodingException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
            this.setXmlData(value);
        }
    }
}
