package com.camelgames.slg.gmtools.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.storage.GMToolStorage;

public class VisibleGMtoolItemEditService {
    public static VisibleGMtoolItemEditService instance;

    static JdbcTemplate jdbcTemplate;

    public static final String visible_type_activity = "activity";
    public static final String visible_type_item = "item";

    public VisibleGMtoolItemEditService() {
        instance = this;
    }

    public Map getVisibleConfig() {
        Map visibleConfigs = new HashMap();
        List<Integer> activityTypeGids = getVisibleActivitys();
        visibleConfigs.put(GMToolServerProtocol.activity, activityTypeGids);
        List<Integer> itemTypeGids = getVisibleItemGids();
        visibleConfigs.put(GMToolServerProtocol.item, itemTypeGids);
        return visibleConfigs;
    }

    public List<Integer> getVisibleItemGids() {
        String config = getVisibleConfig(visible_type_item);
        List<Integer> visibleItemTypes = getIntegerListFromString(config);
        return visibleItemTypes;
    }

    public List<Integer> getVisibleActivitys() {
        String config = getVisibleConfig(visible_type_activity);
        List<Integer> visibleActivityTypes = getIntegerListFromString(config);
        return visibleActivityTypes;
    }

    public void saveVisibleItemGids(String itemGidsStr) {
        saveVisibleConfig(itemGidsStr, visible_type_item);
    }

    public void saveVisibleActivityTypes(String activityTypesStr) {
        saveVisibleConfig(activityTypesStr, visible_type_activity);
    }

    private List<Integer> getIntegerListFromString(String configStr) {
        List<Integer> configs = new ArrayList<Integer>();
        if (!StringUtils.isEmpty(configStr)) {
            String[] itemIdsStr = StringUtils.split(configStr, GMToolServerProtocol.joinSpliter);
            for (String itemIdStr : itemIdsStr) {
                configs.add(Integer.valueOf(itemIdStr));
            }
        }
        return configs;
    }

    private String getConfigStrFromIntegerList(int[] configIds) {
        String configStr = StringUtils.join(ArrayUtils.toObject(configIds) , GMToolServerProtocol.joinSpliter);
        return configStr;
    }

    private String getVisibleConfig(String configType) {
        JdbcTemplate jdbcTemplate = GMToolStorage.instance.getGmtoolJdbcTemplate();
        String config = (String) jdbcTemplate.query("select config from visible_config where type = ?", new Object[] { configType }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                String config = "";
                while (rs.next()) {
                    config = rs.getString("config");
                }
                return config;
            }
        });

        return config;
    }

    private void saveVisibleConfig(String configStr, String configType) {
        JdbcTemplate jdbcTemplate = GMToolStorage.instance.getGmtoolJdbcTemplate();
        int configCount = jdbcTemplate.queryForInt("select count(*) from visible_config where type = ?", new Object[] { configType });
        if (configCount == 0) {
            addConfig(configStr, configType);
        } else {
            updateConfig(configStr, configType);
        }
    }

    private void addConfig(String configStr, String configType) {
        JdbcTemplate jdbcTemplate = GMToolStorage.instance.getGmtoolJdbcTemplate();
        jdbcTemplate.update("insert into visible_config (type,config) values(?,?)", new Object[] { configType, configStr });
    }

    private void updateConfig(String configStr, String configType) {
        JdbcTemplate jdbcTemplate = GMToolStorage.instance.getGmtoolJdbcTemplate();
        jdbcTemplate.update("update visible_config set config = ? where type = ?", new Object[] { configStr, configType });
    }
    
    public static JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public static void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        VisibleGMtoolItemEditService.jdbcTemplate = jdbcTemplate;
    }
}
