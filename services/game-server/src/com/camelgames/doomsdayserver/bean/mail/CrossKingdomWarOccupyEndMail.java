package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailCrossKingdomWarOccupyEnd;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_ckwreset")
public class CrossKingdomWarOccupyEndMail extends MailBasic {

    public static final long DEFAULT_TOPIC = 0;

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.CrossKingdomWarOccupyEnd);
    }

    public static transient String EntryTableName = "mail_cross_kingdom_war_occupy_end";

    private int occupyType; // 情况1:0 情况2:1
    private String occupierStr = "";// 王国缩写
    private String alliStr = "";
    private String enemyStr = "";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.occupyType = rs.getInt("occupy_type");
        this.occupierStr = rs.getString("occupier_str");
        this.alliStr = rs.getString("alli_str");
        this.enemyStr = rs.getString("enemy_str");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "occupy_type", "occupier_str", "alli_str", "enemy_str" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.occupyType, this.occupierStr, this.alliStr, this.enemyStr };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailCrossKingdomWarOccupyEnd ext = new ViewMailCrossKingdomWarOccupyEnd();
        ext.occupyType = this.occupyType;
        ext.str1 = this.occupierStr;
        if (this.occupyType == 1) {
            ext.str2 = this.alliStr;
            ext.str3 = this.enemyStr;
        }
        return ext;
    }

    public int getOccupyType() {
        return occupyType;
    }

    public String getOccupierStr() {
        return occupierStr;
    }

    public String getAlliStr() {
        return alliStr;
    }

    public String getEnemyStr() {
        return enemyStr;
    }

    public CrossKingdomWarOccupyEndMail setOccupyType(int occupyType) {
        this.occupyType = occupyType;
        return this;
    }

    public CrossKingdomWarOccupyEndMail setOccupierStr(String occupierStr) {
        this.occupierStr = occupierStr;
        return this;
    }

    public CrossKingdomWarOccupyEndMail setAlliStr(String alliStr) {
        this.alliStr = alliStr;
        return this;
    }

    public CrossKingdomWarOccupyEndMail setEnemyStr(String enemyStr) {
        this.enemyStr = enemyStr;
        return this;
    }

}
