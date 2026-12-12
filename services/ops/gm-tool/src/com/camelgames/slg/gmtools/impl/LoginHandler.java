package com.camelgames.slg.gmtools.impl;

import java.util.HashMap;
import java.util.Map;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.LoginService;
import com.camelgames.tools.TextTemplateWrapper;
@RPCAnnotation
public class LoginHandler {
    @RPCMethodAnnotation(name="login_html",params="name;pwd",auth = false)
    public Map login(String loginName,String password){
        Map result=new HashMap<String,String>();
        TextTemplateWrapper templateWrapper = new TextTemplateWrapper();
        templateWrapper.setTemplateDiretoryPath("WEB-INF/template");
        templateWrapper.init();
        Map<String, String> map = LoginService.getInstance().check(loginName, password);
        Map<String, String> htmlData=new HashMap<String, String>();
        String html=null;
        if(map==null||map.get("token")==null||map.get("user")==null){
            LoggerService.loginLog("login name="+loginName+"\t password="+password+"\t failed");
            html=templateWrapper.transform("404.html", htmlData);
            result.put("html", html);
            return result;
        }
        
        htmlData.put("name", loginName);
        html=templateWrapper.transform("seasData/index.html",htmlData);
        result.put("html", html);
        result.put("token", map.get("token"));
        result.put("user", map.get("user"));
        LoggerService.loginLog("start login name="+loginName+"\t password="+password+"\t success");
        return result;
    }
}
