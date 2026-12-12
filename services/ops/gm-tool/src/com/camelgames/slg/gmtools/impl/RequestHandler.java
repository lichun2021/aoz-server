package com.camelgames.slg.gmtools.impl;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.api.DefaultRequestContext;
import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCError;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.api.RPCToken;
import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.ViewService;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.bean.configs.authorize.AuthorizeConfigManager;
import com.camelgames.slg.gmtools.bean.configs.authorize.User;
import com.camelgames.slg.gmtools.service.AuthorizeService;
import com.camelgames.slg.gmtools.service.QueryService;
import com.camelgames.slg.gmtools.service.VisibleGMtoolItemEditService;
import commontools.StringTool;

@RPCAnnotation
public class RequestHandler {

    @RPCMethodAnnotation(name = "login", params = "name;password", auth = false)
    public Map login(String name, String password) throws Exception {
        if(Constants.isMaintain()){
            throw new Exception("维护中.... 有问题请联系管理员！");
        }
        User user = AuthorizeConfigManager.instance.getUserByName(name);
        if (user == null || !StringTool.Base64Decode(user.getPassword()).equals(password)) {
            throw new RPCError(Constants.error_login_failed);
        }

        DefaultRequestContext.getCurrent().createToken();
        RPCToken token = DefaultRequestContext.getCurrent().getToken();
        token.setProperty("user_id", user.getId());
        token.setProperty("user_name", name);
        Map ret = new HashMap();
        ret.put("token", token.getId());
        ret.put("user", ViewService.instance.createUserView(user));
        ret.put(GMToolServerProtocol.visible_config, VisibleGMtoolItemEditService.instance.getVisibleConfig());
        return ret;
    }
    
    @RPCMethodAnnotation(name = "change_password", params = "password;old_password")
    public void changePassword(String password,String oldPassword) throws Exception {
        DefaultRequestContext context = DefaultRequestContext.getCurrent();
        RPCToken token = context.getToken();
        User user = AuthorizeService.instance.getTokenUser(token);
        if(!StringTool.Base64Decode(user.getPassword()).equals(oldPassword))throw new Exception("老密码不正确");
        user.setPassword(StringTool.Base64Encode(password));
        AuthorizeConfigManager.instance.updateUser(user);
        return;
    }
    @RPCMethodAnnotation(name = "get_gmtool_request_log", params = "methods;users;limit")
    public Map getRequestLog(String methods,String users,int limit){
        List<Map> list  =QueryService.instance.getGmtoolRequestLog(methods, users,limit);
        Map result = new HashMap();
        result.put("data", list);
        return result;
    }
    
    @RPCMethodAnnotation(name = "encrypt_pwd",params="my_token;initial_password?",auth=false)
    public void encrypt(String token,String initPassword) throws Exception{
        if(!"xiaoxiao".equals(token))throw new Exception("提供的令牌无效");
        Map<Integer, User> users = AuthorizeConfigManager.instance.getAllUsers();
        Iterator<Entry<Integer, User>> iters = users.entrySet().iterator();
        while(iters.hasNext()){
            Entry<Integer, User> entry = iters.next();
            User user=entry.getValue();
            if(initPassword==null){
                user.setPassword(StringTool.Base64Encode(user.getPassword()));
            }else{
                if("admin".equals(user.getName())||"admintaiqi".equals(user.getName())){
                    user.setPassword(StringTool.Base64Encode(user.getPassword()));
                }else{
                    user.setPassword(StringTool.Base64Encode(initPassword));
                }
            }
            AuthorizeConfigManager.instance.updateUser(entry.getValue());
        }
    }
}
