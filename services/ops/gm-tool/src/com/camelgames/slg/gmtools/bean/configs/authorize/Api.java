package com.camelgames.slg.gmtools.bean.configs.authorize;

import java.util.HashMap;
import java.util.Map;

import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.bean.configs.Resource;

public class Api{
    private int id;
    private String name;
    private String method;
    private String description;
    
    public Api(String name,String method,String description) {
        this.id = -1;
        this.name = name;
        this.method = method;
        this.description = description;
    }

    public Api(int id,String name,String method,String description) {
        this.id = id;
        this.name = name;
        this.method = method;
        this.description = description;
    }
    
    public Map getMapData(){
        Map mapData = new HashMap();
        mapData.put(GMToolServerProtocol.id, id);
        mapData.put(GMToolServerProtocol.name, name);
        mapData.put(GMToolServerProtocol.method, method);
        mapData.put(GMToolServerProtocol.description, description);
        return mapData;
    }
    
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
