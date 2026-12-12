package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class SameGidConf extends MessageBase {

    private int gid;
    private List<Integer> sameGids = Lists.newArrayList();


    public SameGidConf() {
    }
    public void init(Row row) {
        this.gid = row.getCellByName("GID").getInt(0);
        this.sameGids = GameUtility.splitAsIntegerList(row.getCellByName("SameGid").getString(), ";");
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "same_gid")
    public List<Integer> getSameGids(){
        return sameGids;
    }
}
