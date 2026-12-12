package com.camelgames.doomsdayserver.battlefield.world;

import com.camelgames.doomsdayserver.world.WorldEntity;
import com.camelgames.doomsdayserver.world.WorldEntityManager;
import com.camelgames.tools.ApplicationBeanFactory;

public abstract class BattleFieldWorldEntity extends WorldEntity implements WorldEntityProxy {
    public <T extends WorldEntity> T beginByTransmit(boolean readOnly) {
        return begin(readOnly);
    }

    public <T extends WorldEntity> T getSourceFromProxy() {
        return (T) getSource();
    }

    public void copyFromByProxy(WorldEntity newEntity) {
        copyFrom(newEntity);
    }

    public void rollbackFromProxy() {
        rollback();
    }

    public void commitByFroxy() {
        commit();
    }

    public boolean isServerStarted() {
        return getWorldEntityManager().isStarted();
    }

    @Override
    protected WorldEntityManager getWorldEntityManager() {
        // 需要跨服战也会用这个方法获取manager
        WorldEntityManager entityManager = (WorldEntityManager) ApplicationBeanFactory.getBean("worldEntityManager");
        return entityManager;

    }

}
