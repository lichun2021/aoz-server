package com.camelgames.alliancebattleserver.world;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.alliancebattleserver.Bootstrap;
import com.camelgames.alliancebattleserver.rpc.RequestContext;
import com.camelgames.alliancebattleserver.rpc.RequestThreadFactory.RequestThread;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.doomsdayserver.LockFailedException;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;

public abstract class WorldEntity {
    public static final long lockTimeout = 60000;

    private WorldEntity source;
    private boolean existed = false;
    private boolean created = false;
    private boolean deleted = false;
    private boolean updated = false;
    private boolean readOnly = true;

    private boolean sync = false;

    protected long id = -1;

    abstract protected WorldEntity copyTo();

    abstract protected void copyFrom(WorldEntity entity);

    abstract protected ReentrantLock getLock();

    public boolean isShadowEntity() {
        return source != null;
    }

    WorldEntity getSource() {
        return source;
    }

    public String getEntityName() {
        return getClass().getSimpleName() + id;
    }

    public void update() {
        if (!existed) {
            throw RPCExceptions.unknow();
        }
        checkWriteValidation();
        updated = true;
        if (!Bootstrap.isStarted()) {
            commit();
        }
    }

    public void delete() {
        if (!existed) {
            throw RPCExceptions.unknow();
        }

        checkWriteValidation();
        deleted = true;
        needSync();
        if (!Bootstrap.isStarted()) {
            commit();
        }
    }

    public void create() {
        if (existed) {
            throw RPCExceptions.unknow();
        }
        readOnly = false;
        source = this;
        checkWriteValidation();
        created = true;
        existed = true;
        RequestContext.addCachedWorldEntity(this);
        needSync();
        if (!Bootstrap.isStarted()) {
            commit();
        }
    }

    public void recreate() {
        deleted = false;
    }

    public boolean isCreated() {
        return created;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public boolean isUpdated() {
        return updated;
    }

    public boolean isReadOnly() {
        return readOnly;
    }

    // //先不做严格的锁,锁的对象种类太多，容易出现互锁的情况，目前只做Mapnode的锁
    public void unlock() {
        ReentrantLock lck = source.getLock();
        if (lck != null) {
            while (source.getLock().getHoldCount() > 0) {
                source.getLock().unlock();
                LoggerService.debug("thread {} trans {} unlock {} unlockTime:{}", Thread.currentThread().getName(), RequestContext.getCurrentContextName(), this.getEntityName(), Time.nowLong());
            }
        }
    }

    public boolean lock() {
        boolean gotLock = false;
        try {
            ReentrantLock lck = getLock();
            if (lck == null || lck.isHeldByCurrentThread()) {
                gotLock = true;
            } else {
                String lockInstanceName = lck.toString().replace("java.util.concurrent.locks.ReentrantLock@", "");
                LoggerService.debug("thread {} trans {} try lock {} {} lockTime:{}", Thread.currentThread().getName(), RequestContext.getCurrentContextName(), this.getEntityName(), lockInstanceName,
                        Time.nowLong());
                long t = System.currentTimeMillis();
                gotLock = lck.tryLock(lockTimeout, TimeUnit.MILLISECONDS);
                RequestContext.addLockCost(System.currentTimeMillis() - t);
                if (gotLock) {
                    LoggerService.debug("thread {} trans {} got lock {} lockTime:{}", Thread.currentThread().getName(), RequestContext.getCurrentContextName(), this.getEntityName(), Time.nowLong());
                }
            }
        } catch (InterruptedException e) {
            LoggerService.error(e.getMessage(), e);
        } finally {
            if (!gotLock) {
                throw new LockFailedException("lock" + this.getEntityName() + " trans:" + Thread.currentThread().getName() + " " + RequestContext.getCurrentContextName() + " failed");
            }
        }
        return gotLock;
    }

    <T extends WorldEntity> T begin(boolean readOnly) {
        if (Thread.currentThread() instanceof RequestThread) {
            throw RPCExceptions.unknow();
        }
        if (!readOnly) {
            lock();
        }
        WorldEntity shadowEntity = RequestContext.getCachedWorldEntity(getEntityName());

        if (shadowEntity == null || (shadowEntity.readOnly && !readOnly)) {
            shadowEntity = copyTo();
            shadowEntity.source = this;
            shadowEntity.existed = true;
            if (shadowEntity.readOnly && !readOnly) {
                RequestContext.removeCacheWorldEntity(shadowEntity);
            }
            RequestContext.addCachedWorldEntity(shadowEntity);
        }
        if (shadowEntity.readOnly) {
            shadowEntity.readOnly = readOnly;
        }

        return (T) shadowEntity;
    }

    void commit() {
        if (readOnly) {
            return;
        }
        try {
            checkWriteValidation();
            if (created) {
                if (!deleted) {
                    WorldEntityManager.instance.addEntity(this);
                }
            } else if (deleted) {
                WorldEntityManager.instance.removeEntity(this);
            } else if (updated) {
                WorldEntityManager.instance.updateEntity(this);
            }
            created = false;
            deleted = false;
            updated = false;
        } finally {
            unlock();
        }
    }

    protected void rollback() {
        if (readOnly) {
            return;
        }
        checkWriteValidation();
        unlock();
    }

    private void checkWriteValidation() {
        if (readOnly) {
            throw RPCExceptions.unknow();
        }
        if (id < 0) {
            throw RPCExceptions.unknow();
        }
        if (Thread.currentThread() instanceof RequestThread) {
            throw RPCExceptions.unknow();
        }

        if (!this.isShadowEntity()) {
            throw RPCExceptions.unknow();
        }

    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public boolean isNeedSync() {
        return sync;
    }

    public void needSync() {
        this.sync = true;
    }

    public void unSync() {
        this.sync = false;
    }
}
