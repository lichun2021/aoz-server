package com.camelgames.slg.gmtools.service;

import java.util.HashMap;
import java.util.Map;

import com.camelgames.api.DefaultRequestContext;
import com.camelgames.api.RPCToken;
import com.camelgames.slg.gmtools.ViewService;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.bean.configs.authorize.AuthorizeConfigManager;
import com.camelgames.slg.gmtools.bean.configs.authorize.User;
import commontools.StringTool;

public class LoginService {
    public static LoginService instance;
    public static LoginService getInstance(){
        if(instance==null){instance=new LoginService();}
        return instance;
    }
    
    public Map<String, String> check(String name,String password){
        User user = AuthorizeConfigManager.instance.getUserByName(name);
        if (user == null || !user.getPassword().equals(StringTool.Base64Encode(password))) {
            //throw new RPCError(Constants.error_login_failed);
            return null;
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
}
