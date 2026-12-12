package com.camelgames.doomsdayserver.merge.tools;

import java.util.List;

import com.camelgames.doomsdayserver.merge.service.LoggerService;

import redis.clients.jedis.PipelineBlock;

public class RedisUtils {
    public static void copyBatchCommand(RedisSource redisTarget, final List<RedisCommandObj> list) {
        redisTarget.getClient().pipelined(new PipelineBlock() {
            @Override
            public void execute() {
                for (RedisCommandObj obj : list) {
                    if (obj == null) {
                        continue;
                    }
                    if (obj.type == RedisCommandType.ZADD) {
                        zadd(obj.key, obj.value, obj.member);
                    } else if (obj.type == RedisCommandType.SADD) {
                        sadd(obj.key, obj.strValue);
                    } else if (obj.type == RedisCommandType.HSET) {
                        hset(obj.key, obj.member, obj.strValue);
                    }

                }
            }
        });
    }

    public enum RedisCommandType {
        ZADD, SADD, HSET
    }

    public static class RedisCommandObj {

        RedisCommandType type;
        String key;
        Double value;
        String member;
        String strValue;

        public static RedisCommandObj createZaddCommand(String key, Double value, String member) {
            if (key == null || member == null || value == null) {
                LoggerService.error("create redis zadd cmd error key={} value={} member={}", new Object[] { key, value, member });
                return null;
            }
            RedisCommandObj obj = new RedisCommandObj();
            obj.type = RedisCommandType.ZADD;
            obj.key = key;
            obj.value = value;
            obj.member = member;
            return obj;
        }

        public static RedisCommandObj createHsetCommand(String key, String member, String value) {
            if (key == null || member == null || value == null) {
                LoggerService.error("create redis hset cmd error key={} value={} member={}", new Object[] { key, value, member });
                return null;
            }
            RedisCommandObj obj = new RedisCommandObj();
            obj.key = key;
            obj.type = RedisCommandType.HSET;
            obj.strValue = value;
            obj.member = member;
            return obj;
        }

        public static RedisCommandObj createsaddCommand(String key, String value) {
            if (key == null || value == null) {
                LoggerService.error("create redis sadd cmd error key={} value={} ", new Object[] { key, value });
                return null;
            }
            RedisCommandObj obj = new RedisCommandObj();
            obj.key = key;
            obj.type = RedisCommandType.SADD;
            obj.strValue = value;
            return obj;
        }

    }

}
