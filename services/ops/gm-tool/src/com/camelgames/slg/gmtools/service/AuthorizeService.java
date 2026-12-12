package com.camelgames.slg.gmtools.service;

import com.camelgames.api.DefaultRequestContext;
import com.camelgames.api.RPCToken;
import com.camelgames.slg.gmtools.bean.configs.authorize.AuthorizeConfigManager;
import com.camelgames.slg.gmtools.bean.configs.authorize.User;

public class AuthorizeService {
    public static AuthorizeService instance;

    public AuthorizeService() {
        instance = this;
    }
//
//    public List<Server> getDuplicateServerInServerGroup(ServerGroup additionGroup) {
//        Map<Integer, Integer> exists = new HashMap();
//        List<Server> duplicates = new ArrayList();
//        List<ServerGroup> groups = StorageService.instance.getResourceByType(Resource.SERVERGROUP_RESOURCE);
//        if (additionGroup != null) {
//            groups.add(additionGroup);
//        }
//        for (int i = 0; i < groups.size(); i++) {
//            List<Server> servers = groups.get(i).getServers();
//            for (int j = 0; j < servers.size(); j++) {
//                if (exists.containsKey(servers.get(j).getId())) {
//                    duplicates.add(servers.get(j));
//                } else {
//                    exists.put(servers.get(j).getId(), groups.get(i).getId());
//                }
//            }
//        }
//        return duplicates;
//    }
//
//    public List<Server> getDuplicateServerInServerGroup() {
//        return getDuplicateServerInServerGroup(null);
//    }
//
//    public boolean checkServerGroupNameExist(String name) {
//        List<ServerGroup> groups = StorageService.instance.getResourceByType(Resource.SERVERGROUP_RESOURCE);
//        for (int i = 0; i < groups.size(); i++) {
//            ServerGroup group = groups.get(i);
//            if (group.getName().equals(name)) {
//                return true;
//            }
//        }
//        return false;
//    }
  
    public User getCurrencyUser(){
        DefaultRequestContext context = DefaultRequestContext.getCurrent();
        RPCToken token = context.getToken();
        User user = AuthorizeService.instance.getTokenUser(token);
        return user;
    }
    
    public User getTokenUser(RPCToken token){
        String userName = (String) token.getProperty("user_name");
        User user = AuthorizeConfigManager.instance.getUserByName(userName);
        return user;
    }
}
