package com.camelgames.slg.gmtools;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.api.DefaultRequestContext;
import com.camelgames.api.RPCToken;
import com.camelgames.slg.gmtools.bean.configs.authorize.AuthorizeConfigManager;
import com.camelgames.slg.gmtools.bean.configs.authorize.Role;
import com.camelgames.slg.gmtools.bean.configs.authorize.User;
import com.camelgames.slg.gmtools.service.AuthorizeService;
import com.camelgames.tools.LoggerService;

public class ViewService {
    public static ViewService instance = new ViewService();

    private ViewService() {

    }

    public Map createUserView(User user) {
        if (AuthorizeConfigManager.instance.isSuperUser(user)) {
            return AuthorizeConfigManager.instance.getSuperUserView(user);
        } else {
            Map ret = new HashMap();
            ret.put("id", user.getId());
            ret.put("name", user.getName());
            ret.put("page", AuthorizeConfigManager.instance.getUserPagesView(user));
            ret.put("api", AuthorizeConfigManager.instance.getUserApisView(user));
            ret.put("pageAuthorizeServer", AuthorizeConfigManager.instance.getUserPageWorkingGroupView(user));
            ret.put("serverGroup", AuthorizeConfigManager.instance.getUserWorkingGroupSimpleView(user));
            ret.put("role", AuthorizeConfigManager.instance.getUserRolesSimple(user));
            ret.put("channel", AuthorizeConfigManager.instance.getAllChannels());
            ret.put("queryConfig", AuthorizeConfigManager.instance.getUserReportSqlView(user));
            return ret;
        }
    }

    public List<Map> createAllUserView() {
        List<Map> ret = new ArrayList();
        for (Entry<Integer, User> entry : AuthorizeConfigManager.instance.getAllUsers().entrySet()) {
            User user = entry.getValue();
            if (AuthorizeConfigManager.instance.isSuperUser(user)) {
                continue;
            }
            Map data = new HashMap();
            data.put("id", user.getId());
            data.put("name", user.getName());
            data.put("password", user.getPassword());
            data.put("role", user.getRoleIds());
            ret.add(data);
        }
        return ret;
    }

    public List<Map> createAllRoleView() {
        List<Map> ret = new ArrayList();
        for (Entry<Integer, Role> entry : AuthorizeConfigManager.instance.getAllRoles().entrySet()) {
            Role role = entry.getValue();
            Map data = new HashMap();
            data.put("id", role.getId());
            data.put("name", role.getName());
            data.put("page", AuthorizeConfigManager.instance.getPagesView(role.getPages()));
            data.put("serverGroup", role.getAuthorizedWorkingGroup().getServerGroupData());
            data.put("queryConfig", role.getReportSqlIds());
            ret.add(data);
        }
        return ret;
    }

    public Map createCurrentUserView() {
        try {
            DefaultRequestContext context = DefaultRequestContext.getCurrent();
            RPCToken token = context.getToken();
            if (token == null) {
                return null;
            }
            User user = AuthorizeService.instance.getTokenUser(token);
            if (user != null) {
                return ViewService.instance.createUserView(user);
            }
        } catch (Exception e) {
            LoggerService.error("create current user view error.", e);
        }
        return null;
    }
}
