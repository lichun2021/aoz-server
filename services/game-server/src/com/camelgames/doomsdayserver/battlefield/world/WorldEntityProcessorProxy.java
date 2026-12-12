package com.camelgames.doomsdayserver.battlefield.world;

import com.camelgames.doomsdayserver.world.WorldEntity;
import com.camelgames.doomsdayserver.world.WorldEntityManager;
import com.camelgames.doomsdayserver.world.WorldEntityProcessor;

public abstract class WorldEntityProcessorProxy<T extends WorldEntity> extends WorldEntityProcessor<T> {

    // worldEntityManager
    protected WorldEntityManager worldEntityManager;

    public WorldEntityProcessorProxy(WorldEntityManager worldEntityManager) {
        this.worldEntityManager = worldEntityManager;
    }

    public WorldEntityManager getWorldEntityManager() {
        return worldEntityManager;
    }

    public void setWorldEntityManager(WorldEntityManager worldEntityManager) {
        this.worldEntityManager = worldEntityManager;
    }

    public T getByProxy(long id) {
        return get(id);
    }

    protected void addByProxy(T t) {
        add(t);
    }

    protected void updateByProxy(T t) {
        update(t);
    }

    protected void deleteByProxy(T t) {
        delete(t);
    }

    protected String getCurrentContextName() {
        return worldEntityManager.getCurrentContextName();
    }

    protected void removeEntityFromContext(WorldEntity shadowEntity) {
        worldEntityManager.removeCacheWorldEntity(shadowEntity);
    }

    protected WorldEntity getEntityFromContext(String entityName) {
        return worldEntityManager.getCachedWorldEntity(entityName);
    }

    protected void addEntityToContext(WorldEntity val) {
        worldEntityManager.addCachedWorldEntity(val);
    }

}
