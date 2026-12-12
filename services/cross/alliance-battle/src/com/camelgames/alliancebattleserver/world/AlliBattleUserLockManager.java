package com.camelgames.alliancebattleserver.world;

import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import com.camelgames.alliancebattleserver.service.LoggerService;

public class AlliBattleUserLockManager extends WorldEntityProcessor<AlliBattleUserLock> {
    public static AlliBattleUserLockManager instance;

    ConcurrentMap<Long, AlliBattleUserLock> lockMap = new ConcurrentHashMap<Long, AlliBattleUserLock>();

    public AlliBattleUserLockManager() {
        instance = this;
    }

    public void lockUsers(Long... userArr) {
        Arrays.sort(userArr);
        for (Long uid : userArr) {
            lockUser(uid);
        }
    }

    private void lockUser(long userId) {
        AlliBattleUserLock lock = getWriteLockUser(userId);
        if (lock == null) {
            // throw RPCExceptions.error(RPCErrorType.ErrorDataError, "get userlock error userId:%s", userId);

            LoggerService.error("get userlock error userId:{}", userId);
        }
    }

    public void tryTocreateUserLock(long userId) {
        AlliBattleUserLock lock = getWriteLockUser(userId);
        if (lock == null) {
            lock = new AlliBattleUserLock(userId);
            lock.create();
        }
    }

    private AlliBattleUserLock getWriteLockUser(long userId) {
        AlliBattleUserLock userLock = WorldEntityManager.instance.getEntity(AlliBattleUserLock.class, userId);
        if (userLock == null) {
            return null;
        } else {
            return userLock.begin(false);
        }

    }

    @Override
    protected AlliBattleUserLock get(long id) {
        return lockMap.get(id);
    }

    @Override
    protected void add(AlliBattleUserLock t) {
        lockMap.put(t.getUserId(), t);

    }

    @Override
    protected void update(AlliBattleUserLock t) {
        lockMap.put(t.getUserId(), t);
    }

    @Override
    protected void delete(AlliBattleUserLock t) {
        lockMap.remove(t.getUserId());

    }

}
