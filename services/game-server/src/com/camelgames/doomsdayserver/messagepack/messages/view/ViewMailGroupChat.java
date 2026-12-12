package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailGroupChat extends MessageBase {

    @MessageField(name = "group_id")
    public long groupId; // 组ID 或 联盟ID

    @MessageField(name = "is_group")
    public boolean isGroup = false; // 是否是组聊天

    @MessageField(name = "tid")
    public long topicId;

    @MessageField(name = "leave_u")
    public String leaveUser;

    @MessageField(name = "group_name")
    public String groupName;

    @MessageField(name = "create_u")
    public String createUser;

    @MessageField(name = "join_u")
    public String joinUser;

    @MessageField(name = "at_user")
    public String atUserName;

    @MessageField(name = "closed")
    public Boolean closed;

    @MessageField(name = "emoji")
    public Integer emoji;
}
