package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailCrossKingdomWarReward;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_ckwreward")
public class CrossKingdomWarRewardMail extends MailBasic {

    public static final long DEFAULT_TOPIC = 0;

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.CrossKingdomWarReward);
    }

    public static transient String EntryTableName = "mail_cross_kingdom_war_reward";

    private long warId;
    private int attackServerId;
    private int defendServerId;
    private String attackStr = "";
    private String defendStr = "";
    private boolean win; // true:进攻方胜利 false:防守方胜利
    private int xp;
    private String winStr = "";
    private int serverId;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.warId = rs.getLong("war_id");
        this.attackServerId = rs.getInt("attack_server_id");
        this.defendServerId = rs.getInt("defend_server_id");
        this.attackStr = rs.getString("attack_str");
        this.defendStr = rs.getString("defend_str");
        this.win = rs.getBoolean("win");
        this.xp = rs.getInt("xp");
        this.winStr = rs.getString("win_str");
        this.serverId = rs.getInt("server_id");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "war_id", "attack_server_id", "defend_server_id", "attack_str",
                "defend_str", "win", "xp", "win_str", "server_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.warId, this.attackServerId, this.defendServerId, this.attackStr, this.defendStr, this.win, this.xp, this.winStr, this.serverId };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailCrossKingdomWarReward ext = new ViewMailCrossKingdomWarReward();
        ext.attack = this.serverId == this.attackServerId;
        ext.win = this.win;
        ext.xp = this.xp;
        ext.str1 = this.serverId == this.attackServerId ? this.defendStr : this.attackStr;
        ext.str2 = this.winStr;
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

    public CrossKingdomWarRewardMail setWarId(long warId) {
        this.warId = warId;
        return this;
    }

    public CrossKingdomWarRewardMail setAttackServerId(int attackServerId) {
        this.attackServerId = attackServerId;
        return this;
    }

    public CrossKingdomWarRewardMail setDefendServerId(int defendServerId) {
        this.defendServerId = defendServerId;
        return this;
    }

    public CrossKingdomWarRewardMail setAttackStr(String attackStr) {
        this.attackStr = attackStr;
        return this;
    }

    public CrossKingdomWarRewardMail setDefendStr(String defendStr) {
        this.defendStr = defendStr;
        return this;
    }

    public boolean isWin() {
        return win;
    }

    public int getXp() {
        return xp;
    }

    public CrossKingdomWarRewardMail setWin(boolean win) {
        this.win = win;
        return this;
    }

    public CrossKingdomWarRewardMail setXp(int xp) {
        this.xp = xp;
        return this;
    }

    public String getWinStr() {
        return winStr;
    }

    public CrossKingdomWarRewardMail setWinStr(String winStr) {
        this.winStr = winStr;
        return this;
    }

    public int getServerId() {
        return serverId;
    }

    public CrossKingdomWarRewardMail setServerId(int serverId) {
        this.serverId = serverId;
        return this;
    }

}
