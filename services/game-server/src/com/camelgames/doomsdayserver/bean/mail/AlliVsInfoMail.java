package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAlliVsInfo;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_avs_i")
public class AlliVsInfoMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AlliVsInfo);
    }

    private int noticeType; // 0:开启 1:取消 2:32强公布结果 3:公布最终结果
    private int warIndex;
    private String winner = "";
    private int warGroup;
    private int maxServer;
    private int minServer;

    public static transient String EntryTableName = "mail_allivs_info";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.noticeType = rs.getInt("notice_type");
        this.warIndex = rs.getInt("war_index");
        this.winner = rs.getString("winner");
        this.warGroup = rs.getInt("war_group");
        this.maxServer = rs.getInt("max_server");
        this.minServer = rs.getInt("min_server");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "notice_type", "war_index", "winner", "war_group", "max_server",
                "min_server" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.noticeType, this.warIndex, this.winner, this.warGroup, this.maxServer, this.minServer };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAlliVsInfo ext = new ViewMailAlliVsInfo();
        ext.noticeType = noticeType;
        ext.warIndex = this.warIndex;
        if (this.noticeType == 3) {
            ext.winner = winner;
        }
        ext.maxServer = this.maxServer;
        ext.minServer = this.minServer;
        return ext;
    }

    public int getNoticeType() {
        return noticeType;
    }

    public AlliVsInfoMail setNoticeType(int noticeType) {
        this.noticeType = noticeType;
        return this;
    }

    public int getWarIndex() {
        return warIndex;
    }

    public String getWinner() {
        return winner;
    }

    public AlliVsInfoMail setWarIndex(int warIndex) {
        this.warIndex = warIndex;
        return this;
    }

    public AlliVsInfoMail setWinner(String winner) {
        this.winner = winner;
        return this;
    }

    public int getWarGroup() {
        return warGroup;
    }

    public int getMaxServer() {
        return maxServer;
    }

    public int getMinServer() {
        return minServer;
    }

    public AlliVsInfoMail setWarGroup(int warGroup) {
        this.warGroup = warGroup;
        return this;
    }

    public AlliVsInfoMail setMaxServer(int maxServer) {
        this.maxServer = maxServer;
        return this;
    }

    public AlliVsInfoMail setMinServer(int minServer) {
        this.minServer = minServer;
        return this;
    }

}
