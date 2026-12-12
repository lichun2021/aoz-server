package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newPortfolioActivities.RPCDecorateChrisTreeMsg;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class ShowDecorateChriTreeEvent extends ScheduleEvent {
    int useGid; 
    int giveGid;
    int giveGidLv;
    String userName;
    Long userId;
    
    public ShowDecorateChriTreeEvent(int useGid, int giveGid, int giveGidLv, Long userId,String userName) {
        this.userName = userName;
        this.useGid = useGid;
        this.giveGid = giveGid;
        this.giveGidLv = giveGidLv;
        this.userId = userId;
    }

    @Override
    public void exec() {
     
        RPCDecorateChrisTreeMsg.Response response = new RPCDecorateChrisTreeMsg.Response();
            response.success = true;
            response.sid = 0;
            response.useGid = this.useGid;
            response.giveGid = this.giveGid;
            response.giveGidLv = this.giveGidLv;
            response.userName = this.userName;
            response.tips = TickerNoticeType.DecorateChrisTree.id()+"";
            
            List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
            for (long userId : allUser) {
                WorldMessageManager.instance.send(userId, response);
            }
            
        
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }

}
