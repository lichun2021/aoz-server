package com.camelgames.doomsdayserver.antibot.rpc;

public interface RPCFilter {

    public void before(RequestContext context);

    public void after(RequestContext context);

}
