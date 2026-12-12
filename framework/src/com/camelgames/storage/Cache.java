package com.camelgames.storage;

/**
 * Cache tool, support to cache data into storage
 * 
 * 
 */
public interface Cache {
    /**
     * cache a object
     * 
     * @param s
     *            key
     * @param obj
     *            object
     */
    public abstract Object set(String s, Object obj);

    /**
     * cache a object in a limit time
     * 
     * @param s
     *            key
     * @param obj
     *            object
     * @param hitPoint
     *            milliseconds
     */
    public abstract Object set(String s, Object obj, long hitPoint);

    /**
     * get a cached object
     * 
     * @param s
     *            key
     * @return
     */
    public abstract Object get(String s);

    public abstract Object get(String s, boolean refreshHitPoint);

    /**
     * remove a cached object
     * 
     * @param s
     */
    public abstract Object remove(String s);

}
