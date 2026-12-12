package com.camelgames.activityserver.bean;

import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ActivityBaseConf {
    public static final int validTime = 60;
    private Long id;
    private String name;
    private int type;
    private int beginTime; // 活动开始时间点, 2015/10/1 00:00:00 秒
    private int endTime; // 活动结束时间点, 2015/10/31 24:00:00 秒
    private int status; // 活动审核状态
    private int lastChangeTime;
    private int previewTime;// 活动开启前预览的时间段
    private int endviewTime;// 活动结束后显示的时间段
    // public long endValidTime;// 活动结束后显示的时间段
    private boolean isNotice;
    private int index;
    private String backGround;
    private String icon;
    private boolean visible;

    public void processRow(ResultSet rs) throws Exception {
        this.id = rs.getLong("id");
        this.type = rs.getInt("type");
        this.name = rs.getString("name");
        this.beginTime = (int) (rs.getLong("begin_time") / 1000);
        this.endTime = (int) (rs.getLong("end_time") / 1000);
        this.status = rs.getInt("status");
        this.lastChangeTime = (int) (rs.getLong("last_change_time") / 1000);
        this.previewTime = (int) (rs.getLong("preview_time") / 1000);
        this.endviewTime = (int) (rs.getLong("endview_time") / 1000);
        this.index = rs.getInt("ind");
        this.isNotice = rs.getInt("is_notice") == 1 ? true : false;
        this.visible = (Boolean) rs.getBoolean("visible");
    }


   


    public int showTimePoint() {
        return beginTime - previewTime;
    }

    public int endShowTimePoint() {
        return endTime + endviewTime;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getBeginTime() {
        return beginTime;
    }

    public int getEndTime() {
        return endTime;
    }

    public int getStatus() {
        return status;
    }

    public boolean isNotice() {
        return isNotice;
    }

    public int getLastChangeTime() {
        return lastChangeTime;
    }

    public int getPreviewTime() {
        return previewTime;
    }

    public int getEndviewTime() {
        return endviewTime;
    }

   

    public int getIndex() {
        return index;
    }


    /**
     * 在指定的时间内进行统计是合法的
     */
    public boolean isValid() {
        return System.currentTimeMillis()/1000 >= beginTime && System.currentTimeMillis()/1000 <= endTime && status == 1;
    }

    /**
     * 当前活动是否处于结束
     */
    public boolean isFinished() {
        return System.currentTimeMillis()/1000 >= endTime;
    }

    /**
     * 当前活动是否处于可见周期内
     */
    public boolean isViewValid() {
        return System.currentTimeMillis()/1000 >= beginTime - previewTime && System.currentTimeMillis()/1000 <= endTime + endviewTime;
    }


 


   

    public String getBackGround() {
        return backGround;
    }

    public String getIcon() {
        return icon;
    }


    public boolean isVisible() {
        return visible;
    }


    private String getActivityTimes() {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return "(" + format.format(new Date(this.beginTime * 1000l)) + "- " + format.format(new Date(this.endTime * 1000l)) + ")";
    }



}
