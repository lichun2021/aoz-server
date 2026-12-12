package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserGmMessage;
import com.camelgames.doomsdayserver.bean.UserGmMessageSession;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUserGmSession;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class GmMessageService {

    public static GmMessageService instance;

    protected GameStorageManager storageManager;
    
    List<UserGmMessageSession> gmMessageSessions = Lists.newArrayList();
    Map<Long,List<UserGmMessage>> gmMessageMap = Maps.newHashMap();//key :userid
    JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
   

	public GmMessageService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }
    
    
    
    public void updateSession(UserGmMessageSession session) {
        this.storageManager.getActivityDBTool().update(session);
    }
    
    public void updateMessage(UserGmMessage message) {
        this.storageManager.getActivityDBTool().update(message);
    }
    
    public void createMessage(UserGmMessage message) {
    	this.storageManager.getActivityDBTool().save(message);
    }
    
    
    public UserGmMessageSession findSessionByUserId(long userId) {
        List<UserGmMessageSession> list = this.storageManager.getActivityDBTool().findBy(UserGmMessageSession.class, "user_id",
                userId);
        if (list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

    public void closeSession(long userId) {
        UserGmMessageSession session = findSessionByUserId(userId);
        if (session != null) {
            session.setStatus(0);
            session.setAllowUserTalk(0);
            updateSession(session);
        }
    }
    
    @SuppressWarnings("unchecked")
    public void loadAllGmMessageSessions() {
        String sql = "select * from user_gm_message_session where status = 1 and server_id = ? ";
        List<UserGmMessageSession> list = (List<UserGmMessageSession>) dbTool.getJdbcTemplate().query(sql, new Object[] {ConstantConfig.server_id}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<UserGmMessageSession> resList = Lists.newArrayList();
                while (rs.next()) {
                	UserGmMessageSession session = new UserGmMessageSession();
                	session.processRow(rs);
                    resList.add(session);
                }
                return resList;
            }
        });
        gmMessageSessions = list;
        gmMessageMap.clear();
        String messageSql = "select * from user_gm_message where user_id = ? and send_time > ?";
        for(UserGmMessageSession session : gmMessageSessions) {
        	
        	List<UserGmMessage> messageList = (List<UserGmMessage>) dbTool.getJdbcTemplate().query(messageSql, new Object[] { session.getUserId(), session.getOpenTime() },
                    new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    List<UserGmMessage> resList = Lists.newArrayList();
                    while (rs.next()) {
                    	UserGmMessage message = new UserGmMessage();
                    	message.processRow(rs);
                        if (message.getRead() == 1 && message.isFlash()) {
                            continue;
                        }
                        resList.add(message);
                    }
                    return resList;
                }
            });
        	if (messageList.size() > 0) {
        		gmMessageMap.put(session.getUserId(), messageList);
        	}
        }
    }
    
    
    public Map<Long, List<UserGmMessage>> getGmMessageMap() {
		return gmMessageMap;
	}
    
    @SuppressWarnings("unchecked")
    public ViewUserGmSession createUserGmSessionView(long userId) {
    	String sql = "select * from user_gm_message_session where user_id = ? ";
        List<UserGmMessageSession> list = (List<UserGmMessageSession>) dbTool.getJdbcTemplate().query(sql, new Object[] {userId}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<UserGmMessageSession> resList = Lists.newArrayList();
                while (rs.next()) {
                	UserGmMessageSession session = new UserGmMessageSession();
                	session.processRow(rs);
                    resList.add(session);
                }
                return resList;
            }
        });
        ViewUserGmSession session = null;
        if(list!= null && list.size() > 0) {
        	UserGmMessageSession s = list.get(0);
        	if(s.getStatus() == 1) {
        		session = new ViewUserGmSession();
        		session.status = s.getStatus();
        		session.allowUserTalk = s.getAllowUserTalk();
        		String messageSql = "select * from user_gm_message where user_id = ? and send_time > ? ";
        		List<UserGmMessage> messagelist = (List<UserGmMessage>) dbTool.getJdbcTemplate().query(messageSql, new Object[] {userId,s.getOpenTime()}, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<UserGmMessage> resList = Lists.newArrayList();
                        while (rs.next()) {
                        	UserGmMessage message = new UserGmMessage();
                        	message.processRow(rs);
                            resList.add(message);
                        }
                        return resList;
                    }
                });
        		
        		for(UserGmMessage msg : messagelist) {
        			session.msgs.add(msg.toView());
        		}
        	}
        }
        
        return session;
    }
   
   
}
