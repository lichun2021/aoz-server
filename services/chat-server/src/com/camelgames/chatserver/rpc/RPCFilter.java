package com.camelgames.chatserver.rpc;


public interface RPCFilter {

    public void before(RequestContext context);

    public void after(RequestContext context);

}
