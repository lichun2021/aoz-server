package com.camelgames.slg.gmtools.bean.configs.authorize;

import java.util.HashMap;
import java.util.Map;

import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;

public class Page {
    private int id;
    private String name;
    private String category;
    private String clazz;
    private String description;

    public Page(String name, String clazz, String category, String description) {
        this.id = -1;
        this.name = name;
        this.clazz = clazz;
        this.category = category;
        this.description = description;
    }

    public Page(int id, String name, String clazz, String category, String description) {
        this.id = id;
        this.name = name;
        this.clazz = clazz;
        this.category = category;
        this.description = description;
    }

    public Map getMapData() {
        Map mapData = new HashMap();
        mapData.put(GMToolServerProtocol.id, id);
        mapData.put(GMToolServerProtocol.name, name);
        mapData.put(GMToolServerProtocol.clazz, clazz);
        mapData.put(GMToolServerProtocol.category, category);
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

    public String getClazz() {
        return clazz;
    }

    public void setClazz(String clazz) {
        this.clazz = clazz;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
