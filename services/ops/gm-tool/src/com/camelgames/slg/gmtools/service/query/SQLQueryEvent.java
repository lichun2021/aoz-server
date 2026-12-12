package com.camelgames.slg.gmtools.service.query;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.slg.gmtools.thread.ScheduleCallEvent;

public class SQLQueryEvent extends ScheduleCallEvent {
    int queryId = 0;
    String queryName;
    String sql;
    JdbcTemplate jdbcTemplate;
    QueryData queryData = null;
    String serverId;

    public SQLQueryEvent(int queryId, String queryName, String sql, JdbcTemplate jdbcTemplate) {
        this.queryId = queryId;
        this.sql = sql;
        this.jdbcTemplate = jdbcTemplate;
        this.queryName = queryName;
    }

    public SQLQueryEvent(int queryId, String serverId, String queryName, String sql, JdbcTemplate jdbcTemplate) {
        this.queryId = queryId;
        this.serverId = serverId;
        this.sql = sql;
        this.jdbcTemplate = jdbcTemplate;
        this.queryName = queryName;
    }

    @Override
    public Object exec() {
        try {
            //LoggerService.debug("query queryId=" + queryId + " start from server=" + (serverId == null ? "" : serverId) + " sql=" + sql);
            LoggerService.debug("query queryId=" + queryId + " start from server=" + (serverId == null ? "" : serverId) );
            long startquery = System.currentTimeMillis();
            final List<String> colNames = new ArrayList<String>();
            final List<List<String>> dataSet = new ArrayList<List<String>>();
            jdbcTemplate.query(sql, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    ResultSetMetaData metaData = rs.getMetaData();
                    int colLen = metaData.getColumnCount();
                    for (int i = 1; i <= colLen; i++) {
                        colNames.add(metaData.getColumnLabel(i));
                    }
                    while (rs.next()) {
                        List<String> row = new ArrayList<String>();
                        for (int i = 1; i <= colLen; i++) {
                            row.add(rs.getString(i) == null ? "" : rs.getString(i));
                        }
                        dataSet.add(row);
                    }
                    return dataSet;
                }
            });
            QueryData rData = new QueryData();
            rData.colNames = colNames;
            rData.dataSet = dataSet;
            LoggerService.debug("query queryid=" + queryId + "success name={},server={} size={}  time={} start1={} start2={} ", queryName, serverId == null ? "" : serverId,
                    rData.dataSet.size(), System.currentTimeMillis() - startquery, new Date(this.getStartTime()), new Date(startquery));
           
            return rData;
        } catch (Exception e) {
            lastError = e;
            LoggerService.logError("query queryid=" + queryId + " error name=" + queryName + ",server=" + (serverId == null ? "" : serverId) + "  sql=" + sql, e);
        }
        return null;

    }

    public String getName() {
        if (queryName != null) {
            return queryName;
        } else {
            return sql;
        }
    }

}
