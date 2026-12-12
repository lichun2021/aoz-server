package com.camelgames.slg.gmtools.bean.configs.authorize;

import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfigManager;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.bean.configs.workingservers.WorkingGroup;
import com.camelgames.slg.gmtools.bean.configs.workingservers.WorkingGroupConfigKeyConstants;
import com.camelgames.tools.LoggerService;
import commontools.StringTool;

public class AuthorizeConfigManager {
    public static AuthorizeConfigManager instance = new AuthorizeConfigManager();

    public static final int ROLE_RESOURCE_API_TYPE = 0;
    public static final int ROLE_RESOURCE_PAGE_TYPE = 1;
    public static final int ROLE_RESOURCE_SERVER_TYPE = 2;
    public static final int ROLE_RESOURCE_ZONE_TYPE = 4;
    public static final int ROLE_RESOURCE_WORKINGGROUP_TYPE = 3;
    public static final int ROLE_RESOURCE_REPORT_TYPE = 5;

    public static final String SUPER_USER_NAME = "admin";// 超级用户名
    public static final String SUPER_USER_NAME_TAIQI = "admintaiqi";// 泰奇超级用户名

    static JdbcTemplate jdbcTemplate;

    static Map<Integer, User> allUsers = new ConcurrentHashMap<Integer, User>();
    static Map<Integer, Role> allRoles = new ConcurrentHashMap<Integer, Role>();
    static Map<Integer, Page> allPages = new ConcurrentHashMap<Integer, Page>();
    static Map<Integer, Api> allApis = new ConcurrentHashMap<Integer, Api>();
    static List<String> allChannels = new ArrayList<String>();

    public class AuthorizeGroupConfig {
        private Map<Integer, List<Integer>> workingGroupAuthorConfig;

        public AuthorizeGroupConfig() {
            workingGroupAuthorConfig = new HashMap();
        }

        public AuthorizeGroupConfig(Map<Integer, List<Integer>> authorizeGroupConfig) {
            if (authorizeGroupConfig != null) {
                workingGroupAuthorConfig = authorizeGroupConfig;
            } else {
                workingGroupAuthorConfig = new HashMap<Integer, List<Integer>>();
            }
        }

        public void addAuthorize(AuthorizeGroupConfig additionAuthorize) {
            for (Entry<Integer, List<Integer>> entry : additionAuthorize.workingGroupAuthorConfig.entrySet()) {
                int additionGid = entry.getKey();
                List<Integer> additionZoneIds = entry.getValue();
                if (workingGroupAuthorConfig.containsKey(additionGid)) {
                    List<Integer> groupZoneIds = workingGroupAuthorConfig.get(additionGid);
                    for (int zoneId : additionZoneIds) {
                        if (groupZoneIds.contains(zoneId)) {
                            continue;
                        } else {
                            groupZoneIds.add(zoneId);
                        }
                    }
                } else {
                    List<Integer> newGameServer = new ArrayList();
                    newGameServer.addAll(additionZoneIds);
                    workingGroupAuthorConfig.put(additionGid, newGameServer);
                }
            }
        }

        public void addAuthorizeGroup(int groupId) {
            if (!workingGroupAuthorConfig.containsKey(groupId)) {
                workingGroupAuthorConfig.put(groupId, new ArrayList<Integer>());
            }
        }

        public void addAuthorizeZone(int groupId, int zoneId) {
            addAuthorizeGroup(groupId);
            List<Integer> zoneIds = workingGroupAuthorConfig.get(groupId);
            if (!zoneIds.contains(zoneId)) {
                zoneIds.add(zoneId);
            }
        }

        public AuthorizeGroupConfig clone() {
            AuthorizeGroupConfig newConfig = new AuthorizeGroupConfig();
            for (Entry<Integer, List<Integer>> entry : workingGroupAuthorConfig.entrySet()) {
                List<Integer> serverIds = new ArrayList<Integer>();
                serverIds.addAll(entry.getValue());
                newConfig.workingGroupAuthorConfig.put(entry.getKey(), serverIds);
            }
            return newConfig;
        }

