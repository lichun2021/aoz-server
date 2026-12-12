package com.camelgames.slg.gmtools.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

public class UserIconInfoBean {
    private long iconId;
    private long userId;
    private int status;
    private long uploadTime;
    private int flage;
    private int fbShare;
    public long getIconId() {
        return iconId;
    }
    public void setIconId(long iconId) {
        this.iconId = iconId;
    }
    public long getUserId() {
        return userId;
    }
    public void setUserId(long userId) {
        this.userId = userId;
    }
    public int getStatus() {
        return status;
    }
    public void setStatus(int status) {
        this.status = status;
    }
    public long getUploadTime() {
        return uploadTime;
    }
    public void setUploadTime(long uploadTime) {
        this.uploadTime = uploadTime;
    }
    public int getFlage() {
        return flage;
    }
    public void setFlage(int flage) {
        this.flage = flage;
    }
    public int getFbShare() {
        return fbShare;
    }
    public void setFbShare(int fbShare) {
        this.fbShare = fbShare;
    }
    public void process(ResultSet rs) throws SQLException{
       this.iconId = rs.getLong("id");
       this.userId = rs.getLong("user_id");
       this.status = rs.getInt("status");
       this.uploadTime = rs.getLong("upload_time");
       this.flage = rs.getInt("flag");
       this.fbShare = rs.getInt("fbshare");
           
        
    }
        
    
}
