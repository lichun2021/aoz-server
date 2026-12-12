package com.camelgames.slg.gmtools.impl;

import java.util.HashMap;
import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.tools.TextTemplateWrapper;

@RPCAnnotation
public class PowerHander {
    private static TextTemplateWrapper templateWrapper = new TextTemplateWrapper();
    static{
        templateWrapper.setTemplateDiretoryPath("WEB-INF/template");
        templateWrapper.init();
    }
    //获取用户绑定的角色
    @RPCMethodAnnotation(name="get_menu_list_html",auth = true)
    public String getUserRoleList(){
        return  templateWrapper.transform("menu.html", new HashMap<String, Object>());
    }
}