        public Object getServerGroupData() {
            /*
             * Map<Integer, List<Integer>> data = new HashMap<Integer,
             * List<Integer>>(); for (Entry<Integer, List<Integer>> entry :
             * workingGroupAuthorConfig.entrySet()) { List<Integer> list = new
             * ArrayList<Integer>(); data.put(entry.getKey(), list); for
             * (Integer zoneId : entry.getValue()) { List<GameServer> serverList
             * =
             * WorkingGroupManager.instance.getGameServerByZoneId(entry.getKey(
             * ), zoneId); for (GameServer server : serverList) { if
             * (!list.contains(server.getGameServerId())) {
             * list.add(server.getGameServerId()); } } } } return data;
             */
            return workingGroupAuthorConfig;
        }
    }

    public void init() {
        loadConfig();
    }

    public void loadConfig() {
        loadPage();
        loadApi();
        loadUser();
        loadRole();
        loadChannel();
    }

    public void loadUser() {
        allUsers = new ConcurrentHashMap<Integer, User>();
        jdbcTemplate.query("select id, name, password from user", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String password = rs.getString("password");
                    User user = new User();
                    user.setId(id);
                    user.setName(name);
                    user.setPassword(password);
                    user.setRoleIds(new ArrayList());
                    allUsers.put(id, user);
                }
                return allUsers;
            }
        });

        jdbcTemplate.query("select user_id, role_id from user_role", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    int userId = rs.getInt("user_id");
                    int roleId = rs.getInt("role_id");
                    User user = getUser(userId);
                    if (user == null) {
                        continue;
                    }
                    List<Integer> roleIds = user.getRoleIds();
                    roleIds.add(roleId);
                    user.setRoleIds(roleIds);
                }
                return allRoles;
            }
        });
    }

    public void loadPage() {
        allPages = new ConcurrentHashMap<Integer, Page>();
        jdbcTemplate.query("select id, name, category, clazz, description from page", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String category = rs.getString("category");
                    String clazz = rs.getString("clazz");
                    String description = rs.getString("description");
                    Page page = new Page(id, name, clazz, category, description);
                    allPages.put(id, page);
                }
                return allPages;
            }
        });
    }

    public void loadApi() {
        allApis = new ConcurrentHashMap<Integer, Api>();
        jdbcTemplate.query("select id, name, method,  description from api", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String method = rs.getString("method");
                    String description = rs.getString("description");
                    Api api = new Api(id, name, method, description);
                    allApis.put(id, api);
                }
                return allApis;
            }
        });
    }

    public void loadRole() {
        allRoles = new ConcurrentHashMap<Integer, Role>();
        jdbcTemplate.query("select id, name from role", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    Role role = new Role();
                    role.setId(id);
                    role.setName(name);
                    role.pages = new ArrayList<Page>();
                    role.apis = new ArrayList<Api>();
                    role.authorizedWorkingGroup = new AuthorizeGroupConfig();
                    role.reportSqlIds = new ArrayList<Integer>();
                    allRoles.put(id, role);
                }
                return allRoles;
            }
        });

        jdbcTemplate.query("select  role_id,resource_id,type,working_group from role_resource", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    int roleId = rs.getInt("role_id");
                    int resourceId = rs.getInt("resource_id");
                    int type = rs.getInt("type");
                    int groupId = rs.getInt("working_group");
                    Role role = getRole(roleId);
                    if (role == null) {
                        continue;
                    }
                    switch (type) {
                    case ROLE_RESOURCE_API_TYPE:
                        Api api = getApi(resourceId);
                        if (api != null) {
                            List<Api> apis = role.getApis();
                            apis.add(api);
                        }
                        break;
                    case ROLE_RESOURCE_PAGE_TYPE:
                        Page page = getPage(resourceId);
                        if (page != null) {
                            List<Page> pages = role.getPages();
                            pages.add(page);
                        }
                        break;

                    case ROLE_RESOURCE_ZONE_TYPE:
                        AuthorizeGroupConfig authorizeGroupConfig = role.getAuthorizedWorkingGroup();
                        authorizeGroupConfig.addAuthorizeZone(groupId, resourceId);
                        break;
                    case ROLE_RESOURCE_REPORT_TYPE:
                        List<Integer> reportSqls = role.getReportSqlIds();
                        reportSqls.add(resourceId);
                        break;

                    }

                }
                return allRoles;
            }
        });

    }

    public void loadChannel() {
        allChannels = new ArrayList<String>();
        jdbcTemplate.query("select channel_name from channel", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    String channelName = rs.getString("channel_name");
                    allChannels.add(channelName);
                }
                return allPages;
            }
        });
    }

    public void removeUser(User user) {
        jdbcTemplate.update("delete from user where id=?", new Object[] { user.getId() });
        jdbcTemplate.update("delete from user_role where user_id=?", new Object[] { user.getId() });
        AuthorizeConfigManager.allUsers.remove(user);
    }

    public void addUser(User user) {
        jdbcTemplate.update("insert into user (name, password) values(?,?)", new Object[] { user.getName(), user.getPassword() });
        int id = jdbcTemplate.queryForInt("SELECT LAST_INSERT_ID()");
        user.setId(id);
        AuthorizeConfigManager.allUsers.put(id, user);
    }

    public void updateUser(User user) {
        jdbcTemplate.update("update user set name=?, password=? where id=?", new Object[] { user.getName(), user.getPassword(), user.getId() });
        AuthorizeConfigManager.allUsers.put(user.getId(), user);
    }

    public void addUserRole(User user, Role role) {
        jdbcTemplate.update("insert into user_role (user_id, role_id) values(?,?)", new Object[] { user.getId(), role.getId() });
        List<Integer> roleIds = user.getRoleIds();
        roleIds.add(role.getId());
        user.setRoleIds(roleIds);
    }

    public void removeUserRole(User user) {
        jdbcTemplate.update("delete from user_role where user_id=? ", new Object[] { user.getId() });
        user.setRoleIds(new ArrayList());
        ;
    }

    public void addRole(Role role) {
        jdbcTemplate.update("insert into role (name) values(?)", new Object[] { role.getName() });
        int id = jdbcTemplate.queryForInt("SELECT LAST_INSERT_ID()");
        role.setId(id);
        allRoles.put(id, role);
    }

    public void updateRole(Role role) {
        jdbcTemplate.update("update role set name=? where id=?", new Object[] { role.getName(), role.getId() });
    }

    public void removeRole(Role role) {
        jdbcTemplate.update("delete from role where id=?", new Object[] { role.getId() });
        for (Entry<Integer, User> entry : allUsers.entrySet()) {
            User user = entry.getValue();
            List<Integer> roleIds = user.getRoleIds();
            if (roleIds.contains((Integer) role.getId())) {
                roleIds.remove((Integer) role.getId());
            }
        }
        jdbcTemplate.update("delete from user_role where role_id=?", new Object[] { role.getId() });
        jdbcTemplate.update("delete from role_resource where role_id=?", new Object[] { role.getId() });
        AuthorizeConfigManager.allRoles.remove(role);
    }

    public void addApi(Api api) {
        jdbcTemplate.update("insert into api (name, method,description) values(?,?,?)", new Object[] { api.getName(), api.getMethod(), api.getDescription() });
        int id = jdbcTemplate.queryForInt("SELECT LAST_INSERT_ID()");
        allApis.put(id, api);
    }

    public void addPage(Page page) {
        jdbcTemplate.update("insert into page (name, category,clazz,description) values(?,?,?,?,?)", new Object[] { page.getName(), page.getCategory(), page.getClazz(), page.getDescription() });
        int id = jdbcTemplate.queryForInt("SELECT LAST_INSERT_ID()");
        allPages.put(id, page);
    }

    public void removeRoleResource(Role role, int resourceId, int resourceType) {
        jdbcTemplate.update("delete from role_resource where role_id=? and resource_id=? and type =?", new Object[] { role.getId(), resourceId, resourceType });
    }

    public void removeRoleWholeWorkingGroupResource(Role role, int groupId, int resourceType) {
        jdbcTemplate.update("delete from role_resource where role_id=? and working_group=? and  type =?", new Object[] { role.getId(), groupId, resourceType });

    }

    public void removeRoleResourceByType(Role role, int resourceType) {
        jdbcTemplate.update("delete from role_resource where role_id=? and type = ?", new Object[] { role.getId(), resourceType });
    }

    public void addRoleResource(Role role, int resourceId, int resourceType) {
        jdbcTemplate.update("insert into role_resource (role_id, resource_id,type) values(?,?,?)", new Object[] { role.getId(), resourceId, resourceType });
    }

    public void addRoleWorkingGroupResource(Role role, int resourceId, int resourceType, int working_group) {
        jdbcTemplate.update("insert into role_resource (role_id, resource_id,type,working_group) values(?,?,?,?)", new Object[] { role.getId(), resourceId, resourceType, working_group });
    }

    public User getUserByName(String name) {
        for (Entry<Integer, User> entry : allUsers.entrySet()) {
            User user = entry.getValue();
            if (StringUtils.equals(user.getName(), name)) {
                return user;
            }
        }
        return null;
    }

    public Role getRoleByName(String name) {
        for (Entry<Integer, Role> entry : allRoles.entrySet()) {
            Role role = entry.getValue();
            if (StringUtils.equals(role.getName(), name)) {
                return role;
            }
        }
        return null;
    }

    public Page getPageByClassName(String className) {
        for (Entry<Integer, Page> page : allPages.entrySet()) {
            Page p = page.getValue();
            if (p.getClazz().equals(className)) {
                return p;
            }
        }
        return null;
    }

    public User getUser(int userId) {
        return allUsers.get(userId);
    }

    public Role getRole(int roleId) {
        return allRoles.get(roleId);
    }

    public Page getPage(int pageId) {
        return allPages.get(pageId);
    }

    public Api getApi(int apiId) {
        return allApis.get(apiId);
    }

    public List<Map> getUserPagesView(User user) {
        List<Page> pages = getUserPages(user);
        return getPagesView(pages);
    }

    protected List<Role> getUserAllRoles(User user) {
        List<Role> userRoles = new ArrayList<Role>();
        List<Integer> roleIds = user.getRoleIds();
        for (int roleId : roleIds) {
            if (allRoles.containsKey(roleId)) {
                userRoles.add(allRoles.get(roleId));
            }
        }
        return userRoles;
    }

    protected List<Page> getUserPages(User user) {
        List<Page> pageList = new ArrayList<Page>();
        List<Role> roles = getUserAllRoles(user);
        if (roles != null) {
            for (Role role : roles) {
                for (Page page : role.getPages()) {
                    if (!pageList.contains(page)) {
                        pageList.add(page);
                    }
                }
            }
        }
        return pageList;
    }

    public List<Map> getUserRolesSimple(User user) {
        List<Map> rolesSimple = new ArrayList<Map>();
        List<Role> roles = getUserAllRoles(user);
        if (roles != null) {
            for (Role role : roles) {
                Map roleSimple = new HashMap();
                roleSimple.put(GMToolServerProtocol.id, role.id);
                roleSimple.put(GMToolServerProtocol.name, role.name);
                rolesSimple.add(roleSimple);
            }
        }
        return rolesSimple;
    }

    public List<Map> getPagesView(List<Page> pages) {
        List<Map> pageMaps = new ArrayList<Map>();
        for (Page page : pages) {
            pageMaps.add(page.getMapData());
        }
        return pageMaps;
    }

    public List<Map> getUserApisView(User user) {
        List<Api> apis = getUserApis(user);
        return getApisView(apis);
    }

    public List<Api> getUserApis(User user) {
        List<Api> apiList = new ArrayList<Api>();
        List<Role> roles = getUserAllRoles(user);
        if (roles != null) {
            for (Role role : roles) {
                for (Api api : role.getApis()) {
                    if (!apiList.contains(api)) {
                        apiList.add(api);
                    }
                }
            }
        }
        return apiList;
    }

    public List<Map> getApisView(List<Api> apis) {
        List<Map> apiMaps = new ArrayList<Map>();
        for (Api api : apis) {
            apiMaps.add(api.getMapData());
        }
        return apiMaps;
    }

    public List<Map> getRolesView(List<Role> roles) {
        List<Map> rolesSimple = new ArrayList<Map>();
        for (Role role : roles) {
            Map roleSimple = new HashMap();
            roleSimple.put(GMToolServerProtocol.id, role.id);
            roleSimple.put(GMToolServerProtocol.name, role.name);
            rolesSimple.add(roleSimple);
        }
        return rolesSimple;
    }

    public Map<Integer, AuthorizeGroupConfig> getUserPageWorkingGroup(User user) {
        List<Role> roles = getUserAllRoles(user);
        Map<Integer, AuthorizeGroupConfig> allPagesAuthorizeServers = new HashMap();
        if (roles != null) {
            for (Role role : roles) {
                List<Page> pages = role.getPages();
                if(pages == null){
                    LoggerService.debug("role:"+ role.getName()+" pages is null");
                }
                if(pages!=null){
                for (Page page : pages) {
                    if (!allPagesAuthorizeServers.containsKey(page.getId())) {
                        AuthorizeGroupConfig newAuthorize = role.getAuthorizedWorkingGroup().clone();
                        allPagesAuthorizeServers.put(page.getId(), newAuthorize);
                    } else {
                        AuthorizeGroupConfig oldAuthorize = allPagesAuthorizeServers.get(page.getId());
                        AuthorizeGroupConfig additionAuthorize = role.getAuthorizedWorkingGroup().clone();
                        oldAuthorize.addAuthorize(additionAuthorize);
                    }
                }
                }
            }
        }
        return allPagesAuthorizeServers;
    }

    public Map<Integer, Map> getUserPageWorkingGroupView(User user) {
        Map<Integer, AuthorizeGroupConfig> userAuthorizePages = getUserPageWorkingGroup(user);
        Map<Integer, Map> userAuthorizePagesServerView = new HashMap();
        for (Entry<Integer, AuthorizeGroupConfig> entry : userAuthorizePages.entrySet()) {
            AuthorizeGroupConfig conf = entry.getValue();
            userAuthorizePagesServerView.put(entry.getKey(), conf.workingGroupAuthorConfig);
        }
        return userAuthorizePagesServerView;
    }

    public List<Map> getUserWorkingGroupSimpleView(User user) {
        List<Map> userWorkingGroupsView = new ArrayList<Map>();
        Map<Integer, AuthorizeGroupConfig> pageAuthorizeWorkingGroups = getUserPageWorkingGroup(user);
        AuthorizeGroupConfig allAuthorizeServers = new AuthorizeGroupConfig(new HashMap<Integer, List<Integer>>());
        for (Entry<Integer, AuthorizeGroupConfig> pageAuthorize : pageAuthorizeWorkingGroups.entrySet()) {
            allAuthorizeServers.addAuthorize(pageAuthorize.getValue());
        }
        List<WorkingGroup> allGroups = WorkingGroupManager.instance.getWorkGroupList();
        Map<Integer, List<Integer>> authorizeGroupIds = allAuthorizeServers.workingGroupAuthorConfig;
        for (WorkingGroup group : allGroups) {
            if (!authorizeGroupIds.containsKey(group.getGroupId())) {
                continue;
            }
            Map groupData = group.getSimpleView();

            List<Map> gameServerDataList = (List<Map>) groupData.get(WorkingGroupConfigKeyConstants.gameServers);
            List<Map> dataList = new ArrayList<Map>();

            List<Integer> zoneIds = authorizeGroupIds.get(group.getGroupId());
            for (Map item : gameServerDataList) {
                if (zoneIds.contains(item.get(WorkingGroupConfigKeyConstants.zoneId))) {
                    dataList.add(item);
                }
            }
            groupData.put(WorkingGroupConfigKeyConstants.gameServers, dataList);
            userWorkingGroupsView.add(groupData);
        }
        return userWorkingGroupsView;
    }

    public boolean isSuperUser(User user) {
        return user.getName().equals(SUPER_USER_NAME) || user.getName().equals(SUPER_USER_NAME_TAIQI);
    }

    public Map getSuperUserView(User user) {
        List<Page> allPagesList = new ArrayList();
        for (Entry<Integer, Page> entry : allPages.entrySet()) {
            allPagesList.add(entry.getValue());
        }
        List<Api> allApiList = new ArrayList();
        for (Entry<Integer, Api> entry : allApis.entrySet()) {
            allApiList.add(entry.getValue());
        }

        List<Role> allRoleList = new ArrayList();
        for (Entry<Integer, Role> entry : allRoles.entrySet()) {
            allRoleList.add(entry.getValue());
        }

        List<WorkingGroup> allGroups = WorkingGroupManager.instance.getWorkGroupList();
        //
        List<Map> serverGroup = new ArrayList();

        for (WorkingGroup group : allGroups) {
            Map groupSimpleView = group.getSimpleView();
            serverGroup.add(groupSimpleView);
        }

        Map ret = new HashMap();
        ret.put("id", user.getId());
        ret.put("name", user.getName());
        ret.put("page", getPagesView(allPagesList));
        ret.put("api", getApisView(allApiList));
        ret.put("pageAuthorizeServer", AuthorizeConfigManager.instance.getUserPageWorkingGroupView(user));
        ret.put("serverGroup", serverGroup);
        ret.put("role", getRolesView(allRoleList));
        ret.put("channel", getAllChannels());
        ret.put("queryConfig", CustomQueryConfigManager.instance.getAllQueryConfigsSimpleView());
        return ret;
    }

    // public Map getRoleAuthorizeConfig(Role role){
    // AuthorizeServerConfig authorizeConfig = new
    // AuthorizeServerConfig(role.authorizedWorkingGroupIds,role.authorizedGameServerIds);
    // return authorizeConfig.workingGroupIds;
    // }
    
    public List<Map> getUserReportSqlView(User user) {
        List<Role> roles = getUserAllRoles(user);
        List<Integer> reportSqlIds = new ArrayList<Integer>();
        if (roles != null) {
            for (Role role : roles) {
                for (Integer reportSqlId : role.getReportSqlIds()) {
                    if (!reportSqlIds.contains(reportSqlId)) {
                        reportSqlIds.add(reportSqlId);;
                    }
                }
            }
        }
        
        return CustomQueryConfigManager.instance.getQueryConfigsSimpleViewByIds(reportSqlIds);
    }
    
    
    

    public Map<Integer, User> getAllUsers() {
        return allUsers;
    }

    public void setAllUsers(Map<Integer, User> allUsers) {
        AuthorizeConfigManager.allUsers = allUsers;
    }

    public Map<Integer, Role> getAllRoles() {
        return allRoles;
    }

    public void setAllRoles(Map<Integer, Role> allRoles) {
        AuthorizeConfigManager.allRoles = allRoles;
    }

    public List<String> getAllChannels() {
        return allChannels;
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        AuthorizeConfigManager.jdbcTemplate = jdbcTemplate;
    }
    /**将一个资源绑定多角色*/
    public void addRolesResource(List<Integer> roleIds,final int resourceId,final int resourceType){
        final List<Integer> existedRoleIds=new ArrayList<Integer>();
        jdbcTemplate.query("select role_id from role_resource where resource_id=? and type=?", new Object[]{resourceId,resourceType},new ResultSetExtractor(){
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    existedRoleIds.add(rs.getInt("role_id"));
                }
                return null;
            }
        });
        final List<Integer>reserveRoleIds =new ArrayList<Integer>();
        for(Integer roleId:roleIds){
            if(!existedRoleIds.contains(roleId))reserveRoleIds.add(roleId);
        }
        jdbcTemplate.batchUpdate("insert into role_resource (role_id, resource_id,type) values(?,?,?)", new BatchPreparedStatementSetter(){
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                ps.setInt(1, reserveRoleIds.get(i));
                ps.setInt(2, resourceId);
                ps.setInt(3, resourceType);
            }
            @Override
            public int getBatchSize() {
                return reserveRoleIds.size();
            }
        });
    }
}
