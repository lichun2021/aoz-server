package com.camelgames.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewServerInfo extends MessageBase {
    @MessageField(name = "server_id")
    public int serverId;
    @MessageField(name = "ip")
    public String ip;
    @MessageField(name = "internal_ip", client = false)
    public String internalIp;
    @MessageField(name = "tcp_p")
    public int tcpPort;
    @MessageField(name = "http_p", client = false)
    public int httpPort;
    @MessageField(name = "k_n", client = false)
    public String kingName;
    @MessageField(name = "kd_n", client = false)
    public String kingdomName;
    @MessageField(name = "f_i", client = false)
    public int flagIcon;
    @MessageField(name = "kd_i", client = false)
    public int kingdomIcon;
    @MessageField(name = "status", client = false)
    public int status;
    @MessageField(name = "queen", client = false)
    public boolean queen;
    @MessageField(name = "cn_g", client = false, comments = "是否属于CN服")
    public boolean cnGroup = false;

    @MessageField(name = "cn_server_id", client = false, comments = "AOZ CN服的单独编号,从1开始")
    public Integer cnServerId;

    @MessageField(name = "group", client = false, comments = "服务器分组,0表示国际服,1表示CN服")
    public int groupId = 0;

    @MessageField(name = "o_s", client = false)
    public Integer occupiedServer;

    @MessageField(name = "b_g", client = false)
    public Integer bundleGroup;
    
    @MessageField(name = "ck_bd")
    public Boolean checkBundleDownload;

    @MessageField(name = "mg_sid", client = false)
    public int mergeServerId;

    public String getInternalHttpUrl() {
        return internalIp + ":" + httpPort;
    }

    public String getHttpUrl() {
        return ip + ":" + httpPort;
    }
}