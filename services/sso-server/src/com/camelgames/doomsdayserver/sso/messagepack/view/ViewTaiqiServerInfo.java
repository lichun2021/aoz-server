package com.camelgames.doomsdayserver.sso.messagepack.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewTaiqiServerInfo extends MessageBase {
    @MessageField(name = "server_id")
    public int serverId;

    /*
    public static final int STATUS_OK = 1; // 正常
    public static final int STATUS_MAINTAIN = -1; // 维护中
    //TODO: 后面根据需要再加New/Hot之类的标志位
    */
    @MessageField(name = "status")
    public int status;

    @MessageField(name = "user")
    public ViewUserSimple user;

    //用来辅助进行排序的字段，如果这个服有玩家账号，那么取值是最后一次登录时间，否则为空，内部辅助字段，不需要传给客户端
    public Long lastLoginTime;
}