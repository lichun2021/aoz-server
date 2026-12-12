package com.camelgames.doomsdayserver.merge.service.modifier;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserMergeChangeName;
import com.camelgames.doomsdayserver.merge.bean.MergeParams;
import com.camelgames.doomsdayserver.merge.service.LoggerService;
import com.camelgames.doomsdayserver.merge.service.MergeServiceManager;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.ValueHolder;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowCallbackHandler;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class UserModifier extends EntryModifier {
    MergeParams params;
    Set<String> sourceNameSet = new HashSet<String>();
    Set<String> targetNameSet = new HashSet<String>();
    Set<Long> uidSet = new HashSet<Long>();
    List<Long> uidList = new ArrayList<Long>();
    Map<Long, Integer> userIdServerMap = null;
    private List<UserInfo> updateUser = new ArrayList<UserInfo>();

    public List<Long> getUserIds(int start, int count) {
        if (this.uidList.size() < start + count) {
            return uidList.subList(start, uidList.size());
        } else {
            return uidList.subList(start, start + count);
        }
    }

    public int getUserCount() {
        return uidList.size();
    }

    public void addUid(long uid) {
        uidSet.add(uid);
        uidList.add(uid);

    }

    @Override
    public EntryObject before(EntryObject entry) {
        if (entry.getOwnerType() == OwnerType.User) {
            long[] userIds = entry.getOwners();
            if (userIds == null || userIds.length == 0) {
                return null;
            }
            for (long userId : userIds) {
                if (!isValidUserId(userId)) {
                    return null;
                }
            }
            if (entry instanceof UserInfo) {
                return userBefore((UserInfo) entry);
            }
        }
        return entry;
    }

    @Override
    public void after(EntryObject entry) {
        // TODO Auto-generated method stub
    }

    public boolean isValidUserId(long uid) {   
        // this.userIdServerMap.containsKey(uid) && userIdServerMap.get(uid) == this.params.sourceResource.getServerId()
        if (uidSet.contains(uid)) {
            return true;
        } else {
            return false;
        }
    }

    private int getNameCount(JdbcDBTool dbTool, String name) {
        final ValueHolder<Integer> valueHolder = new ValueHolder<Integer>();
        dbTool.getJdbcTemplate().query("select count(*) cnt from user_info where name = '?';", new Object[]{ name }, new RowCallbackHandler() {

            @Override
            public void processRow(ResultSet rs) throws SQLException {
                int cnt = rs.getInt("cnt");
                valueHolder.set(cnt);
            }
        });
        return valueHolder.get();
    }

    private boolean checkUserNameExist(JdbcTemplate jdbcTemplate, String name) {
        return (Boolean)jdbcTemplate.query("select * from user_info where name=? ", new Object[] { name }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if(rs.next()) {
                    return true;
                }
                return false;
            }
        });
    }

    public UserInfo userBefore(UserInfo user) {
        String name = user.getName();

        if (this.targetNameSet.contains(name)) {
            for (int i = 1; i < 100; i++) {
                if (user.isCNClient()) {
                    name = "指挥官" + user.getId() + i;
                } else {
                    name = "Commander" + user.getId() + i;
                }
                if (!this.targetNameSet.contains(name) && !this.sourceNameSet.contains(name)) {
                    break;
                }
            }
        }

        boolean exist = checkUserNameExist(this.params.targetResource.getJdbcTool().getJdbcTemplate(), name);
        int i = 1;
        while (exist && i < 100) {
            if (user.isCNClient()) {
                name = "指挥官" + user.getId() + "_" + i;
            } else {
                name = "Commander" + user.getId() + "_" + i;
            }
            i++;
            exist = checkUserNameExist(this.params.targetResource.getJdbcTool().getJdbcTemplate(), name)
                    || checkUserNameExist(this.params.sourceResource.getJdbcTool().getJdbcTemplate(), name);
        }
        if (!StringUtils.equals(user.getName(), name)) {
           String oldName = user.getName();
            user.setName(name);
            updateUser.add(user);
            LoggerService.debug("change user name {} to {}", oldName, name);
            try {
                updateUserChangeName(params.targetResource.getJdbcTool(), user.getId(), oldName, name);
            } catch (Exception e) {
                LoggerService.error("update UserMergeChangeName error {}", e);
            }
        }
        this.targetNameSet.add(name);
        if (user.getMergeFromServer() == 0) {
            user.setMergeFromServer(params.sourceResource.getServerId());
        }
        return user;
    }
    
    private void updateUserChangeName(JdbcDBTool dbTool, long userId, String oldName, String newName) {
        UserMergeChangeName entry = dbTool.get(UserMergeChangeName.class, userId);
        if (entry == null) {
            entry = new UserMergeChangeName();
            entry.setUserId(userId);
            entry.setOldName(oldName);
            entry.setNewName(newName);
            dbTool.save(entry);
        } else {
            // 该情况正常是不应存在的
            LoggerService.error("target db already has userId {} change name", userId);
            entry.setOldName(oldName);
            entry.setNewName(newName);
            dbTool.update(entry);
        }
    }

    @Override
    public void init(MergeParams params) {
        this.params=params;
        LoggerService.debug("load merge user start ");
        // 去除无效用户 //select count(id) from user_info where  alliance_id>0 or last_sync_time>unix_timestamp(now()) -3600*24*30 or id in(select distinct(p.user_id) from payment_record p) ;

        String validUserSql = "SELECT id, name FROM user_info WHERE alliance_id > 0 OR last_sync_time > UNIX_TIMESTAMP(NOW()) - 3600 * 24 * 60 * 3 OR id IN (SELECT DISTINCT (p.user_id) FROM payment_record p) OR id IN (SELECT DISTINCT (ub.user_id) FROM user_bind_channel ub) OR id IN (SELECT DISTINCT (b.user_id) FROM user_building b WHERE b.gid = 16842755 AND b.level > 9)";
//  String  validUserSql = "select id, name from user_info where alliance_id>0 or last_sync_time>unix_timestamp(now()) -3600*24*60 or id in(select distinct(p.user_id) from payment_record p)";
        params.sourceResource.getJdbcTool().getJdbcTemplate().query(validUserSql, new RowCallbackHandler() {
            @Override
            public void processRow(ResultSet rs) throws SQLException {
                long id = rs.getLong("id");
                String name = rs.getString("name");
                if (id > 1) {
                    addUid(rs.getLong("id"));
                    sourceNameSet.add(name);
                }
            }
        });
        LoggerService.debug("load merge user, all users " + this.uidList.size() + "  " + JsonUtils.toString(uidList));
        // targetName
        params.targetResource.getJdbcTool().getJdbcTemplate().query("select name from user_info ", new RowCallbackHandler() {
            @Override
            public void processRow(ResultSet rs) throws SQLException {
                String name = rs.getString("name");
                targetNameSet.add(name);
            }
        });
        userIdServerMap = MergeServiceManager.instance.getSSOUserServerMap(this.uidList);
        List<Long> notMergeUserIds = getIntargetServerUsers();
        LoggerService.debug("load merge user, not merge size= " + notMergeUserIds.size() + "   " + JsonUtils.toString(notMergeUserIds));
        uidList.removeAll(notMergeUserIds);
        uidSet.removeAll(notMergeUserIds);
        LoggerService.debug("load merge user, merge size=" + uidList.size() + " set size=" + uidSet.size() + "  list =" + JsonUtils.toString(uidList));
        if (uidList.size() == 0 || uidSet.size() == 0) {
            throw new RuntimeException("UserModifier init merge user size = 0");
        }
        LoggerService.debug("load merge user end ");
    }

    public List<Long> getIntargetServerUsers() {
        List<Long> uids = new ArrayList<Long>();
        for (Entry<Long, Integer> entry : this.userIdServerMap.entrySet()) {
            if (entry.getValue() == params.targetResource.getServerId()) {
                uids.add(entry.getKey());
            }
        }
        return uids;

    }
    public List<Long> getMergeUsers() {
//        List<Long> uids = new ArrayList<Long>();
//        for (Entry<Long, Integer> entry : this.userIdServerMap.entrySet()) {
//            if (entry.getValue() != params.targetResource.getServerId()) {
//                uids.add(entry.getKey());
//            }
//        }
        return uidList;

    }
    private List<Long> getAllNotInSourceServerUsers() {
        List<Long> uids = new ArrayList<Long>();
        for (Entry<Long, Integer> entry : this.userIdServerMap.entrySet()) {
            LoggerService.debug("getAllNotInSourceServerUsers entry="+entry+" params "+params);
            if (entry.getValue() != this.params.sourceResource.getServerId()) {
                uids.add(entry.getKey());
            }
        }
        return uids;
    }

    public List<Long> getUidList() {
        return uidList;
    }

    public void setUidList(List<Long> uidList) {
        this.uidList = uidList;
    }

}
