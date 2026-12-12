package com.camelgames.doomsdayserver.merge.tools;

import java.util.HashMap;
import java.util.Map;

import redis.clients.jedis.Jedis;

import com.camelgames.Constants;
import com.camelgames.doomsdayserver.merge.service.LoggerService;


public class RedisSource {
    String sourceName;
    Map<Thread, Jedis> jedisLocal = new HashMap<Thread, Jedis>();
    private String serverConfig;

    public RedisSource(String sourceName, String server) {
        this.sourceName = sourceName;
        this.serverConfig = server;

    }

    public String getSourceName() {
        return sourceName;
    }

    public Jedis getClient() {
        Jedis client = jedisLocal.get(Thread.currentThread());
        if (client == null) {
            create();
            client = jedisLocal.get(Thread.currentThread());
        }
        if (!client.isConnected()) {
            client.connect();
        }
        return client;
    }

    private void create() {
        if (serverConfig != null) {
            String[] configStr = serverConfig.split(":");
            LoggerService.debug("create new Redis fro Thread {}"+configStr[0]+" "+configStr[1] , Thread.currentThread().getId());
           
            jedisLocal.put(Thread.currentThread(), new Jedis(configStr[0], Integer.parseInt(configStr[1]), Constants.redis_timeout));
        }
    }
    
 }
