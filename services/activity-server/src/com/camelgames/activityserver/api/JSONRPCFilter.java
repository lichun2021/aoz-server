package com.camelgames.activityserver.api;

public interface JSONRPCFilter {

    public void before(JSONRequestContext context);

    public void after(JSONRequestContext context);

}
