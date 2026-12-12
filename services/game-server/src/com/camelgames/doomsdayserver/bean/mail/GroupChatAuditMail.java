package com.camelgames.doomsdayserver.bean.mail;

import java.nio.charset.Charset;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.List;

import com.alipay.api.internal.util.StringUtils;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceGroup;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceChatMail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendAllianceGroup;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.tools.LoggerService;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_audit_group")
public class GroupChatAuditMail extends GroupChatMail {
    private static final long serialVersionUID = 8434516465609247558L;
    public static transient String EntryTableName = "mail_group_chat_audit";
    private String contentStr;
    
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();
    
    static {
    }

    public GroupChatAuditMail() {

    }
       
    /*
        // from MailBasic:
        
        this.id = m.id;
        this.userId = m.userId;
        this.sender = m.sender;
        this.receiver = m.receiver;
        this.mailType = m.mailType;
        this.sendTime = m.sendTime;
        this.titleId = m.titleId;
        this.contentId = m.contentId;
        this.reward = m.reward;
        
        // from GroupChatMail:
        
        allianceId
        topicId
        allianceShortName
        groupId
        leaveUser
        atUser
        members
        createUser
        joinUser;
        
        // what we need for log:
        
        userId
        mailType
        sendTime
        titleId
        contentId
        allianceId
        topicId
        groupId
        contentStr
     */
    public GroupChatAuditMail(UserInfo user, RPCAllianceChatMail.Request request) {
        this.setContentStr(request.content);
        this.setUserId(user.getId());
        this.setSender(user.getId());
        this.setReceiver(user.getId());
        this.setGroupId(AllianceGroup.NO_GROUP); // 全联盟邮件，group_id=0
        
        long topicId = (request.topicId == null || request.topicId == 0) ? 0 : request.topicId;
        this.setTopicId(topicId);
        long atUserId = request.atUserId == null ? UserInfo.ADMIN_USER : request.atUserId;
        this.setAtUserId(atUserId);
        this.setAllianceId(user.getAllianceId());
        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(this.getAllianceId());
        this.setAllianceShortName(alliance.getShortName());
        
        MailText contentText = TextService.instance.createMailText(MailTextType.Content, user.getLanguage(), this.getContentStr());
        this.setContent(contentText.getId());
        this.setMailType(MailType.GroupChat);
    }
    
    public GroupChatAuditMail(UserInfo user, AllianceGroup group, RPCSendAllianceGroup.Request request) {
        this.setGroupId(group.getId());
        this.setContentStr(request.msg);
        
        this.setUserId(user.getId());
        this.setSender(user.getId());
        this.setReceiver(user.getId());      

        long atUserId = request.atUserId == null ? UserInfo.ADMIN_USER : request.atUserId;
        this.setAtUserId(atUserId);
        this.setAllianceId(user.getAllianceId());
        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(this.getAllianceId());
        this.setAllianceShortName(alliance.getShortName());
        
        MailText contentText = TextService.instance.createMailText(MailTextType.Content, user.getLanguage(), this.getContentStr());
        this.setContent(contentText.getId());
        this.setMailType(MailType.GroupChat);
    }
    
    public GroupChatMail createGroupChatMail(Long receiverId, Long topicId) {
        GroupChatMail mail = new GroupChatMail();
        mail.setUserId(receiverId);
        mail.setSender(this.getUserId());
        mail.setReceiver(receiverId);
        mail.setContent(this.getContent());
        mail.setMailType(MailType.GroupChat);
        
        mail.setGroupId(this.getGroupId());
        mail.setAllianceId(this.getAllianceId());
        mail.setAllianceShortName(this.getAllianceShortName());

        mail.setTopicId(topicId);
        mail.setAtUserId(this.getAtUserId());
        return mail;
    }
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.contentStr = rs.getString("content_str");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "alliance_id", "topic_id", "alliance_short_name", "group_id",
                "leave_user", "at_user_id", "members", "create_user", "join_user",
                "content_str" };
    }

    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allianceId, this.topicId, this.allianceShortName, this.groupId, this.leaveUser, this.atUserId, GameUtility.convertListToString(this.members), this.createUser,GameUtility.convertListToString(this.joinUser),
                contentStr
                };
    }
    
    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    public String getContentStr() {
        if (StringUtils.isEmpty(contentStr)) {
            return contentStr;
        }
        try {
            return new String(Base64.getDecoder().decode(contentStr), Charset.forName("utf-8"));
        } catch (Exception e) {
            LoggerService.error("decode error! id=" + this.id, e);
            return null;
        }
    }

    public void setContentStr(String contentStr) {
        this.contentStr = Base64.getEncoder().encodeToString(contentStr.getBytes(Charset.forName("utf-8")));
    }

}
