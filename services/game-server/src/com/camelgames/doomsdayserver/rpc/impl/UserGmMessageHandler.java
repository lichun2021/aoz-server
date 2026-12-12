package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserGmMessage;
import com.camelgames.doomsdayserver.bean.UserGmMessageSession;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCheckGmSessionStatus;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCloseGmMsg;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateUserGmMsg;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUserTalkWithGM;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUserGmMessage;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.GmMessageService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;

@RPCAnnotation
public class UserGmMessageHandler {

    @RPCMethodAnnotation
    public RPCUserTalkWithGM.Response talkWithGm(RequestContext context, RPCUserTalkWithGM.Request request) {
        UserInfo user = context.getUser();

        UserGmMessage msg = new UserGmMessage();
        msg.setUserId(user.getId());
        msg.setGm(0);
        msg.setRead(0);
        msg.setMessage(GameUtility.encodeStr(request.message));
        msg.setSendTime(Time.nowLong());
        GmMessageService.instance.createMessage(msg);

        RPCUserTalkWithGM.Response resp = new RPCUserTalkWithGM.Response();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCUpdateUserGmMsg.Response updateUserGmMsg(RequestContext context, RPCUpdateUserGmMsg.Request request) {
        UserInfo user = context.getUser();

        List<Long> msgIds = request.ids;
        List<UserGmMessage> msgs = GmMessageService.instance.getGmMessageMap().get(user.getId());
        List<ViewUserGmMessage> resMsgs = Lists.newArrayList();
        if(msgs != null) {
        	for(UserGmMessage msg : msgs) {
        		if(msgIds.contains(msg.getId())) {
        			msg.setRead(1);
        			GmMessageService.instance.updateMessage(msg);
        			resMsgs.add(msg.toView());
        		}
        	}
        }

        RPCUpdateUserGmMsg.Response resp = new RPCUpdateUserGmMsg.Response();
        resp.messages = resMsgs;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCCheckGmSessionStatus.Response updateUserGmMsgStatus(RequestContext context, RPCCheckGmSessionStatus.Request request) {
        UserInfo user = context.getUser();
        
        int status = 0;
        int allowUserTalk = 0;
        UserGmMessageSession session = GmMessageService.instance.findSessionByUserId(user.getId());
        
        RPCCheckGmSessionStatus.Response response = new RPCCheckGmSessionStatus.Response();
        if(session != null) {
        	status = session.getStatus();
        	allowUserTalk = session.getAllowUserTalk();
        }
        
        response.status = status;
        response.allowUserTalk = allowUserTalk;
        return response;
    }

    @RPCMethodAnnotation
    public void closeGMMsg(RequestContext context, RPCCloseGmMsg.Request request) {
        UserInfo user = context.getUser();
        GmMessageService.instance.closeSession(user.getId());
    }
}
