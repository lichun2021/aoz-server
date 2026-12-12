package com.camelgames.robot.enums;

import com.camelgames.robot.player.reqmsg.SessionClosed;

public enum LoginStat {
    
    PrepareLoginInfo, // 准备登录所需的测试数据
    
    WaitConnectSSO, // 第一步:即将调用单点获取authkey, serverId, serverIp信息

    WaitLogin, // 第二步:即将建立tcp连接,即将发送login请求

    WaitLoginTcpResponse, // 第三步:已经发送login请求,等待服务器的login请求返回

    LoginSuccess, // 第四步:服务器login请求返回后,初始化钻石,buff等各种数据

    Login, // 第五步:登录成功,可以发送各种tcp消息

    SessionClosed, // session断开,等待重连
}
