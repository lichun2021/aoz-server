package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailCreateAllianceFlag;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_c_alli_flag")
public class CreateAllianceFlagMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AllianceFlagCreate);
    }

    public static transient String EntryTableName = "mail_create_alliance_flag";

    private long allianceId;
    private long nodeId;
    private int gid;
    private int level;
    private long creatorId;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.allianceId = rs.getLong("alliance_id");
        this.nodeId = rs.getLong("node_id");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("lvl");
        this.creatorId = rs.getLong("creator_id");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "alliance_id", "node_id", "gid", "lvl", "creator_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allianceId, this.nodeId, this.gid, this.level, this.creatorId };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    @Override
    public MessageBase getExtData() {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(this.creatorId);

        ViewMailCreateAllianceFlag extData = new ViewMailCreateAllianceFlag();
        extData.name = worldUser.getName();
        extData.x = MapNode.idToX(this.nodeId);
        extData.y = MapNode.idToY(this.nodeId);
        return extData;
    }

    @Override
    public boolean isValid() {
        if (!WorldUserManager.getInstance().isLocalUser(this.creatorId)) {
            return false;
        }
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(this.creatorId);
        return worldUser != null;
    }

    public long getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(long creatorId) {
        this.creatorId = creatorId;
    }

}
