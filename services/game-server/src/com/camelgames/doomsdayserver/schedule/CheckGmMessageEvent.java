package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.UserGmMessage;
import com.camelgames.doomsdayserver.bean.UserGmMessageSession;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUserTalkWithGM;
import com.camelgames.doomsdayserver.service.GmMessageService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

import java.util.List;
import java.util.Map;

public class CheckGmMessageEvent extends ScheduleEvent {

    public CheckGmMessageEvent() {
        super(0);
    }

    @Override
    public void exec() {
        LoggerService.debug(this.getId() + " start...");
        try {
        	GmMessageService.instance.loadAllGmMessageSessions();
            Map<Long,List<UserGmMessage>> gmMessageMap = GmMessageService.instance.getGmMessageMap();
            for(Long userId : gmMessageMap.keySet()) {
            	List<UserGmMessage> msgs = gmMessageMap.get(userId);
            	UserGmMessageSession session = GmMessageService.instance.findSessionByUserId(userId);
            	if(session == null)
            		continue;
            	RPCUserTalkWithGM.Response response = new RPCUserTalkWithGM.Response();
            	for(UserGmMessage msg : msgs) {
            		response.messages.add(msg.toView());
            	}
            	response.status = session.getStatus();
            	response.allowUserTalk = session.getAllowUserTalk();
            	response.success = true;
            	WorldMessageManager.instance.send(userId, response);
            }
            
        } catch (Throwable e) {
            LoggerService.error(this.getId() + " error", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getName();
    }
    


}
