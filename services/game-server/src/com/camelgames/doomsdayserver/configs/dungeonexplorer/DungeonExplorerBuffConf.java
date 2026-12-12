package com.camelgames.doomsdayserver.configs.dungeonexplorer;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.Collections;
import java.util.List;

/**
 * @ClassName DungeonExplorerItemConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.dungeonexplorer
 * @Description: 地牢探索的buff配置类
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/7/29
 * @Version V1.1.0
 */
public class DungeonExplorerBuffConf extends MessageBase {

    private int gid;
    private int level;
    private int type;

    private int enhance1;
    private int enhance2;
    private int enhance3;
    private int enhance4;
    private int enhance5;
    private int enhance6;
    private int enhance7;
    private int enhance8;

    private int enhance11;
    private int enhance12;

    private int weight;
    private String icon;
    private List<Integer> effectGidAndValues;
    private long transferGid;
    private List<Integer> effectShow;


    public void init(Row row) {
        this.gid = row.getInt("gid");
        this.level = ConfUtil.getDataLevel(row.getInt("level"));
        transferGid = DungeonExplorerItemConf.transferItemIdByLevel(this.gid, this.level);
        this.type = row.getInt("type");
        this.effectGidAndValues = GameUtility.convertStringToList(row.getString("effect"), Integer.class);
        this.effectGidAndValues = Collections.unmodifiableList(effectGidAndValues);
        this.effectShow = GameUtility.convertStringToList(row.getString("effectshow"), Integer.class);
        this.enhance1 = row.getInt("enhance1");
        this.enhance2 = row.getInt("enhance2");
        this.enhance3 = row.getInt("enhance3");
        this.enhance4 = row.getInt("enhance4");
        this.enhance5 = row.getInt("enhance5");
        this.enhance6 = row.getInt("enhance6");
        this.enhance7 = row.getInt("enhance7");
        this.enhance8 = row.getInt("enhance8");
        this.enhance11 = row.getInt("enhance11");
        this.enhance12 = row.getInt("enhance12");

        this.weight = row.getInt("weight");
        this.icon = row.getString("icon");
    }

    public long getTransferGid() {
        return transferGid;
    }

    @MessageField(name = "gid", comments = "道具ID")
    public int getGid() {
        return gid;
    }

    @MessageField(name="lv", comments = "道具等级")
    public int getLevel() {
        return level;
    }

    @MessageField(name="ty" , comments = "道具类型")
    public int getType() {
        return type;
    }


    @MessageField(name="evs", comments = "效果gid,value值,格式:gid,value,gid,value,...")
    public List<Integer> getEffectGidAndValues() {
        return effectGidAndValues;
    }

    @MessageField(name = "wt", comments = "品质")
    public int getWeight() {
        return weight;
    }


    @MessageField(name = "ic", comments = "图标")
    public String getIcon() {
        return icon;
    }

    public int getEnhance1() {
        return enhance1;
    }

    public int getEnhance2() {
        return enhance2;
    }

    public int getEnhance3() {
        return enhance3;
    }

    public int getEnhance4() {
        return enhance4;
    }

    public int getEnhance5() {
        return enhance5;
    }

    public int getEnhance6() {
        return enhance6;
    }

    public int getEnhance7() {
        return enhance7;
    }

    public int getEnhance8() {
        return enhance8;
    }

    public int getEnhance11() {
        return enhance11;
    }

    public int getEnhance12() {
        return enhance12;
    }

    @MessageField(name = "eff_s")
    public List<Integer> getEffectShow() {
        return effectShow;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        int size = effectGidAndValues.size();
        sb.append("show one buff:");
        for (int i = 0; i < size; i += 2) {
            sb.append(effectGidAndValues.get(i)).append("-").append(effectGidAndValues.get(i + 1)).append(";");
        }

        return sb.toString();
    }
}
