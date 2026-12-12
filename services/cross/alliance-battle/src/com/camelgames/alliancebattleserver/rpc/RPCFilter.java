package com.camelgames.alliancebattleserver.rpc;


public interface RPCFilter {

    public void before(RequestContext context);

    public void after(RequestContext context);

}
