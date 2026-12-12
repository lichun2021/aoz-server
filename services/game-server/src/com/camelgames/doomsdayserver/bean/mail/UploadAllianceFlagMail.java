package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.IconStatus;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailUploadAllianceFlag;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "a_f_mail")
public class UploadAllianceFlagMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.UploadAllianceFlag);
    }

    public static transient String EntryTableName = "mail_upload_alliance_flag";

    private long allianceId;
    private long chiefId;
    private String chiefName;
    private String flag;
    private IconStatus status = IconStatus.ApproveSuccess;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.allianceId = rs.getLong("alliance_id");
        this.chiefId = rs.getLong("chief_id");
        this.chiefName = rs.getString("chief_name");
        this.flag = rs.getString("flag");
        this.status = IdEnum.get(IconStatus.class, rs.getInt("status"));
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "alliance_id", "chief_id", "chief_name", "flag", "status" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allianceId, this.chiefId, this.chiefName, this.flag, this.status.id() };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getChiefId() {
        return chiefId;
    }

    public void setChiefId(long chiefId) {
        this.chiefId = chiefId;
    }

    public String getChiefName() {
        return chiefName;
    }

    public void setChiefName(String chiefName) {
        this.chiefName = chiefName;
    }

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    public IconStatus getStatus() {
        return status;
    }

    public UploadAllianceFlagMail setStatus(IconStatus status) {
        this.status = status;
        return this;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailUploadAllianceFlag ext = new ViewMailUploadAllianceFlag();
        ext.chiefName = this.chiefName;
        ext.status = this.status.id();
        return ext;
    }

}
