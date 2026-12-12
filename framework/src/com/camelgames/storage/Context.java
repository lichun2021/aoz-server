package com.camelgames.storage;

import java.util.Map;

public interface Context {

    public abstract void begin();

    public abstract void end();

    public abstract void fail();

    public abstract Map<String, Entry> getCache();

}