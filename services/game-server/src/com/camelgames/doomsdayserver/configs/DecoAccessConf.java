package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * 主城皮肤获取途径
 * 
 * 
 * @author liming
 * @date   2022-04-19 19:24
 */
public class DecoAccessConf extends MessageBase {

    private int gid;
    private List<Integer> actTypeList;
    private String dialog;

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        actTypeList = GameUtility.convertStringToList(row.getCellByName("act_type").getString(), Integer.class);
        dialog = row.getCellByName("dialog").getString();
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "act_type_list")
    public List<Integer> getActTypeList() {
        return actTypeList;
    }

    @MessageField(name = "dialog")
    public String getDialog() {
        return dialog;
    }

}
