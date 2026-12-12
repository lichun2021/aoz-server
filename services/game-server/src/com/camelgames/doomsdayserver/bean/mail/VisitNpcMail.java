package com.camelgames.doomsdayserver.bean.mail;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailVisitNpc;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "mail_visit_npc")
public class VisitNpcMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.VisitNpc);
    }

    public static transient String EntryTableName = "mail_visit_npc";

    private long nodeId;
    private long visitor;
    private int gid;
    private String res;
    private int level;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.nodeId = rs.getLong("node_id");
        this.visitor = rs.getLong("visitor");
        this.gid = rs.getInt("gid");
        this.res = rs.getString("res");
        this.level = rs.getInt("level");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "node_id", "visitor", "gid", "res", "level" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.nodeId, this.visitor, this.gid, this.res, this.level };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailVisitNpc extData = new ViewMailVisitNpc();
        UserInfo other = AccountService.instance.getUserInfo(this.visitor);
        extData.succeed = this.userId == this.visitor;
        extData.userName = other.getName();
        extData.res = this.res;
        extData.level = this.level;
        extData.gid = this.gid;
        return extData;
    }

    @Override
    public boolean isValid() {
        if (!WorldUserManager.getInstance().isLocalUser(this.visitor)) {
            return false;
        }
        UserInfo other = AccountService.instance.getUserInfo(this.visitor);
        return other != null && ! StringUtil.isNullOrTrimEmpty(this.res);
    }

    public long getNodeId() {
        return nodeId;
    }

    public long getVisitor() {
        return visitor;
    }

    public int getGid() {
        return gid;
    }

    public String getRes() {
        return res;
    }

    public int getLevel() {
        return level;
    }

    public VisitNpcMail setNodeId(long nodeId) {
        this.nodeId = nodeId;
        return this;
    }

    public VisitNpcMail setVisitor(long visitor) {
        this.visitor = visitor;
        return this;
    }

    public VisitNpcMail setGid(int gid) {
        this.gid = gid;
        return this;
    }

    public VisitNpcMail setRes(String res) {
        this.res = res;
        return this;
    }

    public VisitNpcMail setLevel(int level) {
        this.level = level;
        return this;
    }

}
