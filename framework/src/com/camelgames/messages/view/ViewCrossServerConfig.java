package com.camelgames.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewCrossServerConfig extends MessageBase {
    public static final long DefaultServerId = 1L;

    @MessageField(name = "cross_s_id")
    public long id;
    @MessageField(name = "ex_ip")
    public String extranetIp;
    @MessageField(name = "ex_port")
    public int extranetTcpPort;
    @MessageField(name = "ex_hp_port")
    public int extranetHttpPort;
    @MessageField(name = "intr_ip")
    public String intranetIp;
    @MessageField(name = "intr_port")
    public int intranetPort;
    @MessageField(name = "st")
    public int status;

    public boolean isRunning() {
        // public static final int STATUS_OK = 1; // 正常
        return status == 1;
    }
}