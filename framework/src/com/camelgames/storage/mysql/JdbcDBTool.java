package com.camelgames.storage.mysql;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.SqlObject;
import com.camelgames.storage.ValueHolder;
import com.camelgames.tools.LoggerService;

public class JdbcDBTool {

    JdbcTemplate jdbcTemplate;
    long showLogCounter = 0;

    public void beginTransaction() {
        javax.sql.DataSource source = jdbcTemplate.getDataSource();
        if (TransactionSynchronizationManager.hasResource(source)) {
            throw new IllegalStateException("Data source already bound");
        }
        Connection connection = null;
        try {
            connection = source.getConnection();
            if (connection.getAutoCommit()) connection.setAutoCommit(false);
            if (connection.getTransactionIsolation() != Connection.TRANSACTION_READ_COMMITTED) {
                connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            }
            TransactionSynchronizationManager.bindResource(source,new ConnectionHolder(connection));
            connection = null; // Ownership passes to commit/rollback only after binding.
        } catch (Exception failure) {
            throw new IllegalStateException("Cannot start transaction", failure);
        } finally {
            if (connection != null) {
                try { connection.close(); }
                catch (Exception closeFailure) { LoggerService.error("Cannot close unbound connection", closeFailure); }
            }
        }
    }

    public void commitTransaction() {
        ConnectionHolder connectionHolder = (ConnectionHolder) TransactionSynchronizationManager.getResource(jdbcTemplate.getDataSource());
        try {

            connectionHolder.getConnection().commit();
        } catch (Exception e1) {
            LoggerService.error("commit failed", e1);
            throw new RuntimeException(e1);
        } finally {
            try {
                connectionHolder.getConnection().close();
                connectionHolder.released();
            } catch (Exception e) {
                LoggerService.error("close conn failed", e);
            }
            TransactionSynchronizationManager.unbindResource(jdbcTemplate.getDataSource());
        }
    }

    public void rollbackTransaction() {
        ConnectionHolder connectionHolder = (ConnectionHolder) TransactionSynchronizationManager.getResource(jdbcTemplate.getDataSource());
        if (connectionHolder != null) {
            try {
                connectionHolder.getConnection().rollback();
            } catch (Exception e1) {
                LoggerService.error("rollback failed after commit failed", e1);
                throw new RuntimeException(e1);
            } finally {
                try {
                    connectionHolder.getConnection().close();
                    connectionHolder.released();
                } catch (Exception e) {
                    LoggerService.error("close conn failed", e);
                }
                TransactionSynchronizationManager.unbindResource(jdbcTemplate.getDataSource());
            }
        }
    }

    public int executeUpdate(String sql, Object[] objects) {
        return jdbcTemplate.update(sql, objects);
    }

    public List<Map> getList(String sql, Object[] objects) {
        List<Map> list = (List<Map>) jdbcTemplate.queryForList(sql, objects);
        return list;
    }

    public <T extends EntryObject> T findUniqueBy(final Class<T> clazz, String propertyName, Object value) {
        String sql = MysqlStorageProvider.getPreparedSqlGet(clazz);
        sql = sql.substring(0, sql.indexOf(" where ")) + " where " + propertyName + " = ?";

        final ValueHolder<T> valueHolder = new ValueHolder<T>();
        jdbcTemplate.query(sql, new Object[] { value }, new RowCallbackHandler() {
            @Override
            public void processRow(ResultSet rs) throws SQLException {
                try {
                    T entryObj = (T) clazz.getConstructor(new Class[] {}).newInstance(new Object[] {});
                    ((SqlObject) entryObj).processRow(rs);
                    valueHolder.set((T) entryObj);
                } catch (Exception e) {
                    LoggerService.error("db get failed", e);
                    throw new RuntimeException(e);
                }
            }

        });
        return valueHolder.get();
    }

    public <T extends EntryObject> List<T> findAll(final Class<T> clasz) {
        String sql = MysqlStorageProvider.getPreparedSqlGet(clasz);
        sql = sql.substring(0, sql.indexOf(" where "));
        return queryList(sql, clasz, new Object[0]);
    }

