package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.ReportType;
import com.camelgames.doomsdayserver.world.ReportManager;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "u_icon")
public class UserIcon extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "user_icon";

    public static final Long NO_ICON = -1L;

    public static final long SYS_ICON = 1L;

    public static final int DEFAULT_ICON_BOX = 0;

    private long userId;

    private long systemIcon = SYS_ICON; // 系统默认Icon

    private long customIcon = NO_ICON;// 自定义Icon

    private int nextUploadTime;

    private boolean needApprove = false;
    private long approveIcon = NO_ICON;

    private transient Object[] oldColumnValue;

    private int iconBox = DEFAULT_ICON_BOX;
    //是否要对头像框打点，注意这个的含义和wao完全相反，需要打点的头像框的gid才会有记录
    private List<Integer> tips = Lists.newArrayList();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.systemIcon = rs.getLong("sys_icon");
        this.customIcon = rs.getLong("cus_icon");
        this.nextUploadTime = rs.getInt("next_upload_time");
        this.needApprove = rs.getBoolean("need_approve");
        this.approveIcon = rs.getLong("approve_icon");
        this.iconBox = rs.getInt("icon_box");
        this.tips = GameUtility.convertStringToList(rs.getString("tips"), Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "sys_icon", "cus_icon", "next_upload_time", "need_approve", "approve_icon", "icon_box", "tips" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.systemIcon, this.customIcon, this.nextUploadTime, this.needApprove, this.approveIcon, this.iconBox, GameUtility.convertListToString(this.tips) };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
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
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getSystemIcon() {
        return systemIcon;
    }

    public void setSystemIcon(long systemIcon) {
        this.systemIcon = systemIcon;
    }

    public long getCustomIcon() {
        if (ReportManager.instance.isReport(ReportType.UserIcon, this.customIcon))
            return UserIcon.NO_ICON;
        return this.customIcon;
    }

    public void setCustomIcon(long customIcon) {
        this.customIcon = customIcon;
    }

    public int getNextUploadTime() {
        return nextUploadTime;
    }

    public void setNextUploadTime(int nextUploadTime) {
        this.nextUploadTime = nextUploadTime;
    }

    public boolean isNeedApprove() {
        return needApprove;
    }

    public UserIcon setNeedApprove(boolean needApprove) {
        this.needApprove = needApprove;
        return this;
    }

    public long getApproveIcon() {
        return approveIcon;
    }

    public UserIcon setApproveIcon(long approveIcon) {
        this.approveIcon = approveIcon;
        return this;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public int getIconBox() {
        return iconBox;
    }

    public void setIconBox(int iconBox) {
        this.iconBox = iconBox;
    }

    public List<Integer> getTips() {
        return tips;
    }

    public void setTips(List<Integer> tips) {
        this.tips = tips;
    }

    public void addTip(int tip) {
        if (tip == 0 || this.tips.contains(tip))
            return;
        this.tips.add(tip);
    }

    public boolean removeTip(int tip) {
        return tips.remove(new Integer(tip));
    }

    public boolean hasTip(int tip) {
        return this.tips.contains(tip);
    }

}
