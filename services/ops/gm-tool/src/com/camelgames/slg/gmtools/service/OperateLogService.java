package com.camelgames.slg.gmtools.service;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;

public class OperateLogService {

    public static OperateLogService instance;
    JdbcTemplate jdbcTemplate;

    public OperateLogService() {
        instance = this;
    }

    public void addAuditUserIcon(long applyUser,long userId,String name, int groupId,int serverId,int type,int iconId) {
       
    }

    public List<Map> queryUserOperate(String userIds,long startTime,long endTime) {
       return null;
    }
    
    public List<Map> queryMethodOperate(List<String> methods,long startTime,long endTime) {
        return null;
     }
    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

   
}
