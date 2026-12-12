package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.chat.AlliBattleShareReport;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.chat.TopicInfo;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarShareReprotInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossWarShareReportSnap;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.google.common.collect.Lists;

public class CrossWarShareReportCallback extends AlliBattleCallbackDefaultImpl {

    public static Class<RPCCrossWarShareReprotInfo.Response> clazz = RPCCrossWarShareReprotInfo.Response.class;

    private RPCCrossWarShareReprotInfo.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCrossWarShareReprotInfo.Response) message;
    }

    @Override
    public void exec() {
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("RPCCrossWarShareReprotInfo-res:" + response);
        }
        long userId = this.response.innerReq.userId;
        if (this.response.success && userId > 0) {
            long reportId = this.response.innerReq.reportId;
            UserInfo user = AccountService.instance.getUserInfo(userId);
            // 检查录像是否存在,不存在创建一个
            AlliBattleShareReport report = ChatService.instance.findAlliBattleShareReport(reportId);
            if (report == null) {
                report = new AlliBattleShareReport();
                report.setId(reportId);
                report.setAllianceId(this.response.innerReq.allianceId);

                ViewCrossWarShareReportSnap view = new ViewCrossWarShareReportSnap();
                view.info = this.response.info;
                view.users = Lists.newArrayList(this.response.users.values());
                view.levels = this.response.levels;
                view.frameTime = this.response.frameTime;
                view.totalTime = this.response.totalTime;
                view.warType = this.response.warType;
                report.setBattleData(view);
                ChatService.instance.create(report);
            }
            if (response.innerReq.worldTopic) {
                ItemService.instance.useItem(user, response.innerReq.useMojo, GlobalType.itemWarBroadcast.id(), ItemInfo.DefaultLevel);
                TopicInfo topic = ChatService.instance.addTopicAlliBattleReportShare(user, reportId, this.response.extData);
                ChatService.instance.pushCreateTopicMessageToWorld(topic);
            } else {
                AllianceChat chatMsg = ChatService.instance.addAllianceShareAlliBattleReport(user, reportId, this.response.extData);
                ChatService.instance.pushAllianceChatToAlliance(chatMsg);
            }
        }
        if (userId > 0) {
            WorldMessageManager.instance.send(userId, this.response);
            UserRequestSidTimeoutManager.instance.removeByUserAndSid(userId, response.sid);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.innerReq.userId;
    }

}
