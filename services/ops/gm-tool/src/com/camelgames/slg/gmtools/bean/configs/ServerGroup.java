package com.camelgames.slg.gmtools.bean.configs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.slg.gmtools.StorageService;

public class ServerGroup extends Resource {

    public ServerGroup() {
        this.type = Resource.SERVERGROUP_RESOURCE;
    }

    public ServerGroup(String name, List<Integer> servers) {
        this.name = name;
        this.type = Resource.SERVERGROUP_RESOURCE;
        this.getData().put("servers", servers);
    }

    public ServerGroup(String name, List<Integer> servers, int activityServerId, int paymentServerId) {
        this.name = name;
        this.type = Resource.SERVERGROUP_RESOURCE;
        this.getData().put("servers", servers);
        Server activityServer = (Server) StorageService.instance.getResource(activityServerId);
        if (activityServer != null) {
            this.getData().put("activity_server_id", activityServerId);
            this.getData().put("activity_server_name", activityServer.name);
        }

        Server paymentServer = (Server) StorageService.instance.getResource(paymentServerId);
        if (activityServer != null) {
            this.getData().put("payment_server_id", activityServerId);
            this.getData().put("payment_server_name", paymentServer.name);
        }
    }

    public static List<Map> toJsonList(List<ServerGroup> serverGroupList) {
        List<Map> ret = new ArrayList<Map>();
        for (ServerGroup serverGroup : serverGroupList) {
            Map map = new HashMap();
            map.putAll(serverGroup.getData());
            map.put("id", serverGroup.id);
            map.put("name", serverGroup.name);
            ret.add(map);
        }
        return ret;
    }

    public List<Server> getServers() {
        List<Integer> serverIds = (List<Integer>) this.getData().get("server_id");
        List<Server> servers = new ArrayList();
        for (int i = 0; i < serverIds.size(); i++) {
            Server server = (Server) StorageService.instance.getResource(serverIds.get(i));
            servers.add(server);
        }
        return servers;
    }

    public Server getPaymentServer() {
        if (this.getData().get("payment_server_id") == null) {
            return null;
        }

        int paymentServerId = (Integer) this.getData().get("payment_server_id");
        return (Server) StorageService.instance.getResource(paymentServerId);
    }

}
