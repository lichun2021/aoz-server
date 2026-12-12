package com.camelgames.slg.gmtools.bean.configs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Resource {
    int id;
    String name;
    Map data;
    int type;
    String desc;

    final static public int API_RESOURCE = 0;
    final static public int PAGE_RESOURCE = 1;
    final static public int SERVER_RESOURCE = 2;
    final static public int SERVERGROUP_RESOURCE=3;
    final static public int REPORT_RESOURCE = 4;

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

    public static <T extends Resource> List<Map> toJson(List<T> resources) {
        List<Map> ret = new ArrayList<Map>();
        for (Resource resource : resources) {
            ret.add(resource.toJson());
        }
        return ret;
    }

    public Map toJson() {
        Map data = new HashMap();
        data.put("id", id);
        data.put("name", name);
        data.put("type", type);
        if(type != SERVER_RESOURCE){
            data.putAll(this.getData());
        }else{
            data.put("server_id", this.getData().get("server_id"));
        }
        data.put("desc", desc);

        return data;
    }

    public Map getData() {
        if (data == null) {
            data = new HashMap();
        }
        return data;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public void setData(Map data) {
        this.data = data;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    @Override
    public String toString() {
        return name;
    }
}
