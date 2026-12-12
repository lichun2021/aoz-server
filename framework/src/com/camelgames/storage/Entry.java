package com.camelgames.storage;

public abstract class Entry {
    transient long cas;

    transient EntryStatus persistentStatus;

    public EntryStatus getPersistentStatus() {
        return persistentStatus;
    }

    public void setPersistentStatus(EntryStatus presistentStatus) {
        this.persistentStatus = presistentStatus;
    }

    public long getCas() {
        return cas;
    }

    public void setCas(long cas) {
        this.cas = cas;
    }

    public static String getEntryCachePrefix(Class clazz) {
        return "e_" + ((CacheAnnotation) clazz.getAnnotation(CacheAnnotation.class)).prefix();
    }

    public static String getEntryArrayCachePrefix(Class clazz) {
        return "ea_" + ((CacheAnnotation) clazz.getAnnotation(CacheAnnotation.class)).prefix();

    }

    public abstract int getCacheTimeout();
}
