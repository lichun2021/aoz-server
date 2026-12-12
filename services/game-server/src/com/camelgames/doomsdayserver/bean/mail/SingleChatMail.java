package com.camelgames.doomsdayserver.bean.mail;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.msgpack.util.json.JSONUnpacker;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSingleChat;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "c_m")
public class SingleChatMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.SingleChat);
    }

    public static transient String EntryTableName = "mail_single_chat";

    protected ViewUserSimple senderInfo;
    protected ViewUserSimple receiverInfo;
    protected int emojiGid;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        try {
            JSONUnpacker unpacker = new JSONUnpacker(new ByteArrayInputStream(rs.getString("sender_info").getBytes()));
            this.senderInfo = unpacker.read(ViewUserSimple.class);
            unpacker = new JSONUnpacker(new ByteArrayInputStream(rs.getString("receiver_info").getBytes()));
            this.receiverInfo = unpacker.read(ViewUserSimple.class);
            this.emojiGid = rs.getInt("emoji");
        } catch (IOException e) {
            LoggerService.error("parse chat mail failed", e);
        }

    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "sender_info", "receiver_info", "emoji" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                senderInfo == null ? null : senderInfo.toString(), receiverInfo == null ? null : receiverInfo.toString(), emojiGid };
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "user_id" };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public ViewUserSimple getSenderInfo() {
        return senderInfo;
    }

    @Override
    public MessageBase getExtData() {
        ViewSingleChat ext = new ViewSingleChat();
        ext.isNew = true;
        ext.reciever = receiverInfo;
        if (this.emojiGid > 0) {
            ext.emoji = emojiGid;
        }
        return ext;
    }

    public ViewUserSimple getReceiverInfo() {
        return receiverInfo;
    }

    public void setReceiverInfo(ViewUserSimple receiverInfo) {
        this.receiverInfo = receiverInfo;
    }

    public void setSenderInfo(ViewUserSimple senderInfo) {
        this.senderInfo = senderInfo;
    }

    public int getEmojiGid() {
        return emojiGid;
    }

    public void setEmojiGid(int emojiGid) {
        this.emojiGid = emojiGid;
    }
    
}
