package com.camelgames.doomsdayserver.trans;

import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.bean.trans.TransBasic;
import com.camelgames.storage.RamCache;

/**
 * 聊天翻译后的缓存数据
 */
public class TranslateCacher {

    public static TranslateCacher instance = new TranslateCacher();

    private ConcurrentHashMap<Class<? extends TransBasic>, RamCache> cacheMap = new ConcurrentHashMap<Class<? extends TransBasic>, RamCache>();

    public <T extends TransBasic> void addToCache(final T t) {
        this.getTextCache(t.getClass()).set("" + t.getId(), t, 2 * 60 * 60 * 1000);
    }

    public <T extends TransBasic> T findText(Class<T> clazz, long id) {
        RamCache cache = this.getTextCache(clazz);
        synchronized (cache) {
            T text = (T) cache.get("" + id);
            return text;
        }
    }

    private <T extends TransBasic> RamCache getTextCache(Class<T> clazz) {
        RamCache textData = this.cacheMap.get(clazz);
        if (textData == null) {
            textData = new RamCache(clazz.getSimpleName());
            textData.setMaxCapacity(100000);
            this.cacheMap.put(clazz, textData);
        }
        return textData;
    }
}
