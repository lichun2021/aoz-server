package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.OpenPowerCategory;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailOpenPower;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "OpenPowerMail_")
public class OpenPowerMail extends MailBasic {

    private static final long serialVersionUID = 1L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.OpenPower);
    }

    public static transient String EntryTableName = "mail_open_power";

    private OpenPowerCategory cate = OpenPowerCategory.Task;
    private String v1 = "";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.cate = IdEnum.get(OpenPowerCategory.class, rs.getInt("cate"));
        this.v1 = rs.getString("v1");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "cate", "v1" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.cate.id(), this.v1 };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailOpenPower ext = new ViewMailOpenPower();
        ext.cate = this.cate.id();
        ext.v1 = this.v1;
        return ext;
    }

    public OpenPowerCategory getCate() {
        return cate;
    }

    public void setCate(OpenPowerCategory cate) {
        this.cate = cate;
    }

    public String getV1() {
        return v1;
    }

    public void setV1(String v1) {
        this.v1 = v1;
    }

}
