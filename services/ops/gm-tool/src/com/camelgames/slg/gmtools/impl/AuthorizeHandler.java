package com.camelgames.slg.gmtools.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.api.DefaultRequestContext;
import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCError;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.api.RPCToken;
import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.ViewService;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfig;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfigManager;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.bean.configs.authorize.Api;
import com.camelgames.slg.gmtools.bean.configs.authorize.AuthorizeConfigManager;
import com.camelgames.slg.gmtools.bean.configs.authorize.Page;
import com.camelgames.slg.gmtools.bean.configs.authorize.Role;
import com.camelgames.slg.gmtools.bean.configs.authorize.User;
import com.camelgames.slg.gmtools.bean.configs.workingservers.WorkingGroupConfigKeyConstants;
import com.camelgames.slg.gmtools.service.AuthorizeService;
import com.camelgames.slg.gmtools.service.VisibleGMtoolItemEditService;
import com.camelgames.tools.JsonUtils;
import commontools.StringTool;

@RPCAnnotation
public class AuthorizeHandler {

    @RPCMethodAnnotation(name = "get_all_user")
    public Map getAllUser() {
        DefaultRequestContext context = DefaultRequestContext.getCurrent();
        RPCToken token = context.getToken();
        User user = AuthorizeService.instance.getTokenUser(token);
        Map ret = new HashMap();
        ret.put("result", ViewService.instance.createAllUserView());
        ret.put("user", ViewService.instance.createUserView(user));
        return ret;
    }

    @RPCMethodAnnotation(name = "add_user", params = "name;password;role")
    public List<Map> addUser(String name, String password, String roleIdsStr) {
        User user = AuthorizeConfigManager.instance.getUserByName(name);
        if (user != null) throw new RPCError(Constants.error_user_name_exist);
        user = new User();
        user.setName(name);
        user.setPassword(StringTool.Base64Encode(password));
        user.setRoleIds(new ArrayList<Integer>());
        AuthorizeConfigManager.instance.addUser(user);
        String[] roleIdsArr = roleIdsStr.split(GMToolServerProtocol.joinSpliter);
        for (String roleIdStr : roleIdsArr) {
            if (StringUtils.isEmpty(roleIdStr)) continue;  
            int roleId = Integer.parseInt(roleIdStr);
            Role role = AuthorizeConfigManager.instance.getRole(roleId);
            if (role == null)throw new RPCError(Constants.error_role_not_exist);
            AuthorizeConfigManager.instance.addUserRole(user, role);
        }
        AuthorizeConfigManager.instance.loadConfig();
        return ViewService.instance.createAllUserView();
    }

    @RPCMethodAnnotation(name = "remove_user", params = "id")
    public List<Map> removeUser(int userId) {
        User user = AuthorizeConfigManager.instance.getUser(userId);

        if (user == null) {
            throw new RPCError(Constants.error_user_not_exist);
        }
        AuthorizeConfigManager.instance.removeUser(user);
        AuthorizeConfigManager.instance.loadConfig();
        return ViewService.instance.createAllUserView();
    }

    @RPCMethodAnnotation(name = "modify_user", params = "id;name;password;role;modify_pwd")
    public List<Map> modifyUser(int userId, String name, String password, String roleIdsStr,boolean modify_pwd) {
        User user = AuthorizeConfigManager.instance.getUser(userId);
        if (user == null)throw new RPCError(Constants.error_user_not_exist);
        user.setName(name);
        if(modify_pwd)
            user.setPassword(StringTool.Base64Encode(password));
        AuthorizeConfigManager.instance.updateUser(user);
        AuthorizeConfigManager.instance.removeUserRole(user);
        String[] roleIdsArr = roleIdsStr.split(GMToolServerProtocol.joinSpliter);
        for (String roleIdStr : roleIdsArr) {
            if (StringUtils.isEmpty(roleIdStr))continue;
            int roleId = Integer.parseInt(roleIdStr);
            Role role = AuthorizeConfigManager.instance.getRole(roleId);
            if (role == null)throw new RPCError(Constants.error_role_not_exist);
            AuthorizeConfigManager.instance.addUserRole(user, role);
        }
        AuthorizeConfigManager.instance.loadConfig();
        return ViewService.instance.createAllUserView();
    }

    @RPCMethodAnnotation(name = "get_all_role")
    public List<Map> getAllRole() {
        return ViewService.instance.createAllRoleView();
    }

