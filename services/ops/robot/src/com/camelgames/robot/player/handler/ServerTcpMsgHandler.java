package com.camelgames.robot.player.handler;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCLogin;
import com.camelgames.robot.enums.LoginStat;
import com.camelgames.robot.msg.MsgHandler;
import com.camelgames.robot.player.PlayerActor;
import com.camelgames.robot.player.PlayerInfo;
import com.camelgames.robot.player.reqmsg.ServerTcpMsg;
import com.camelgames.rpc.RPCAction;

public class ServerTcpMsgHandler implements MsgHandler<PlayerActor, ServerTcpMsg> {
    @Override
    public void handle(PlayerActor related, ServerTcpMsg recved) throws Exception {
        PlayerInfo player = related.getPlayer();

        ResponseMessage message = recved.msg;
        player.log("tcp_rsp {}", message.toString());
        if (message.success) {
            RPCAction action = RPCAction.get(message.getAction());
            if (message.sid != null && action != null && action == RPCAction.sync && player.getTcp().isReloginSid(message.sid)) {
                action = RPCAction.relogin;
            }
            switch (action) {
                case login: {
                    RPCLogin.Response response = (RPCLogin.Response) message;
                    player.getTcp().setToken(response.token);

                    player.updateCommonResponse(response.commonResponse, true);
                    player.getStrategy().loginStat = LoginStat.LoginSuccess;

                    player.log("login success token={} mojo={}", player.getTcp().getToken(), player.getMojo());
                    System.out.println("login success token=" + player.getTcp().getToken() + " mojo=" + player.getMojo());
                    break;
                }
                case relogin: {
                    player.updateCommonResponse(message.commonResponse, true);
                    player.getStrategy().loginStat = LoginStat.Login;
                    player.log("relogin success token={} mojo={}", player.getTcp().getToken(), player.getMojo());
                    System.out.println("relogin success token=" + player.getTcp().getToken() + " mojo=" + player.getMojo());
                }
                break;
                default:
                    if (player.getStrategy().loginStat == LoginStat.LoginSuccess || player.getStrategy().loginStat == LoginStat.Login) {
                        player.updateCommonResponse(message.commonResponse, false);
                    }
                    break;
            }

//            if (player.getAlliWar().getWar() != null) {
//                player.getAlliWar().onServerTcpMsg(message);
//            }
        }

        player.getTcp().removeSid(message.sid);
    }
}
