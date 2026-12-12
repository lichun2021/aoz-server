package com.camelgames.doomsdayserver.messagepack.messages;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

import org.msgpack.util.json.JSONUnpacker;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.MyMessagePack;

public class CrossResponseMessage extends ResponseMessage {
    @MessageField(name = "inner_user_id", client = false)
    public Long userId;

    @MessageField(name = "inner_users", client = false)
    public List<Long> users;

    @MessageField(name = "br", client = false)
    public boolean isBroadcast;

    //alliBattle发送消息的时间
    @MessageField(name = "ab_send_time", client = false)
    public Long alliBattleSendTime;
    
    @MessageField(name = "msg_uuid", client = false)
    public String msgUUID;
    
    @MessageField(name = "r_send_t", client = false) //这条返回消息对应的请求消息的发送时间
    public Long requestSendTimestamp;

    public MessageBase getDeepClone() {
        JSONUnpacker unpacker = null;
        try {
            byte[] bytes = MyMessagePack.getInstance().write(this);
            return MyMessagePack.getInstance().read(new ByteArrayInputStream(bytes), this.getClass());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            if (unpacker != null) {
                try {
                    unpacker.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

}
