package com.camelgames.iconserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.iconserver.IconStatus;
import com.camelgames.iconserver.Time;
import com.camelgames.iconserver.snap.IconSnap;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "UserIconInfo_icon_server")
public class UserIconInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "user_icon_info";

    public static final String JPG_PREFIX = ".jpg";

    private long id;
    private long userId; // 上传头像的用户ID, 注意玩家换服的时候, 这些数据要发生变化
    private IconStatus status = IconStatus.ApproveSuccess; // 审核状态
    private int uploadTime = Time.nowInt(); // 上传成功的时间
    private boolean flag = false;
    private boolean fbshare = false;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.status = IdEnum.get(IconStatus.class, rs.getInt("status"));
        this.uploadTime = rs.getInt("upload_time");
        this.flag = rs.getBoolean("flag");
        this.fbshare = rs.getBoolean("fbshare");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "status", "upload_time", "flag", "fbshare" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.status.id(), this.uploadTime, this.flag, this.fbshare };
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
        return new String[] { "user_id" };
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
        return new long[] { this.userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public IconStatus getStatus() {
        return status;
    }

    public void setStatus(IconStatus status) {
        this.status = status;
    }

    public int getUploadTime() {
        return uploadTime;
    }

    public void setUploadTime(int uploadTime) {
        this.uploadTime = uploadTime;
    }

    public boolean isFlag() {
        return flag;
    }

    public void setFlag(boolean flag) {
        this.flag = flag;
    }

    public IconSnap toSnap() {
        IconSnap snap = new IconSnap();
        snap.setId(this.id);
        snap.setUserId(this.userId);
        snap.setStatus(this.status.id());
        return snap;
    }

    public String getS3Name() {
        return this.id + JPG_PREFIX;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public boolean isFbshare() {
        return fbshare;
    }

    public void setFbshare(boolean fbshare) {
        this.fbshare = fbshare;
    }

}
