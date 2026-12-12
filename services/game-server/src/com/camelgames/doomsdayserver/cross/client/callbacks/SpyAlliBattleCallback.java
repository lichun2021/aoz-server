package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleSpy;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSpyAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMail;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleTroop;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.AlliBattleSpyService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.LoggerService;

public class SpyAlliBattleCallback extends CrossCallbackEvent {

    public static Class<RPCSpyAlliBattle.Response> clazz = RPCSpyAlliBattle.Response.class;

    private RPCSpyAlliBattle.Response response;

    @Override
    public void exec() {
        try {
//            if (this.response.empireWarId != null) {
//                spyInEmpireWar();
//                return;
//            }
            if (this.response.success) {
                UserInfo user = AccountService.instance.getUserInfo(response.userId);

                AlliBattleSpy spy = new AlliBattleSpy();
                spy.setUserId(response.innerReq.userId);
                if (response.warId != null)
                    spy.setWarId(response.warId);
                spy.setNodeId(response.innerReq.confNodeIndex);

                long enemyAllianceId = 0;
                if (response.enemyTroops != null) {
                    for (ViewAlliBattleTroop troop : response.enemyTroops) {
                        if (troop.user != null && troop.soldiers != null)
                            spy.addEnemy(troop.user.userId, troop.soldiers);
                        if (troop.user != null)
                            enemyAllianceId = troop.user.allianceId;
                    }
                }
                spy.setEnemyAlliance(enemyAllianceId);
                AlliBattleSpyService.instance.create(spy);

                // 自动分享到聊天频道
                AllianceChat spyChat = ChatService.instance.addAllianceBattleSpyMessage(user, spy.getId());
                ChatService.instance.pushAllianceChatToAlliance(spyChat);

                // 推送邮件
                ViewMail spyMail = AlliBattleSpyService.instance.createSpyMail(spy);
                if (spyMail != null)
                    AlliBattleService.instance.tryPushAlliBattleSpyMail(user.getId(), spyMail);
                
                logTransferTime(response);
            } else {
                commitToSend(this.response);
            }
        } catch (Exception e) {
            LoggerService.error("spy alli battle callback error" + e.getMessage());
        }
    }

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSpyAlliBattle.Response) message;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

//    private void spyInEmpireWar() {
//        if (this.response.success) {
//            AlliBattleSpy spy = new AlliBattleSpy();
//            spy.setUserId(response.innerReq.userId);
//            if (response.warId != null)
//                spy.setWarId(response.warId);
//            spy.setNodeId(response.innerReq.confNodeIndex);
//            spy.setEmpireWarStr(this.response.empireWarStr);
//            AlliBattleSpyService.instance.create(spy);
//
//            ViewEmpireWarSpy view = spy.getEmpireWarSpy();
//
//            UserInfo user = AccountService.instance.getUserInfo(this.response.userId);
//
//            // 处理聊天数据
//            ViewChat chat = new ViewChat();
//            chat.id = EmpireWarChatIdManager.getChatId();
//            chat.sender = new ViewUserSimple();
//            chat.sender.id = view.getSpyUser().getUserId();
//            chat.sender.name = view.getSpyUser().getUserName();
//            chat.sender.icon = view.getSpyUser().getUserSysIcon();
//            chat.sender.customIcon = view.getSpyUser().getUserCusIcon();
//            chat.sender.iconBox = view.getSpyUser().getIconBox();
//            chat.sender.allianceId = view.getSpyUser().getAllianceId();
//            if (view.getSpyUser().getAllianceId() > 0) {
//                chat.sender.allianceFullName = view.getSpyUser().getAllianceFullName();
//                chat.sender.allianceShortName = view.getSpyUser().getAllianceShortName();
//                chat.sender.allianceFlag = view.getSpyUser().getAllianceFlag();
//            }
//            chat.sender.allianceId = user.getAllianceId();
//            chat.sendTime = Time.nowInt();
//            chat.type = ViewChatType.AlliBattleSpy.id();
//            ViewBattleReportShare chatExt = new ViewBattleReportShare();
//            chatExt.shareMailId = spy.getId();
//            chatExt.shareType = BattleReportShareType.SpyAlliBattle.id();
//            chatExt.otherBuildingGid = view.getChatExtNodeId();
//            chatExt.otherUserName = view.getChatExtOtherUserName();
//            chat.extData = chatExt;
//
//            // 处理邮件数据
//            ViewMail mail = AlliBattleSpyService.instance.createSpyMail(spy);
//
//            RPCUpdateAlliBattleUserData.Response response = new RPCUpdateAlliBattleUserData.Response();
//            ViewAlliBattleUpdataUserData data = new ViewAlliBattleUpdataUserData();
//            data.chats = Lists.newArrayList();
//            data.chats.add(chat);
//            if (mail != null) {
//                data.spyResult = Lists.newArrayList();
//                data.spyResult.add(mail);
//            }
//            response.userData = data;
//            response.success = true;
//            response.sid = 0;
//            WorldMessageManager.instance.send(user.getId(), response);
//
//        } else {
//            commitToSend(this.response);
//        }
//    }

}
