package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAlliVsApply;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_avs_k")
public class AlliVsKickMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AlliVsKick);
    }

    public static transient String EntryTableName = "mail_allivs_kick";

    private int warIndex;
    private int warGroup;
    private int maxServer;
    private int minServer;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.warIndex = rs.getInt("war_index");
        this.warGroup = rs.getInt("war_group");
        this.maxServer = rs.getInt("max_server");
        this.minServer = rs.getInt("min_server");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "war_index", "war_group", "max_server", "min_server" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.warIndex, this.warGroup, this.maxServer, this.minServer };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getWarIndex() {
        return warIndex;
    }

    public AlliVsKickMail setWarIndex(int warIndex) {
        this.warIndex = warIndex;
        return this;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAlliVsApply ext = new ViewMailAlliVsApply();
        ext.warIndex = this.warIndex;
        return ext;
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

    public AlliVsKickMail setWarGroup(int warGroup) {
        this.warGroup = warGroup;
        return this;
    }

    public AlliVsKickMail setMaxServer(int maxServer) {
        this.maxServer = maxServer;
        return this;
    }

    public AlliVsKickMail setMinServer(int minServer) {
        this.minServer = minServer;
        return this;
    }

}
