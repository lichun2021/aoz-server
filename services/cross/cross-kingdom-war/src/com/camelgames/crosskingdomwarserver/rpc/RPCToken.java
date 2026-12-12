package com.camelgames.crosskingdomwarserver.rpc;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class RPCToken implements Serializable {
    /**
	 */
    private static final long serialVersionUID = 7283122684712938800L;
    String id;
    long lastTime;
    
    Map<String, Serializable> properties = new HashMap<String, Serializable>();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;    }

    public void removeAllProperties() {
        properties.clear();
    }

    public Serializable getProperty(String key) {
        return properties.get(key);
    }
    public boolean hasProperty(String key) {
        return properties.containsKey(key);
    }

    public Serializable removeProperty(String key) {
        return properties.remove(key);
    }

    public void setProperty(String key, Serializable value) {
        properties.put(key, value);

    }

    public long getLastTime() {
        return lastTime;
    }

    public void setLastTime(long lastTime) {
        this.lastTime = lastTime;
    }
}
