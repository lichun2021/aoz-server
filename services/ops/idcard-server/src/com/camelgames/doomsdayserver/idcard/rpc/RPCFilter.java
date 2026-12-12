package com.camelgames.doomsdayserver.idcard.rpc;

public interface RPCFilter {

    public void before(RequestContext context);

    public void after(RequestContext context);

}
