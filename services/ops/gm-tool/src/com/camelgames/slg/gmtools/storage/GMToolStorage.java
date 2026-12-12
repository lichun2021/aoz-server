package com.camelgames.slg.gmtools.storage;

import net.spy.memcached.internal.OperationFuture;

import org.springframework.jdbc.core.JdbcTemplate;

import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.storage.MemcachedClientFactory;

public class GMToolStorage {
    private static JdbcTemplate gmtoolJdbcTemplate = null;
    MemcachedClientFactory memcachedClientFactory;
    public static int chache_24hour = 24 * 3600;
    public static GMToolStorage instance = null;
    
    public GMToolStorage(){
        if(instance == null){
            instance = this;
        }
        
    }
    public JdbcTemplate getGmtoolJdbcTemplate() {
        return gmtoolJdbcTemplate;
    }
  
    public void setGmtoolJdbcTemplate(JdbcTemplate gmtoolJdbcTemplate) {
        GMToolStorage.gmtoolJdbcTemplate = gmtoolJdbcTemplate;
    }

    

    public MemcachedClientFactory getMemcachedClientFactory() {
        return memcachedClientFactory;
    }

    public void setMemcachedClientFactory(MemcachedClientFactory memcachedClientFactory) {
        this.memcachedClientFactory = memcachedClientFactory;
    }

    public Object getCach(String key) {
        if(memcachedClientFactory == null){
            LoggerService.logError("get cache error:memcachedClientFactory is null",new Object[]{});
            return null;
        }
        try {
            Object obj = memcachedClientFactory.getClient().get(key);
            LoggerService.debug("get cache data:"+(obj==null));
            return obj;
        } catch (Exception e) {
            LoggerService.logError("get cache error", e);
            return null;
        }
    }

    public void saveCach(String key, Object object) {
        if(memcachedClientFactory == null){
            LoggerService.logError("save cache error:memcachedClientFactory is null",new Object[]{});
            return ;
        }
        try {
            OperationFuture<Boolean>  future = memcachedClientFactory.getClient().set(key, chache_24hour, object);
                  
        } catch (Exception e) {
            LoggerService.logError("save cache error", e);
        }
    }

    public void clearCach(String key) {
        if(memcachedClientFactory == null){
            return ;
        }
        try {
            memcachedClientFactory.getClient().delete(key);
        } catch (Exception e) {
            LoggerService.logError("clear cache error", e);
        }
    }
}
