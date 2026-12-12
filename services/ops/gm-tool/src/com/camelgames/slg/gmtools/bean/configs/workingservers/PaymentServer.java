package com.camelgames.slg.gmtools.bean.configs.workingservers;

import java.util.Map;

public class PaymentServer extends ServerBase {
    public PaymentServer(String name, String dataDbUrl, String dataDbUser, String dataDbPassword, String url) {
        super(ServerType.paymentServer, name, dataDbUrl, dataDbUser, dataDbPassword, url);
    }

    public static PaymentServer fromMap(Map data) {
        String name = (String) data.get(WorkingGroupConfigKeyConstants.name);
        String dbUrl = (String) data.get(WorkingGroupConfigKeyConstants.dataDbUrl);
        String dbUser = (String) data.get(WorkingGroupConfigKeyConstants.dataDbUser);
        String dataDbPassword = (String) data.get(WorkingGroupConfigKeyConstants.dataDbPassword);
        String url = (String) data.get(WorkingGroupConfigKeyConstants.url);
        PaymentServer ret = new PaymentServer(name, dbUrl, dbUser, dataDbPassword, url);
        return ret;
    }
}
