package com.camelgames.doomsdayserver.battlefield.world;

import com.camelgames.doomsdayserver.world.WorldEntity;

public interface WorldEntityProxy {
    public void copyFromByProxy(WorldEntity newEntity);

    public void rollbackFromProxy();

    public void commitByFroxy();

    public <T extends WorldEntity> T getSourceFromProxy();

    public <T extends WorldEntity> T beginByTransmit(boolean readOnly);

}
