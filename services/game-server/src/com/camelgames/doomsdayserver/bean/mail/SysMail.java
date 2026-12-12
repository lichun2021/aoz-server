package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAnno;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "s_m")
public class SysMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.SysAnno);
        ValidateTypes.add(MailType.UpdateAnno);
        ValidateTypes.add(MailType.Comment);
        ValidateTypes.add(MailType.RecycleResource);
    }

    public static transient String EntryTableName = "mail_sys";

    private String version;
    private String url;
    private int start;
    private int end;
    private long activityId;
    private String photoBanner;
    private String photoContent;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.version = rs.getString("version");
        this.url = rs.getString("url");
        this.start = rs.getInt("start_time");
        this.end = rs.getInt("end_time");
        this.activityId = rs.getInt("activity_id");
        this.photoBanner = rs.getString("photo_banner");
        this.photoContent = rs.getString("photo_content");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "version", "url", "start_time", "end_time", "activity_id",
                "photo_banner", "photo_content" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.version, this.url, this.start, this.end, this.activityId, photoBanner, photoContent };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public int getStart() {
        return start;
    }

    public void setStart(int start) {
        this.start = start;
    }

    public int getEnd() {
        return end;
    }

    public void setEnd(int end) {
        this.end = end;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }
    
    public String getPhotoBanner() {
        return photoBanner;
    }
    
    public void setPhotoBanner(String b) {
        photoBanner = b;
    }
    
    public String getPhotoContent() {
        return photoContent;
    }
    
    public void setPhotoContent(String c) {
        photoContent = c;
    }
    
    @Override
    public MessageBase getExtData() {
        ViewMailAnno ext = null;

        if (this.mailType == MailType.SysAnno || this.mailType == MailType.Comment) {
            ext = new ViewMailAnno();
            ext.url = this.url;
            ext.beginTime = this.start * 1000;
            ext.endTime = this.end * 1000;
            ext.activityId = this.activityId > 0 ? String.valueOf(this.activityId) : null;
            ext.photoBanner = photoBanner == null || photoBanner.isEmpty() ? null : photoBanner;
            ext.photoContent = photoContent == null || photoContent.isEmpty() ? null : photoContent;
        } else if (this.mailType == MailType.UpdateAnno) {
            ext = new ViewMailAnno();
            ext.version = this.version;
            ext.url = this.url;
        } else if (this.mailType == MailType.ActivityAnno) {
            ext = new ViewMailAnno();
            ext.beginTime = this.start * 1000;
            ext.endTime = this.end * 1000;
            ext.activityId = this.activityId > 0 ? String.valueOf(this.activityId) : null;
        }

        return ext;
    }

}
