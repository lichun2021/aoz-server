package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.OperateMailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "OperateMailLog_")
public class OperateMailLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1l;

    public static final transient String EntryTableName = "operate_mail_log";

    private long id;
    private long userId;
    private OperateMailType cate = OperateMailType.SpaceWarRelam;
    private long warId;
    private long mailId;
    private MailType mailType = MailType.SysAnno;
    private List<Integer> reward = Lists.newArrayList();
    private int createTime = Time.nowInt();

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.cate = IdEnum.get(OperateMailType.class, rs.getInt("cate"));
        this.warId = rs.getLong("war_id");
        this.mailId = rs.getLong("mail_id");
        this.mailType = IdEnum.get(MailType.class, rs.getInt("mail_type"));
        this.reward = GameUtility.convertStringToList(rs.getString("reward"), Integer.class);
        this.createTime = rs.getInt("create_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "cate", "war_id", "mail_id", "mail_type", "reward", "create_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, cate.id(), warId, mailId, mailType.id(), GameUtility.convertListToString(this.reward), createTime };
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
        return true;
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public OperateMailType getCate() {
        return cate;
    }

    public long getWarId() {
        return warId;
    }

    public long getMailId() {
        return mailId;
    }

    public int getCreateTime() {
        return createTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setCate(OperateMailType cate) {
        this.cate = cate;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setMailId(long mailId) {
        this.mailId = mailId;
    }

    public void setCreateTime(int createTime) {
        this.createTime = createTime;
    }

    public MailType getMailType() {
        return mailType;
    }

    public List<Integer> getReward() {
        return reward;
    }

    public void setMailType(MailType mailType) {
        this.mailType = mailType;
    }

    public void setReward(List<Integer> reward) {
        this.reward = reward;
    }

}
