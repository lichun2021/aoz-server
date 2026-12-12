package com.camelgames.storage;

import java.io.Externalizable;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectOutput;
import java.util.ArrayList;
import java.util.List;

public class EntryArray extends Entry implements Externalizable {
    List<EntryObject> array;
    transient long ownerId;
    transient String cachePrefix;
    transient int timeout = 0;

    public EntryArray() {

    }

    public EntryArray(Class<? extends EntryObject> clazz) {
        timeout = clazz.getAnnotation(CacheAnnotation.class).timeout();
    }

    public List<EntryObject> getArray() {
        return array;
    }

    public void setArray(List<EntryObject> array) {
        this.array = array;
    }

    @Override
    public void writeExternal(ObjectOutput out) throws IOException {
        out.writeObject(array.toArray(new EntryObject[0]));
    }

    @Override
    public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException {
        EntryObject[] a = (EntryObject[]) in.readObject();
        array = new ArrayList<EntryObject>();
        for (EntryObject entryObject : a) {
            array.add(entryObject);
        }
    }

    public String getCachePrefix() {
        return cachePrefix;
    }

    public void setCachePrefix(String cachePrefix) {
        this.cachePrefix = cachePrefix;
    }

    public long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(long ownerId) {
        this.ownerId = ownerId;
    }

    @Override
    public int getCacheTimeout() {
        if (timeout == 0 && array != null && array.size() > 0) {
            return array.get(0).getClass().getAnnotation(CacheAnnotation.class).timeout();
        } else {
            return timeout;
        }
    }
}