    @RPCMethodAnnotation(name = "add_role", params = "name")
    public Map addRole(String name) {
        Role role = AuthorizeConfigManager.instance.getRoleByName(name);
        if (role != null) {
            throw new RPCError(Constants.error_role_name_exist);
        }
        role = new Role();
        role.setName(name);
        AuthorizeConfigManager.instance.addRole(role);
        DefaultRequestContext context = DefaultRequestContext.getCurrent();
        RPCToken token = context.getToken();
        User user = AuthorizeService.instance.getTokenUser(token);
        role = AuthorizeConfigManager.instance.getRoleByName(name);
        AuthorizeConfigManager.instance.addUserRole(user, role);
        AuthorizeConfigManager.instance.loadConfig();
        Map ret = new HashMap();
        ret.put("result", ViewService.instance.createAllRoleView());
        ret.put("user", ViewService.instance.createUserView(user));
        return ret;
    }

    @RPCMethodAnnotation(name = "remove_role", params = "id")
    public List<Map> removeRole(int id) {
        Role role = AuthorizeConfigManager.instance.getRole(id);
        if (role == null) {
            throw new RPCError(Constants.error_role_not_exist);
        }
        AuthorizeConfigManager.instance.removeRole(role);
        AuthorizeConfigManager.instance.loadConfig();
        return ViewService.instance.createAllRoleView();
    }

    @RPCMethodAnnotation(name = "modify_role", params = "id;name")
    public List<Map> modifyRole(int id, String name) {
        Role role = AuthorizeConfigManager.instance.getRole(id);
        if (role == null) {
            throw new RPCError(Constants.error_role_not_exist);
        }
        role.setName(name);
        AuthorizeConfigManager.instance.updateRole(role);
        AuthorizeConfigManager.instance.loadConfig();
        return ViewService.instance.createAllRoleView();
    }

    @RPCMethodAnnotation(name = "add_api", params = "name;method;description")
    public List<Map> addApi(String name, String method, String description) {
        Api api = new Api(name, method, description);
        AuthorizeConfigManager.instance.addApi(api);
        AuthorizeConfigManager.instance.loadConfig();
        return ViewService.instance.createAllRoleView();
    }

    @RPCMethodAnnotation(name = "add_page", params = "name;category;clazz;description")
    public List<Map> addPage(String name, String category, String clazz, String description) {
        Page page = new Page(name, category, clazz, description);
        AuthorizeConfigManager.instance.addPage(page);
        AuthorizeConfigManager.instance.loadConfig();
        return ViewService.instance.createAllRoleView();
    }

    @RPCMethodAnnotation(name = "save_role_api", params = "role_id;api")
    public List<Map> saveRoleApi(int roleId, String apisStr) {
        String[] apis = apisStr.split(GMToolServerProtocol.joinSpliter);
        Role role = AuthorizeConfigManager.instance.getRole(roleId);
        if (role == null) {
            throw new RPCError(Constants.error_role_not_exist);
        }

        AuthorizeConfigManager.instance.removeRoleResourceByType(role, AuthorizeConfigManager.ROLE_RESOURCE_API_TYPE);
        for (String apiStr : apis) {
            int apiId = Integer.parseInt(apiStr);
            Api api = AuthorizeConfigManager.instance.getApi(apiId);
            if (api != null) {
                AuthorizeConfigManager.instance.addRoleResource(role, apiId, AuthorizeConfigManager.ROLE_RESOURCE_API_TYPE);
            }
        }
        AuthorizeConfigManager.instance.loadConfig();
        return ViewService.instance.createAllRoleView();
    }

    @RPCMethodAnnotation(name = "save_role_page", params = "role_id;page")
    public List<Map> saveRolePage(int roleId, String pagesStr) {
        String[] pages = pagesStr.split(GMToolServerProtocol.joinSpliter);
        Role role = AuthorizeConfigManager.instance.getRole(roleId);
        if (role == null) {
            throw new RPCError(Constants.error_role_not_exist);
        }

        AuthorizeConfigManager.instance.removeRoleResourceByType(role, AuthorizeConfigManager.ROLE_RESOURCE_PAGE_TYPE);
        for (String pageStr : pages) {
            int pageId = Integer.parseInt(pageStr);
            Page page = AuthorizeConfigManager.instance.getPage(pageId);
            if (page != null) {
                AuthorizeConfigManager.instance.addRoleResource(role, pageId, AuthorizeConfigManager.ROLE_RESOURCE_PAGE_TYPE);
            }
        }
        AuthorizeConfigManager.instance.loadConfig();
        return ViewService.instance.createAllRoleView();
    }

