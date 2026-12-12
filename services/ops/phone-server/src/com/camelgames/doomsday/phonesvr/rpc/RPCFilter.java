package com.camelgames.doomsday.phonesvr.rpc;

public interface RPCFilter {

    public void before(RequestContext context);

    public void after(RequestContext context);

}
