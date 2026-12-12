package com.camelgames.storage.mysql;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;

import com.camelgames.storage.EntryObject;

public interface JdbcToolInterface {

    public void beginTransaction();

    public void commitTransaction();

    public void rollbakTransaction();

    public int executeUpdate(String sql, Object[] objects);

    public List<Map> getList(String sql, Object[] objects);

    public <T extends EntryObject> T findUniqueBy(final Class<T> clazz, String propertyName, Object value);

    public <T extends EntryObject> List<T> findBy(final Class<T> clasz, String propertyName, Object value);

    public <T extends EntryObject> T get(final Class<T> clazz, long id);

    public <T extends EntryObject> T save(T obj);

    public boolean delete(EntryObject obj);

    public boolean batchUpdate(List<EntryObject> dbObjects);

    public boolean update(EntryObject obj);

    public <T extends RowCallbackHandler> List<T> getList(String sql, Object[] objects, final Class<T> clazz);

    public boolean checkHeal();

    public JdbcTemplate getJdbcTemplate();

    public <T extends EntryObject> T findByColumns(final EntryObject obj, String[] condition);

}
