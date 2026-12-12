package com.camelgames;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public class IdEnum {

    @SuppressWarnings("rawtypes")
    private static Cached Cache = new Cached();

    @SuppressWarnings("unchecked")
    public static <T extends GameEnum> void check(Class<T> clazz) {
        if (Cache.co.containsKey(clazz))
            return;
        ConcurrentHashMap<Integer, T> map = new ConcurrentHashMap<Integer, T>();
        for (T t : clazz.getEnumConstants()) {
            Assertion.isFalse(map.containsKey(t.id()), "Enum %s has the same id %d", clazz.getSimpleName(), t.id());
            map.put(t.id(), t);
        }
        Cache.co.put(clazz, map);
    }

    @SuppressWarnings("unchecked")
    public static <T extends GameEnum> T get(Class<T> clazz, int id) {
        check(clazz);
        Map<Integer, T> map = ((Map<Integer, T>) Cache.co.get(clazz));
        T value = map.get(id);
        if (value != null) {
            return value;
        } else {
            Assertion.isTrue(value != null, "Enum %s doesn't contains id %d", clazz.getName(), id);
            return value;
        }
    }

    public static GameEnum tryGet(Class clazz, int id) {
        Map map = (Map) Cache.co.get(clazz);
        if (map == null) {
            check(clazz);
        }
        map = (Map) Cache.co.get(clazz);
        if (map != null) {
            return (GameEnum) map.get(id);
        }
        return null;
    }

    private final static class Cached<R extends GameEnum> {
        public ConcurrentHashMap<Class<R>, ConcurrentHashMap<Integer, R>> co = new ConcurrentHashMap<Class<R>, ConcurrentHashMap<Integer, R>>();
    }

}
