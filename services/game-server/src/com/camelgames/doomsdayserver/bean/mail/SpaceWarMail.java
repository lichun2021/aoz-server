package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.SpaceWarNoticeType;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailSTWar;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_space_war")
public class SpaceWarMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.STWar);
    }

    public static transient String EntryTableName = "mail_space_war";

    private long warId;
    private int attackServerId;
    private int defendServerId;
    private String attackStr = "";
    private String defendStr = "";
    private SpaceWarNoticeType noticeType = SpaceWarNoticeType.Declare;
    private long startTime;
    private int cityLevel;
    private boolean win;
    private int rank;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.warId = rs.getLong("war_id");
        this.attackServerId = rs.getInt("attack_server_id");
        this.defendServerId = rs.getInt("defend_server_id");
        this.attackStr = rs.getString("attack_str");
        this.defendStr = rs.getString("defend_str");
        this.noticeType = IdEnum.get(SpaceWarNoticeType.class, rs.getInt("notice_type"));
        this.startTime = rs.getLong("start_time");
        this.cityLevel = rs.getInt("city_level");
        this.win = rs.getBoolean("win");
        this.rank = rs.getInt("rank");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "war_id", "attack_server_id", "defend_server_id", "attack_str",
                "defend_str", "notice_type", "start_time", "city_level", "win", "`rank`" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.warId, this.attackServerId, this.defendServerId, this.attackStr, this.defendStr, this.noticeType.id(), this.startTime, this.cityLevel, this.win, this.rank };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailSTWar ext = new ViewMailSTWar();
        ext.type = this.noticeType.id();
        ext.serverStr = ConstantConfig.server_id == this.attackServerId ? this.defendStr : this.attackStr;
        switch (this.noticeType) {
        case Declare:
            ext.value1 = (int) (this.startTime / Time.Second);
            break;
        case Remind:
            ext.value1 = this.cityLevel;
            break;
        case RelamRank:
            ext.value1 = this.win ? 1 : 0;
            break;
        case UserRank:
            ext.value1 = this.rank;
            break;
        case AlliRank:
            ext.value1 = this.rank;
            break;
        }
        return ext;
    }

    public long getWarId() {
        return warId;
    }

    public int getAttackServerId() {
        return attackServerId;
    }

    public int getDefendServerId() {
        return defendServerId;
    }

    public String getAttackStr() {
        return attackStr;
    }

    public String getDefendStr() {
        return defendStr;
    }

    public SpaceWarNoticeType getNoticeType() {
        return noticeType;
    }

    public long getStartTime() {
        return startTime;
    }

    public int getCityLevel() {
        return cityLevel;
    }

    public boolean isWin() {
        return win;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setAttackServerId(int attackServerId) {
        this.attackServerId = attackServerId;
    }

    public void setDefendServerId(int defendServerId) {
        this.defendServerId = defendServerId;
    }

    public void setAttackStr(String attackStr) {
        this.attackStr = attackStr;
    }

    public void setDefendStr(String defendStr) {
        this.defendStr = defendStr;
    }

    public void setNoticeType(SpaceWarNoticeType noticeType) {
        this.noticeType = noticeType;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public void setCityLevel(int cityLevel) {
        this.cityLevel = cityLevel;
    }

    public void setWin(boolean win) {
        this.win = win;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

}
