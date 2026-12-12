package com.camelgames.storage.mysql;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import net.spy.memcached.MemcachedClient;

import com.camelgames.storage.Context;
import com.camelgames.storage.DBSelector;
import com.camelgames.storage.EntryObject;

public class DistributedMysqlStorageProvider extends MysqlStorageProvider {
    protected ThreadLocal<MysqlTransaction> currentTrans = new ThreadLocal<MysqlTransaction>();

    public JdbcDBTool getEntryObjectDBTool(Class clazz, long ownerId) {
        JdbcDBTool jdbcDBTool = getDBToolByOwnerId(clazz, ownerId);
        if (jdbcDBTool == null) {
            throw new RuntimeException("class " + clazz.getSimpleName() + " owner " + ownerId);
        }
        addActiveDBTool(jdbcDBTool);
        return jdbcDBTool;
    }

    public void addActiveDBTool(JdbcDBTool jdbcDBTool) {
        Transaction trans = (Transaction) currentTrans.get();
        Set<JdbcDBTool> activingJdbcToolMap = trans.activingJdbcToolMap;

        if (activingJdbcToolMap != null && !activingJdbcToolMap.contains(jdbcDBTool)) {
            activingJdbcToolMap.add(jdbcDBTool);
            startDBToolConnection(jdbcDBTool);
        }
    }

    public MysqlTransaction getCurrentTransaction() {
        return currentTrans.get();
    }

    public void setCurrentTransaction(MysqlTransaction transaction) {
        currentTrans.set(transaction);
    }

    @Override
    public void beginTransaction(Context context) {
        if (currentTrans.get() != null) {
            return;
        }
        currentTrans.set(new Transaction(context));
        currentTrans.get().begin();
        return;

    }

    protected class Transaction implements MysqlTransaction {
        Map<EntryObject, DBSelector> updateDBObjects = new LinkedHashMap<EntryObject, DBSelector>();
        Set<JdbcDBTool> activingJdbcToolMap = new HashSet<JdbcDBTool>();
        Map<Long, MemcachedClient> activingMemcachedClientMap = new HashMap<Long, MemcachedClient>();
        Context context;

        public Transaction(Context context) {
            this.context = context;
        }

        @Override
        public void addUpdateDBObjects(EntryObject obj, DBSelector dbSelector) {
            if (!updateDBObjects.containsKey(obj)) {
                updateDBObjects.put(obj, dbSelector);
            }
        }

        @Override
        public void clear() {
            updateDBObjects.clear();
            updateDBObjects = null;
            activingJdbcToolMap.clear();
            activingJdbcToolMap = null;
            activingMemcachedClientMap.clear();
            activingMemcachedClientMap = null;
        }

        @Override
        public void begin() {

        }

        @Override
        public void commit() {
            Map<JdbcDBTool, List<EntryObject>> updateDBObjectMap = new HashMap<JdbcDBTool, List<EntryObject>>();

            for (EntryObject entryObject : updateDBObjects.keySet()) {
                DBSelector dbSelector = updateDBObjects.get(entryObject);
                if (entryObject.getOwners().length > 1 && dbSelector != null) {
                    throw new RuntimeException(entryObject.getClass().getSimpleName());
                }
                for (Long ownerId : entryObject.getOwners()) {
                    JdbcDBTool jdbcDbTool = dbSelector == null ? getEntryObjectDBTool(entryObject.getClass(), ownerId) : getEntryObjectDBTool(dbSelector.clazz, dbSelector.id);
                    List<EntryObject> objects = updateDBObjectMap.get(jdbcDbTool);
                    if (objects == null) {
                        objects = new ArrayList<EntryObject>();
                        updateDBObjectMap.put(jdbcDbTool, objects);
                    }
                    objects.add(entryObject);
                }
            }
            for (Entry<JdbcDBTool, List<EntryObject>> entryItem : updateDBObjectMap.entrySet()) {
                entryItem.getKey().batchUpdate(entryItem.getValue());
                entryItem.getValue().clear();
            }
            updateDBObjectMap.clear();
            updateDBObjectMap = null;
            if (!disableMemcache) {
                flush();
            }
            for (JdbcDBTool dbTool : activingJdbcToolMap) {
                commitDBToolConnection(dbTool);
            }
            clear();
        }

        @Override
        public void rollBack() {
            for (JdbcDBTool dbTool : activingJdbcToolMap) {
                rollbackDBToolConnection(dbTool);
            }
            clear();
        }

        @Override
        public Context getContext() {
            return context;
        }
    }
}
