package com.camelgames.alliancebattleserver.rpc;

import java.io.Serializable;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.ServerProtocol;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.Cache;
import com.camelgames.tools.MathUtils;

public class RPCTokenManager {
    int timeout = 30 * 60; // in seconds
    Cache cache;

    public void setTimeout(int timeout) {
        this.timeout = timeout;
    }

    public RPCTokenManager() {
    }

    public RPCToken createToken(String tokenId, Map<String, Serializable> prop) {
        RPCToken token = new RPCToken();
        token.setId(tokenId);
        if (prop != null) {
            for (Entry<String, Serializable> entry : prop.entrySet()) {
                token.setProperty(entry.getKey(), entry.getValue());
            }
        }
        addToken(token);
        return token;
    }

    public void addToken(RPCToken token) {
        Object uidValue = token.getProperty(ServerProtocol.key);
        long uid = uidValue != null ? MathUtils.parseLong(uidValue) : 0;
        LoggerService.debug("add token={} uid={} to cache", new Object[] { token.getId(), uid });
        saveToken(token);
    }

    public void saveToken(RPCToken token) {
        cache.set(token.getId(), token, timeout * 1000);
    }

    /**
     * create a token
     * 
     * @return
     */
    public RPCToken createToken(int resourceVersion) {
        String id = UUID.randomUUID().toString() + resourceVersion;
        return createToken(id, null);
    }

    /**
     * remove a token
     * 
     * @param token
     */
    public RPCToken removeToken(String tokenId) {
        if (tokenId == null) {
            return null;
        }
        RPCToken token = (RPCToken) cache.remove(tokenId);
        if (token != null) {
            Object uidValue = token.getProperty(ServerProtocol.key);
            long uid = uidValue != null ? MathUtils.parseLong(uidValue) : 0;
            LoggerService.debug("remove token={} uid={} from cache", new Object[] { token.getId(), uid });
        } else {
            LoggerService.debug("remove token={} but not find from cache", new Object[] { tokenId });
        }
        return token;
    }

    public boolean isValidToken(String tokenId) {
        RPCToken token = getToken(tokenId);
        return token != null;
    }

    public RPCToken getToken(String tokenId) {
        if (StringUtils.isEmpty(tokenId)) {
            return null;
        }
        RPCToken token = (RPCToken) cache.get(tokenId);
        return token;
    }

    public int getTimeout() {
        return timeout;
    }

    public Cache getCache() {
        return cache;
    }

    public void setCache(Cache cache) {
        this.cache = cache;
    }

}