    @RPCMethodAnnotation(name = "save_role_group", params = "role_id;data")
    public List<Map> saveRoleWorkingGroup(int roleId, String authorizeConfig) {
        List<Map> authorizeGroupConfig = JsonUtils.fromStringToList(authorizeConfig);
        Role role = AuthorizeConfigManager.instance.getRole(roleId);
        if (role == null) {
            throw new RPCError(Constants.error_role_not_exist);
        }
        for (Map groupAthorize : authorizeGroupConfig) {
            int groupId = (Integer) groupAthorize.get(WorkingGroupConfigKeyConstants.groupId);
            List<Integer> zoneIds = (List) groupAthorize.get(WorkingGroupConfigKeyConstants.zoneId);
            AuthorizeConfigManager.instance.removeRoleWholeWorkingGroupResource(role, groupId, AuthorizeConfigManager.ROLE_RESOURCE_ZONE_TYPE);
            for (Integer zoneId : zoneIds) {
                AuthorizeConfigManager.instance.addRoleWorkingGroupResource(role, zoneId, AuthorizeConfigManager.ROLE_RESOURCE_ZONE_TYPE, groupId);
            }
            if (groupAthorize.containsKey("type")) {
                List<Integer> typeIds = (List) groupAthorize.get("type");
                AuthorizeConfigManager.instance.removeRoleWholeWorkingGroupResource(role, groupId, AuthorizeConfigManager.ROLE_RESOURCE_SERVER_TYPE);
                for (Integer typeId : typeIds) {
                    AuthorizeConfigManager.instance.addRoleWorkingGroupResource(role, typeId, AuthorizeConfigManager.ROLE_RESOURCE_SERVER_TYPE, groupId);
                }
            }
        }

        AuthorizeConfigManager.instance.loadConfig();
        return ViewService.instance.createAllRoleView();
    }

    @RPCMethodAnnotation(name = "get_all_report_query_config")
    public Map getAllReportQueryConfig() {
        Map ret = new HashMap();
        ret.put("report", CustomQueryConfigManager.instance.getAllQueryConfigsView());
        return ret;
    }

    @RPCMethodAnnotation(name = "set_visible_activity_type", params = "type")
    public Map setVisibleActivityType(String activityTypeStr) {
        Map ret = new HashMap();
        VisibleGMtoolItemEditService.instance.saveVisibleActivityTypes(activityTypeStr);
        return ret;
    }

    @RPCMethodAnnotation(name = "set_visible_item_type", params = "type")
    public Map setVisibleItemType(String itemTypesStr) {
        Map ret = new HashMap();
        VisibleGMtoolItemEditService.instance.saveVisibleItemGids(itemTypesStr);
        return ret;
    }

    @RPCMethodAnnotation(name = "save_role_report_sql", params = "role_id;id")
    public List<Map> saveRoleReportSql(int roleId, String idsStr) {
        String[] idStrArray = idsStr.split(GMToolServerProtocol.joinSpliter);
        Role role = AuthorizeConfigManager.instance.getRole(roleId);
        if (role == null) {
            throw new RPCError(Constants.error_role_not_exist);
        }

        AuthorizeConfigManager.instance.removeRoleResourceByType(role, AuthorizeConfigManager.ROLE_RESOURCE_REPORT_TYPE);
        for (String idStr : idStrArray) {
            int id = Integer.parseInt(idStr);
            CustomQueryConfig config = CustomQueryConfigManager.instance.getReportQueryConfigById(id);
            if (config != null) {
                AuthorizeConfigManager.instance.addRoleResource(role, id, AuthorizeConfigManager.ROLE_RESOURCE_REPORT_TYPE);
            }
        }
        AuthorizeConfigManager.instance.loadConfig();
        return ViewService.instance.createAllRoleView();
    }
    //从数据库加载查询配置到内存
    @RPCMethodAnnotation(name = "load_query_config_from_db")
    public void loadCustomQueryConfig(){
        CustomQueryConfigManager.instance.init();
    }
    
    /**为查询授权,一个查询多个角色*/
    @RPCMethodAnnotation(name = "save_role_report_sql_2", params = "role_ids;query_id")
    public Map<String,Object> saveRoleReportSql(String roleIdStrs,int queryId){
        Map<String,Object> result=new HashMap<String,Object>();
        List<Integer> roleList=new ArrayList<Integer>();
        String[] roleIds = roleIdStrs.split(GMToolServerProtocol.joinSpliter);
        for(String roleId:roleIds){
            Role role = AuthorizeConfigManager.instance.getRole(Integer.valueOf(roleId));//user_role:{id,user_id}
            if (role == null) {
                throw new RPCError(Constants.error_role_not_exist);
            }else{
                roleList.add(role.getId());
            }
        }
        CustomQueryConfig config = CustomQueryConfigManager.instance.getReportQueryConfigById(queryId);//custom_query_sql
        if(config==null){
            result.put("status", false);
        }else{
            AuthorizeConfigManager.instance.addRolesResource(roleList, queryId, AuthorizeConfigManager.ROLE_RESOURCE_REPORT_TYPE);//role_resource
            AuthorizeConfigManager.instance.loadConfig();
            result.put("status", true);
        }
        return result;
    }
}
