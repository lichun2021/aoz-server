package com.camelgames.doomsdayserver.bean.mail;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAlliVsStage;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "mail_avs_s")
public class AlliVsStageMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AlliVsStage);
    }

    public static transient String EntryTableName = "mail_allivs_stage";

    private int warIndex;
    private boolean promoted;
    private int stage;// 32,16,8,4,2,1
    private String lostStr;
    private String winStr;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.warIndex = rs.getInt("war_index");
        this.promoted = rs.getBoolean("promoted");
        this.stage = rs.getInt("stage");
        try {
            this.lostStr = URLDecoder.decode(rs.getString("lost_str"), "utf8");
        } catch (Throwable e) {
        }
        try {
            this.winStr = URLDecoder.decode(rs.getString("win_str"), "utf8");
        } catch (Throwable e) {
        }
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "war_index", "promoted", "stage", "lost_str", "win_str" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        String lost = "";
        try {
            lost = URLEncoder.encode(this.lostStr, "utf8");
        } catch (UnsupportedEncodingException e) {
        }
        String win = "";
        try {
            win = URLEncoder.encode(this.winStr, "utf8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.warIndex, this.promoted, this.stage, lost, win };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAlliVsStage ext = new ViewMailAlliVsStage();
        ext.warIndex = this.warIndex;
        ext.promoted = this.promoted;
        ext.stage = this.stage;
        ext.lostStr = this.lostStr;
        if (! StringUtil.isNullOrTrimEmpty(this.winStr.trim())) {
            ext.winStr = this.winStr;
        }
        return ext;
    }

    public boolean isPromoted() {
        return promoted;
    }

    public int getStage() {
        return stage;
    }

    public String getLostStr() {
        return lostStr;
    }

    public String getWinStr() {
        return winStr;
    }

    public AlliVsStageMail setPromoted(boolean promoted) {
        this.promoted = promoted;
        return this;
    }

    public AlliVsStageMail setStage(int stage) {
        this.stage = stage;
        return this;
    }

    public AlliVsStageMail setLostStr(String lostStr) {
        this.lostStr = lostStr;
        return this;
    }

    public AlliVsStageMail setWinStr(String winStr) {
        this.winStr = winStr;
        return this;
    }

    public int getWarIndex() {
        return warIndex;
    }

    public AlliVsStageMail setWarIndex(int warIndex) {
        this.warIndex = warIndex;
        return this;
    }

}
