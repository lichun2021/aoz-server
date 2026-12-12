package com.camelgames.doomsdayserver.bean.mail;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAlliVsBet;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_avs_b")
public class AlliVsBetMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AlliVsBet);
    }

    public static transient String EntryTableName = "mail_allivs_bet";

    private int betType;// 2下注失败,1撤销 0赌注结果
    private boolean win;
    private String supportStr = "";
    private String opposeStr = "";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.win = rs.getBoolean("win");
        this.betType = rs.getInt("bet_type");
        try {
            this.supportStr = URLDecoder.decode(rs.getString("support_str"), "utf8");
        } catch (Throwable e) {
        }
        try {
            this.opposeStr = URLDecoder.decode(rs.getString("oppose_str"), "utf8");
        } catch (Throwable e) {
        }
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "win", "support_str", "oppose_str", "bet_type" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        String support = "";
        try {
            support = URLEncoder.encode(this.supportStr, "utf8");
        } catch (UnsupportedEncodingException e) {
        }
        String oppose = "";
        try {
            oppose = URLEncoder.encode(this.opposeStr, "utf8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward), this.win,
                support, oppose, betType };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAlliVsBet ext = new ViewMailAlliVsBet();
        ext.betType = betType;
        if (this.betType == 0) {
            ext.win = this.win;
            ext.support = this.supportStr;
            ext.oppose = this.opposeStr;
        }
        return ext;
    }

    public boolean isWin() {
        return win;
    }

    public String getSupportStr() {
        return supportStr;
    }

    public String getOpposeStr() {
        return opposeStr;
    }

    public AlliVsBetMail setWin(boolean win) {
        this.win = win;
        return this;
    }

    public AlliVsBetMail setSupportStr(String supportStr) {
        this.supportStr = supportStr;
        return this;
    }

    public AlliVsBetMail setOpposeStr(String opposeStr) {
        this.opposeStr = opposeStr;
        return this;
    }

    public int getBetType() {
        return betType;
    }

    public AlliVsBetMail setBetType(int betType) {
        this.betType = betType;
        return this;
    }

}
