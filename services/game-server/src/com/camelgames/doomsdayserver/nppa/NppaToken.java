package com.camelgames.doomsdayserver.nppa;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.annotation.JSONField;
import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;

public class NppaToken implements Serializable {

    private static final long serialVersionUID = 1L;

    @JSONField(name = "s")
    public long sessionId;
    @JSONField(name = "t")
    public String tokenId = "";
    @JSONField(name = "u")
    public Long userId;
    @JSONField(name = "d")
    public String di;
    @JSONField(name = "p")
    public String pi;
    @JSONField(name = "os")
    public NppaTokenStatus onlineStatus = NppaTokenStatus.Wait;
    @JSONField(name = "ot")
    public Integer onlineTime;
    @JSONField(name = "fs")
    public NppaTokenStatus offlineStatus = NppaTokenStatus.Wait;
    @JSONField(name = "ft")
    public Integer offlineTime;

    public NppaToken toOnline() {
        NppaToken log = new NppaToken();
        log.userId = this.userId;
        log.tokenId = this.tokenId;
        log.onlineTime = this.onlineTime;
        if (Strings.isNullOrEmpty(this.pi)) {
            log.di = this.di;
        } else {
            log.pi = this.pi;
        }
        return log;
    }

    public NppaToken toOffline() {
        NppaToken log = new NppaToken();
        log.userId = this.userId;
        log.tokenId = this.tokenId;
        log.offlineTime = this.offlineTime;
        if (Strings.isNullOrEmpty(this.pi)) {
            log.di = this.di;
        } else {
            log.pi = this.pi;
        }
        return log;
    }

    public static void main(String[] args) {
        List<NppaToken> list = Lists.newArrayList();

        NppaToken s1 = new NppaToken();
        s1.sessionId = 1l;
        s1.tokenId = UUID.randomUUID().toString();
        s1.userId = 1l;
        s1.di = "di1";
        s1.onlineTime = Time.nowInt();
        list.add(s1);

        NppaToken s2 = new NppaToken();
        s2.sessionId = 2l;
        s2.tokenId = UUID.randomUUID().toString();
        s2.userId = 2l;
        s2.pi = "di2";
        s2.offlineTime = Time.nowInt();
        list.add(s2);

        System.out.println(JSON.toJSONString(list));
    }

    public static enum NppaTokenStatus implements GameEnum {

        /**
         * 不可以发送给实名认证服
         */
        Wait(1),

        /**
         * 可以发送给实名认证服
         */
        Ready(2),

        /**
         * 已经发送给实名认证服
         */
        Send(3);

        static {
            IdEnum.check(NppaTokenStatus.class);
        }

        private final int id;

        private NppaTokenStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

}
