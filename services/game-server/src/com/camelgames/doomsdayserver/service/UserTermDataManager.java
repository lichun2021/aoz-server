package com.camelgames.doomsdayserver.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Maps;

public class UserTermDataManager {

    public static UserTermDataManager instance = new UserTermDataManager();

    private Map<Integer, String> urlMap = Maps.newHashMap();

    private UserTermDataManager() {
    }

    public void loadFromDb() {
        try {
            final Map<Integer, String> newUrlMap = Maps.newHashMap();
            newUrlMap.put(GameLanguage.en_US.id(), "http://www.camelgames.com/privacy_policy.htm");
            JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
            dbTool.getJdbcTemplate().query("select * from user_term_url", new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    while (rs.next()) {
                        try {
                            int lang = rs.getInt("language");
                            String url = rs.getString("url").trim();
                            newUrlMap.put(lang, url);
                        } catch (Exception exp) {
                            LoggerService.error("load user_term_url error.", exp);
                        }
                    }
                    return null;
                }
            });
            urlMap = newUrlMap;
        } catch (Exception exp) {
            LoggerService.error("load user_term_url error");
        }
    }

    public String getTermUrl(GameLanguage language) {
        if (language != null && this.urlMap.containsKey(language.id())) {
            return this.urlMap.get(language.id());
        }
        return this.urlMap.get(GameLanguage.en_US.id());
    }

}
