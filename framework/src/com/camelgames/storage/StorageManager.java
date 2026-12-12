package com.camelgames.storage;

import java.io.Serializable;
import java.util.List;

public interface StorageManager {
    public <T extends EntryObject> T get(Class<? extends EntryObject> clazz, long ownerId);

    public boolean create(EntryObject entry);

    public boolean delete(EntryObject entry);

    public boolean update(EntryObject entry);

    public <T extends EntryObject> List<T> query(Class<? extends EntryObject> clazz, long ownerId);

    public void removeCache(Class<? extends EntryObject> clazz, long ownerId);

    public Serializable getCache(String key);

    public void putCache(String key, Serializable obj);

    public void putCache(String key, Serializable obj, int timeout);

    public void removeCache(String key);

    public void beginTransaction();

    public void commitTransaction() throws Exception;

    public void rollTransaction();

    public List<Long> getUserAllIds(long userId);

    public String getUserChannel(long userId);
}
