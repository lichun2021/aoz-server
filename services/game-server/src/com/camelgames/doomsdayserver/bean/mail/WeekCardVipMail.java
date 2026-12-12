package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailWeekCardVip;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "WeekCardVipMail_")
public class WeekCardVipMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.WeekCardVip);
    }

    public static transient String EntryTableName = "mail_weekcard_vip";

    private String value1 = "";
    private String value2 = "";
    private String value3 = "";
    private int cate; // 0:以前默认的 1:福利扣分邮件 2:周期失效邮件
    private String value4 = "";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.value1 = rs.getString("v1");
        this.value2 = rs.getString("v2");
        this.value3 = rs.getString("v3");
        this.cate = rs.getInt("cate");
        this.value4 = rs.getString("v4");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "v1", "v2", "v3", "cate", "v4" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.value1, this.value2, this.value3, this.cate, this.value4 };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailWeekCardVip ext = new ViewMailWeekCardVip();
        ext.cate = this.cate;
        if (this.cate == 0) {
            ext.value1 = this.value1;
            ext.value2 = this.value2;
            ext.value3 = this.value3;
            ext.value4 = this.value4;
        } else if (this.cate == 1) {
            ext.value1 = this.value1;
            ext.value2 = this.value2;
        } else if (this.cate == 2) {
            ext.value1 = this.value1;
            ext.value2 = this.value2;
        }
        return ext;
    }

    public String getValue1() {
        return value1;
    }

    public void setValue1(String value1) {
        this.value1 = value1;
    }

    public String getValue2() {
        return value2;
    }

    public void setValue2(String value2) {
        this.value2 = value2;
    }

    public String getValue3() {
        return value3;
    }

    public void setValue3(String value3) {
        this.value3 = value3;
    }

    public int getCate() {
        return cate;
    }

    public void setCate(int cate) {
        this.cate = cate;
    }

    public String getValue4() {
        return value4;
    }

    public void setValue4(String value4) {
        this.value4 = value4;
    }

}
