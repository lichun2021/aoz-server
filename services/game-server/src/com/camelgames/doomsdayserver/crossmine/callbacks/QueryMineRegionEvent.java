package com.camelgames.doomsdayserver.crossmine.callbacks;

import com.camelgames.doomsdayserver.crossmine.CrossMineDataManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCQueryMineRegion;

public class QueryMineRegionEvent extends CrossMineCallbackEvent {

    public static Class<RPCQueryMineRegion.Response> clazz = RPCQueryMineRegion.Response.class;

    private RPCQueryMineRegion.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCQueryMineRegion.Response) message;
    }

    @Override
    public void exec() {
        this.response.newsFeed = CrossMineDataManager.instance.queryNewsFeedView(this.response.userId, 0);
        this.commitToSend(this.response);
    }
}