    public <T extends EntryObject> List<T> queryList(String sql, final Class<T> clasz, Object[] values) {
        List<T> list = (List<T>) jdbcTemplate.query(sql, values, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<T> list = new ArrayList<T>();
                while (rs.next()) {
                    T entryObj = null;
                    try {
                        entryObj = (T) clasz.getConstructor(new Class[] {}).newInstance(new Object[] {});
                    } catch (Exception e) {
                        LoggerService.error("db get failed", e);
                        throw new RuntimeException(e);
                    }
                    ((SqlObject) entryObj).processRow(rs);
                    list.add(entryObj);
                }
                return list;
            }
        });
        return list;
    }

    public <T extends EntryObject> List<T> findBy(final Class<T> clasz, String[] propertyNames, Object[] values) {
        String sql = MysqlStorageProvider.getPreparedSqlGet(clasz);
        StringBuilder sb = new StringBuilder(sql.substring(0, sql.indexOf(" where ")));
        sb.append(" where ");

        for (int i = 0; i < propertyNames.length; i++) {
            String propertyName = propertyNames[i];
            sb.append(propertyName).append(" = ").append("?");
            if (i != propertyNames.length - 1) {
                sb.append(" and ");
            }
        }
        sql = sb.toString();
        return queryList(sql, clasz, values);
    }

    public <T extends EntryObject> List<T> findBy(final Class<T> clasz, String propertyName, Object value) {
        return findBy(clasz, new String[] { propertyName }, new Object[] { value });
    }

    public <T extends EntryObject> T get(final Class<T> clazz, long id) {
        final ValueHolder<T> valueHolder = new ValueHolder<T>();
        String sql = MysqlStorageProvider.getPreparedSqlGet(clazz);
        jdbcTemplate.query(sql, new Object[] { id }, new RowCallbackHandler() {
            @Override
            public void processRow(ResultSet rs) throws SQLException {
                try {
                    T entryObj = (T) clazz.getConstructor(new Class[] {}).newInstance(new Object[] {});
                    ((SqlObject) entryObj).processRow(rs);
                    valueHolder.set((T) entryObj);

                } catch (Exception e) {
                    LoggerService.error("db get failed", e);
                    throw new RuntimeException(e);
                }
            }
        });
        return (T) valueHolder.get();
    }

    public <T extends EntryObject> T save(T obj) {
        long time = System.currentTimeMillis();
        String sql = MysqlStorageProvider.getPreparedSqlInsert(obj.getClass());
        long oldId = obj.getEntryObjectId();

        jdbcTemplate.update(sql, ((SqlObject) obj).getEntryColunmValues());
        if (oldId == 0) {
            long id = (Long) jdbcTemplate.queryForLong("SELECT LAST_INSERT_ID()");
            obj.setEntryObjectId(id);
        }

        LoggerService.performanceLog("sql({}) time({})", sql, (System.currentTimeMillis() - time));
        return (T) obj;

    }

    public boolean delete(EntryObject obj) {
        long time = System.currentTimeMillis();
        String sql = MysqlStorageProvider.getPreparedSqlDelete(obj.getClass());

        int num = jdbcTemplate.update(sql, new Object[] { obj.getEntryObjectId() });
        LoggerService.performanceLog("sql({}) time({})", sql, (System.currentTimeMillis() - time));
        return num > 0;
    }

    public boolean batchUpdate(List<EntryObject> dbObjects) {
        long time = System.currentTimeMillis();
        if (dbObjects.size() == 0) {
            return true;
        }
        Collections.sort(dbObjects, new Comparator<EntryObject>() {
            @Override
            public int compare(EntryObject o1, EntryObject o2) {
                String k1 = o1.getEntryTableName() + o1.getEntryObjectId();
                String k2 = o2.getEntryTableName() + o2.getEntryObjectId();
                return k1.compareTo(k2);
            }

        });
        List<String> sqlList = new ArrayList<String>();
        for (EntryObject obj : dbObjects) {
            String sql = MysqlStorageProvider.getSqlUpdate(obj);
            if (sql == null) {
                continue;
            }
            sqlList.add(sql);
        }
        if (sqlList.size() == 0) {
            return true;
        }
        try {
            jdbcTemplate.batchUpdate(sqlList.toArray(new String[0]));
        } catch (Exception e) {
            LoggerService.error("sql error ({})", new Object[] { StringUtils.join(sqlList, ";") });
            throw new RuntimeException(e);
        }

        LoggerService.logUpdateSql("sql({}) time({})", StringUtils.join(sqlList, ";"), System.currentTimeMillis() - time);
        return true;
    }

    public boolean update(EntryObject obj) {
        String sql = MysqlStorageProvider.getPreparedSqlUpdate(obj.getClass());
        Object[] params = ArrayUtils.add(((SqlObject) obj).getEntryColunmValues(), obj.getEntryObjectId());
        return jdbcTemplate.update(sql, params) > 0;

    }

    public <T extends RowCallbackHandler> List<T> getList(String sql, Object[] objects, final Class<T> clazz) {
        long time = System.currentTimeMillis();
        List<T> list = (List<T>) jdbcTemplate.query(sql, objects, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<T> list = new ArrayList<T>();
                while (rs.next()) {
                    T entryObj = null;
                    try {
                        entryObj = (T) clazz.getConstructor(new Class[] {}).newInstance(new Object[] {});
                    } catch (Exception e) {
                        e.printStackTrace();
                        throw new RuntimeException(e);
                    }
                    entryObj.processRow(rs);
                    list.add(entryObj);
                }
                return list;
            }
        });
        LoggerService.trace("sql({}) time({})", sql, System.currentTimeMillis() - time);
        return list;
    }

    public boolean checkHeal() {
        return jdbcTemplate.queryForInt("select 1") == 1;
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /********************************************/

}
