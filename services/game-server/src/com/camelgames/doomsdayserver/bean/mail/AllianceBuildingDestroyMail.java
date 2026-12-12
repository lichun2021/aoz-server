package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailDestroyAllianceBuilding;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_a_b_d")
public class AllianceBuildingDestroyMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AllianceBuildingDestroy);
    }

    public static transient String EntryTableName = "mail_alliance_building_destroy";

    private long allianceId;

    private int gid;
    private int lvl;
    private List<Long> attackers = Lists.newArrayList();
    private long playBackId;
    private long nodeId;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.allianceId = rs.getLong("alliance_id");
        this.gid = rs.getInt("gid");
        this.lvl = rs.getInt("lvl");
        this.attackers = GameUtility.convertStringToList(rs.getString("attackers"), Long.class);
        this.playBackId = rs.getLong("play_back_id");
        this.nodeId = rs.getLong("node_id");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "alliance_id", "gid", "lvl", "attackers", "play_back_id", "node_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allianceId, this.gid, this.lvl, GameUtility.convertListToString(this.attackers), this.playBackId, this.nodeId };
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

    public int getLvl() {
        return lvl;
    }

    public void setLvl(int lvl) {
        this.lvl = lvl;
    }

    public List<Long> getAttackers() {
        return attackers;
    }

    public void setAttackers(List<Long> attackers) {
        this.attackers = attackers;
    }

    public long getPlayBackId() {
        return playBackId;
    }

    public void setPlayBackId(long playBackId) {
        this.playBackId = playBackId;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailDestroyAllianceBuilding extData = new ViewMailDestroyAllianceBuilding();
        extData.playBackId = this.playBackId;
        extData.gid = this.gid;
        extData.level = this.lvl;
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(this.attackers.get(0));
        extData.attacker = ViewService.instance.createMailUserInfoView(worldUser.getId());
        if (worldUser.hasAlliance()) {
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(this.allianceId);
            extData.shortName = worldAlliance.getShortName();
        }
        extData.x = MapNode.idToX(this.nodeId);
        extData.y = MapNode.idToY(this.nodeId);

        return extData;
    }

    @Override
    public boolean isValid() {
        return WorldAllianceManager.getInstance().hasAlliance(this.allianceId);
    }
}
