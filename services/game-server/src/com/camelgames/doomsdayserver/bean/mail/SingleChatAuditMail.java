package com.camelgames.doomsdayserver.bean.mail;

import java.nio.charset.Charset;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.List;

import com.alipay.api.internal.util.StringUtils;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.tools.LoggerService;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "c_audit_m")
public class SingleChatAuditMail extends SingleChatMail {
    private static final long serialVersionUID = 8434516465609247559L;
    public static transient String EntryTableName = "mail_single_chat_audit";
    private String contentStr;
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
    }

    public SingleChatAuditMail() {

    }

    public SingleChatAuditMail(SingleChatMail m, String contentStr) {
        this.contentId = m.contentId;
        this.id = m.id;
        this.userId = m.userId;
        this.sender = m.sender;
        this.receiver = m.receiver;
        this.mailType = m.mailType;
        this.sendTime = m.sendTime;
        this.titleId = m.titleId;
        this.contentId = m.contentId;
        this.reward = m.reward;
        this.senderInfo = m.senderInfo;
        this.receiverInfo = m.receiverInfo;
        this.setContentStr(contentStr);
    }

    public SingleChatMail createSingleChatMail() {
        SingleChatMail m = new SingleChatMail();
        m.setUserId(userId);
        m.setSender(sender);
        m.setReceiver(receiver);
        m.setMailType(mailType);
        m.setSendTime(sendTime);
        m.setTitle(titleId);
        m.setContent(contentId);
        m.setReward(reward);
        m.setSenderInfo(senderInfo);
        m.setReceiverInfo(receiverInfo);
        return m;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.contentStr = rs.getString("content_str");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "sender_info", "receiver_info",
                "content_str" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId,
                GameUtility.convertListToString(this.reward), senderInfo == null ? null : senderInfo.toString(),
                receiverInfo == null ? null : receiverInfo.toString(), contentStr };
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
