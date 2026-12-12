package com.camelgames.doomsdayserver.world;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.doomsdayserver.LockFailedException;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.rpc.RequestThreadFactory.RequestThread;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.rpc.RPCExceptions;

public abstract class WorldEntity {
    public static final long lockTimeout = 45000;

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

    protected WorldEntity getSource() {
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
    }

    public void delete() {
        if (!existed) {
            throw RPCExceptions.unknow();
        }
        checkWriteValidation();
        deleted = true;
        needSync();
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
        addEntityToContext(this);
        needSync();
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

    public void unlock() {
        ReentrantLock lck = source.getLock();
        if (lck != null) {
            boolean holdLock = lck.getHoldCount() > 0; //有一部分getMapNodeRead操作会create 空的MapNode,这种不需要记录unlock日志
            while (lck.getHoldCount() > 0) {
                lck.unlock();
            }
            if (holdLock) {
                String className = this.getClass().getName();
                LoggerService.debug("thread {} trans {} unlock {} {}", Thread.currentThread().getName(), getCurrentContextName(), className,
                        this.getEntityName());
            }
            RequestContext.removeHoldLock(this.getEntityName());
        }
    }

    protected String getCurrentContextName() {
        return getWorldEntityManager().getCurrentContextName();
    }

    protected void removeEntityFromContext(WorldEntity shadowEntity) {
        getWorldEntityManager().removeCacheWorldEntity(shadowEntity);
    }

    protected WorldEntity getEntityFromContext(String entityName) {
        return getWorldEntityManager().getCachedWorldEntity(entityName);
    }

    protected void addEntityToContext(WorldEntity val) {
        getWorldEntityManager().addCachedWorldEntity(val);
    }

    public boolean lock() {
        boolean gotLock = false;
        try {
            ReentrantLock lck = getLock();
            if (lck == null || lck.isHeldByCurrentThread()) {
                gotLock = true;
            } else {
                String lockInstanceName = lck.toString().replace("java.util.concurrent.locks.ReentrantLock@", "");
                LoggerService.debug("thread {} trans {} try lock {} {}", Thread.currentThread().getName(), getCurrentContextName(), this.getEntityName(), lockInstanceName);
                long t = System.currentTimeMillis();
                gotLock = lck.tryLock(lockTimeout, TimeUnit.MILLISECONDS);
                RequestContext.addLockCost(System.currentTimeMillis() - t);
                if (gotLock) {
                    LoggerService.debug("thread {} trans {} locked {} {}", Thread.currentThread().getName(), getCurrentContextName(), this.getEntityName(), lockInstanceName);
                    RequestContext.addHoldLock(this.getEntityName(), lck);
                } else {
                    LoggerService.debug("thread {} trans {} lock failed {} {}", Thread.currentThread().getName(), getCurrentContextName(), this.getEntityName(), lockInstanceName);
                }
            }
        } catch (InterruptedException e) {
            LoggerService.error(e.getMessage(), e);
        } finally {
            if (!gotLock) {
                throw new LockFailedException("thread " + Thread.currentThread().getName() + " trans " + getCurrentContextName() + " lock " + this.getEntityName() + " failed");
            }
        }
        return gotLock;
    }

    protected <T extends WorldEntity> T begin(boolean readOnly) {
        if (Thread.currentThread() instanceof RequestThread) {
            throw RPCExceptions.unknow();
        }
        if (!readOnly) {
            lock();
        }
        WorldEntity shadowEntity = getEntityFromContext(this.getEntityName());

        if (shadowEntity == null || (shadowEntity.readOnly && !readOnly)) {
            shadowEntity = copyTo();
            shadowEntity.source = this;
            shadowEntity.existed = true;
            if (shadowEntity.readOnly && !readOnly) {
                removeEntityFromContext(shadowEntity);
            }
            addEntityToContext(shadowEntity);
        }
        if (shadowEntity.readOnly) {
            shadowEntity.readOnly = readOnly;
        }

        return (T) shadowEntity;
    }

    protected void commit() {
        if (readOnly) {
            return;
        }
        try {
            checkWriteValidation();
            if (created) {
                if (!deleted) {
                    getWorldEntityManager().addEntity(this);
                }
            } else if (deleted) {
                getWorldEntityManager().removeEntity(this);
            } else if (updated) {
                getWorldEntityManager().updateEntity(this);
            }
            created = false;
            deleted = false;
            updated = false;
        } finally {
            unlock();
        }
    }

    protected WorldEntityManager getWorldEntityManager() {
        return WorldEntityManager.getCurrentWorldEntityManager();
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
