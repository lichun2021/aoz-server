package com.camelgames.expeditionwarserver.rpc;


public interface RPCFilter {

    public void before(RequestContext context);

    public void after(RequestContext context);

}
