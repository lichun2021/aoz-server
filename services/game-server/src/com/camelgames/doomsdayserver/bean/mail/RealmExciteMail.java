package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.RealmExciteCate;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailRealmExcite;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "RealmExciteMail_")
public class RealmExciteMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.RealmExcite);
    }

    public static transient String EntryTableName = "mail_realm_excite";

    private RealmExciteCate cate = RealmExciteCate.startTip;
    private String v1 = "";
    private String v2 = "";
    private String v3 = "";
    private String v4 = "";
    private String v5 = "";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.cate = IdEnum.get(RealmExciteCate.class, rs.getInt("cate"));
        this.v1 = rs.getString("v1");
        this.v2 = rs.getString("v2");
        this.v3 = rs.getString("v3");
        this.v4 = rs.getString("v4");
        this.v5 = rs.getString("v5");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "cate", "v1", "v2", "v3", "v4", "v5" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward), this.cate
                .id(), this.v1, this.v2, this.v3, this.v4, this.v5 };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailRealmExcite view = new ViewMailRealmExcite();
        view.cate = this.cate.id();
        view.v1 = this.v1;
        view.v2 = this.v2;
        view.v3 = this.v3;
        view.v4 = this.v4;
        view.v5 = this.v5;
        return view;
    }

    public RealmExciteCate getCate() {
        return cate;
    }

    public void setCate(RealmExciteCate cate) {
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

}