package com.camelgames.slg.gmtools.bean.configs.authorize;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.camelgames.slg.gmtools.bean.configs.Server;
import com.camelgames.slg.gmtools.bean.configs.workingservers.WorkingGroup;

public class User {
    String name;
    String password;
    int id;
    List<Integer> roleIds;
    
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    
    public List<Integer> getRoleIds() {
        return roleIds;
    }

    public void setRoleIds(List<Integer> roleIds) {
        this.roleIds = roleIds;
    }

}
