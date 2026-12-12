package com.camelgames.doomsdayserver.bean.mail;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.msgpack.util.json.JSONUnpacker;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mod_c_m")
public class ModChatMail extends MailBasic {
    private static final long serialVersionUID = -1125148152539263376L;
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.ModChat);
    }

    public static transient String EntryTableName = "mod_chat_mail";
    protected ViewUserSimple senderInfo;
    protected ViewUserSimple receiverInfo;
    protected boolean isSenderMod;
    protected boolean isReceiverMod;

    public ModChatMail() {

    }

    public ModChatMail(ModChatMail mail) {
        this.contentId = mail.contentId;
        this.mailType = mail.mailType;
        this.receiver = mail.receiver;
        this.receiverInfo = mail.receiverInfo;
        this.reward = mail.reward;
        this.sender = mail.sender;
        this.senderInfo = mail.senderInfo;
        this.titleId = mail.titleId;
        this.userId = mail.userId;
        this.isSenderMod = mail.isSenderMod;
        this.isReceiverMod = mail.isReceiverMod;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.isSenderMod = rs.getBoolean("is_sender_mod");
        this.isReceiverMod = rs.getBoolean("is_receiver_mod");
        try {
            JSONUnpacker unpacker = new JSONUnpacker(new ByteArrayInputStream(rs.getString("sender_info").getBytes()));
            this.senderInfo = unpacker.read(ViewUserSimple.class);
            unpacker = new JSONUnpacker(new ByteArrayInputStream(rs.getString("receiver_info").getBytes()));
            this.receiverInfo = unpacker.read(ViewUserSimple.class);
        } catch (IOException e) {
            LoggerService.error("parse chat mail failed", e);
        }

    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "sender_info", "receiver_info","is_sender_mod",
                "is_receiver_mod" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                senderInfo == null ? null : senderInfo.toString(), receiverInfo == null ? null : receiverInfo.toString(), isSenderMod, isReceiverMod };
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
        return receiverInfo;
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

    public boolean isSenderMod() {
        return isSenderMod;
    }

    public void setSenderMod(boolean isSenderMod) {
        this.isSenderMod = isSenderMod;
    }

    public boolean isReceiverMod() {
        return isReceiverMod;
    }

    public void setReceiverMod(boolean isReceiverMod) {
        this.isReceiverMod = isReceiverMod;
    }
    
    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
    
    

}
