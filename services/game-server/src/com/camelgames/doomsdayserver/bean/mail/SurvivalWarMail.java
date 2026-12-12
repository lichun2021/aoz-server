package com.camelgames.doomsdayserver.bean.mail;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.SurvivalMailCate;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailSurvivalWar;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "SurvivalWarMail_")
public class SurvivalWarMail extends MailBasic {
    private static final long serialVersionUID = 1L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.SurvivalWar);
        ValidateTypes.add(MailType.SurvivalWarPayRewardMail);
    }

    public static transient String EntryTableName = "mail_survival_war";

    private SurvivalMailCate cate = SurvivalMailCate.SeasonStart;
    private String v1 = "";
    private String v2 = "";
    private String v3 = "";
    private String v4 = "";
    private String v5 = "";
    private String v6 = "";
    private String v7 = "";
    private String v8 = "";
    private String v9 = "";
    private String v10 = "";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.cate = IdEnum.get(SurvivalMailCate.class, rs.getInt("cate"));
        this.v1 = rs.getString("v1");
        this.v2 = rs.getString("v2");
        this.v3 = rs.getString("v3");
        this.v4 = rs.getString("v4");
        this.v5 = rs.getString("v5");
        this.v6 = rs.getString("v6");
        this.v7 = rs.getString("v7");
        this.v8 = rs.getString("v8");
        this.v9 = rs.getString("v9");
        this.v10 = rs.getString("v10");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "cate", "v1", "v2", "v3", "v4", "v5", "v6", "v7", "v8", "v9", "v10" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward), this.cate
                .id(), this.v1, this.v2, this.v3, this.v4, this.v5, this.v6, this.v7, this.v8, this.v9, this.v10 };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailSurvivalWar view = new ViewMailSurvivalWar();
        view.category = this.cate.id();
        if (! Strings.isNullOrEmpty(this.v1)) {
            view.v1 = this.v1;
        }
        if (!Strings.isNullOrEmpty(this.v2)) {
            view.v2 = this.v2;
        }
        if (!Strings.isNullOrEmpty(this.v3)) {
            view.v3 = this.v3;
        }
        if (!Strings.isNullOrEmpty(this.v4)) {
            view.v4 = this.v4;
        }
        if (!Strings.isNullOrEmpty(this.v5)) {
            view.v5 = this.v5;
        }
        if (!Strings.isNullOrEmpty(this.v6)) {
            view.v6 = this.v6;
        }
        if (!Strings.isNullOrEmpty(this.v7)) {
            view.v7 = this.v7;
        }
        if (!Strings.isNullOrEmpty(this.v8)) {
            view.v8 = this.v8;
        }
        if (!Strings.isNullOrEmpty(this.v9)) {
            view.v9 = this.v9;
        }
        if (!Strings.isNullOrEmpty(this.v10)) {
            view.v10 = this.v10;
        }
        return view;
    }

    public SurvivalMailCate getCate() {
        return cate;
    }

    public void setCate(SurvivalMailCate cate) {
        this.cate = cate;
    }

    public String getV1() {
        return v1;
    }

    public void setV1(String v1) {
        this.v1 = v1;
    }

    public String getV2() {
        return v2;
    }

    public void setV2(String v2) {
        this.v2 = v2;
    }

    public String getV3() {
        return v3;
    }

    public void setV3(String v3) {
        this.v3 = v3;
    }

    public String getV4() {
        return v4;
    }

    public void setV4(String v4) {
        this.v4 = v4;
    }

    public String getV5() {
        return v5;
    }

    public void setV5(String v5) {
        this.v5 = v5;
    }

    public String getV6() {
        return v6;
    }

    public void setV6(String v6) {
        this.v6 = v6;
    }

    public String getV7() {
        return v7;
    }

    public void setV7(String v7) {
        this.v7 = v7;
    }

    public String getV8() {
        return v8;
    }

    public void setV8(String v8) {
        this.v8 = v8;
    }

    public String getV9() {
        return v9;
    }

    public void setV9(String v9) {
        this.v9 = v9;
    }

    public String getV10() {
        return v10;
    }

    public void setV10(String v10) {
        this.v10 = v10;
    }
}
