package com.camelgames.doomsdayserver.messagepack.messages.view.crossmine;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewMineNewsFeed extends MessageBase {
    @MessageField(name = "id", comments = "消息的唯一id")
    public long id;

    @MessageField(name = "t", comments = "消息发生时间")
    public int time;

    @MessageField(name = "n_t", comments = "消息类型 0表示掠夺，1表示占领")
    public int newsType;

    @MessageField(name = "a_w", comments = "进攻方是否获胜")
    public boolean attackWin;

    @MessageField(name = "a_user", comments = "进攻方信息，包含了id,名字,头像,联盟等各种用户基础信息")
    public ViewUserSimple attackUser;

    @MessageField(name = "d_user", comments = "防守方信息，包含了id,名字,头像,联盟等各种用户基础信息")
    public ViewUserSimple defendUser;

}
