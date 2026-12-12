package com.camelgames.valleywarserver.rpc;


public interface RPCFilter {

    public void before(RequestContext context);

    public void after(RequestContext context);

}
