package com.camelgames.doomsdayserver.bean.mail;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceGroup;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailGroupChat;
import com.camelgames.doomsdayserver.service.AllianceGroupService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.tools.ServerUtility;
import com.google.common.collect.Lists;
import net.spy.memcached.util.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * 先判断是否是group
 * 
 * 1.groupId = 0 联盟全体邮件
 * 
 * 2.groupId !=0 联盟聊天组邮件
 * 
 */
@CacheAnnotation(prefix = "mail_group")
public class GroupChatMail extends MailBasic {

    public static final long DEFAULT_TOPIC = 0;

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.GroupChat);
    }

    public static transient String EntryTableName = "mail_group_chat";

    protected long allianceId;

    protected long topicId = DEFAULT_TOPIC;

    protected String allianceShortName = "";

    protected long groupId = AllianceGroup.NO_GROUP;

    protected long leaveUser;

    protected long atUserId;

    protected long createUser;

    protected List<Long> members = Lists.newArrayList();

    protected List<Long> joinUser = Lists.newArrayList();
    
    protected int emojiGid;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.allianceId = rs.getLong("alliance_id");
        this.topicId = rs.getLong("topic_id");
        this.allianceShortName = rs.getString("alliance_short_name");
        this.groupId = rs.getLong("group_id");
        this.leaveUser = rs.getLong("leave_user");
        this.atUserId = rs.getLong("at_user_id");
        this.members = GameUtility.convertStringToList(rs.getString("members"), Long.class);
        this.createUser = rs.getLong("create_user");
        this.joinUser = GameUtility.convertStringToList(rs.getString("join_user"), Long.class);
        this.emojiGid = rs.getInt("emoji");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "alliance_id", "topic_id", "alliance_short_name", "group_id",
                "leave_user", "at_user_id", "members", "create_user", "join_user", "emoji" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allianceId, this.topicId, this.allianceShortName, this.groupId, this.leaveUser, this.atUserId, GameUtility.convertListToString(this.members), this.createUser,
                GameUtility.convertListToString(this.joinUser), this.emojiGid };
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

    public long getTopicId() {
        return topicId;
    }

    public void setTopicId(long topicId) {
        this.topicId = topicId;
    }

    public String getAllianceShortName() {
        return allianceShortName;
    }

    public void setAllianceShortName(String allianceShortName) {
        this.allianceShortName = allianceShortName;
    }

    public long getGroupId() {
        return groupId;
    }

    public long getLeaveUser() {
        return leaveUser;
    }

    public void setGroupId(long groupId) {
        this.groupId = groupId;
    }

    public void setLeaveUser(long leaveUser) {
        this.leaveUser = leaveUser;
    }

    public long getAtUserId() {
        return atUserId;
    }

    public void setAtUserId(long atUserId) {
        this.atUserId = atUserId;
    }

    public long getCreateUser() {
        return createUser;
    }

    public List<Long> getMembers() {
        return members;
    }

    public void setCreateUser(long createUser) {
        this.createUser = createUser;
    }

    public void setMembers(List<Long> members) {
        this.members = members;
    }

    public List<Long> getJoinUser() {
        return joinUser;
    }

    public void setJoinUser(List<Long> joinUser) {
        this.joinUser = joinUser;
    }

    public int getEmojiGid() {
        return emojiGid;
    }

    public void setEmojiGid(int emojiGid) {
        this.emojiGid = emojiGid;
    }

    @Override
    public ViewUserSimple getSenderInfo() {
        if (this.sender == UserInfo.ADMIN_USER) {
            return null;
        }
        if (!WorldUserManager.getInstance().isLocalUser(sender)) {
            return null;
        }
        ViewUserSimple view = ViewService.instance.createSimplestUserInfoView(sender);
        if (view != null) {
            view.allianceId = this.allianceId;
            view.allianceShortName = WorldAllianceManager.getInstance().getAllianceRead(this.allianceId).getShortName();
            AllianceMember member = AllianceService.instance.getAllianceMember(allianceId, sender);
            if (member != null) {
                view.allianceRank = member.getRank();
            }
        }
        return view;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailGroupChat extData = new ViewMailGroupChat();
        if (this.groupId == AllianceGroup.NO_GROUP) {
            extData.isGroup = false;
            extData.groupId = this.allianceId;
            extData.topicId = this.topicId == DEFAULT_TOPIC ? this.id : this.topicId;
        } else {
            extData.isGroup = true;
            extData.groupId = this.groupId;

            AllianceGroup group = AllianceGroupService.instance.findById(this.allianceId, this.groupId);
            if (this.createUser != UserInfo.ADMIN_USER) {
                extData.createUser = this.getCreateUserName();

                if (this.members.size() > 0)
                    extData.joinUser = this.getMembersName();
                if (this.joinUser.size() > 0)
                    extData.joinUser = this.getJoinUserName();
            }
            if (this.leaveUser != UserInfo.ADMIN_USER) {
                extData.leaveUser = this.getLeaveUserName();
            }

            extData.groupName = group.getName();

            if (group.getMembers().size() < 2)
                extData.closed = true;
        }

        if (this.atUserId != UserInfo.ADMIN_USER  && WorldUserManager.getInstance().isLocalUser(this.atUserId)) {
            WorldUser atUser = WorldUserManager.getInstance().getUserRead(this.atUserId);
            if (atUser != null)
                extData.atUserName = atUser.getName();
        }
        if (this.emojiGid > 0) {
            extData.emoji = this.emojiGid;
        }
        return extData;
    }

    public boolean isValid() {
        if (!WorldUserManager.getInstance().isLocalUser(this.userId)) {
            return false;
        }
        if (!WorldAllianceManager.getInstance().hasAlliance(this.allianceId)) {
            return false;
        }
        boolean valid = false;
        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(this.allianceId);
        if (alliance != null) {
            if (this.groupId == AllianceGroup.NO_GROUP) {
                valid = true;
            } else {
                valid = AllianceGroupService.instance.findById(this.allianceId, this.groupId) != null;
            }
        }
        if (valid) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(this.userId);
            valid = worldUser != null;
        }
        return valid;
    }

    public String getMembersName() {
        List<String> list = Lists.newArrayList();
        for (long member : this.members) {
            if (member != this.createUser) {
                WorldUser user = null;
                if (WorldUserManager.getInstance().isLocalUser(member)) {
                    user = WorldUserManager.getInstance().getUserRead(member);
                }
                list.add(user == null ? ServerUtility.createDefaultUserName(member) : user.getName());
            }
        }
        String str = StringUtils.join(list, ",");
        if (str.endsWith(","))
            str = str.substring(0, str.length() - 1);
        return str;
    }

    public String getCreateUserName() {
        WorldUser user = null;
        if (WorldUserManager.getInstance().isLocalUser(createUser)) {
            user = WorldUserManager.getInstance().getUserRead(createUser);
        }
        return user == null ? ServerUtility.createDefaultUserName(this.createUser) : user.getName();
    }

    public String getJoinUserName() {
        List<String> list = Lists.newArrayList();
        for (long member : this.joinUser) {
            if (member != this.createUser) {
                WorldUser user = null;
                if (WorldUserManager.getInstance().isLocalUser(member)) {
                    user = WorldUserManager.getInstance().getUserRead(member);
                }
                list.add(user == null ? ServerUtility.createDefaultUserName(member) : user.getName());
            }
        }
        String str = StringUtils.join(list, ",");
        if (str.endsWith(","))
            str = str.substring(0, str.length() - 1);
        return str;
    }

    public String getLeaveUserName() {
        WorldUser user = null;
        if (WorldUserManager.getInstance().isLocalUser(leaveUser)) {
            user = WorldUserManager.getInstance().getUserRead(leaveUser);
        }
        return user == null ? ServerUtility.createDefaultUserName(this.leaveUser) : user.getName();
    }

}
