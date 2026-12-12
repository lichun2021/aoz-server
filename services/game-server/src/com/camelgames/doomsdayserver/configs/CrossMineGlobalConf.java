package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.tools.Time;

public class CrossMineGlobalConf {
    public static CrossMineGlobalConf instance = new CrossMineGlobalConf();    
    private int freeAttackCount;
    private List<Integer> buyCosts;
    private long miningTimeInMills;
    private long miningProtectTimeInMills;
    private float snatchRatio;
    private int snatchMaxCount;
    private int snatchRepeatCount;
    private long uraniumMineCardProtect;
    
    /**
     * 一次查询矿点列表返回的显示数量
     */
    private int listMineDisplayCount = 14;

    private Map<String, Row> rowMap = new HashMap<String, Row>();

    public void init(Sheet sheet) {
        List<Row> list = sheet.getRows();
        for (Row row : list) {
            rowMap.put(row.getCellByName("name").getString(), row);
        }
        freeAttackCount = getCell("uraniumMineAttackTimes").getInt(2);
        buyCosts = Collections.unmodifiableList(GameUtility.splitAsIntegerList(getCell("uraniumMineBuyTimes").getString("50,100,200,300,400,500"), ","));
        miningTimeInMills = getCell("uraniumMineMaxTime").getInt(36) * Time.Hour;
        snatchRatio = getCell("uraniumMineSnatchRatio").getFloat(0.15f);
        miningProtectTimeInMills = getCell("uraniumMineProtectTime").getInt(2) * Time.Hour;
        snatchMaxCount = getCell("uraniumMineSnatchedTimes1").getInt(5);
        snatchRepeatCount = getCell("uraniumMineSnatchedTimes2").getInt(2);
        uraniumMineCardProtect = getCell("uraniumMineCard_protect").getInt(2) * Time.Hour;
    }

    private Cell getCell(String name) {
        Row row = rowMap.get(name);
        return row != null ? row.getCellByName("value") : Cell.Null;
    }

    public int getFreeAttackCount() {
        return freeAttackCount;
    }

    public List<Integer> getBuyCosts() {
        return buyCosts;
    }

    public long getMiningTimeInMills() {
        return miningTimeInMills;
    }

    public long getMiningProtectTimeInMills() {
        return miningProtectTimeInMills;
    }

    public float getSnatchRatio() {
        return snatchRatio;
    }

    public int getSnatchMaxCount() {
        return snatchMaxCount;
    }

    public int getSnatchRepeatCount() {
        return snatchRepeatCount;
    }

    public int getListMineDisplayCount() {
        return listMineDisplayCount;
    }
    
    public long getMiningProtectExtraTimeInMills() {
        return uraniumMineCardProtect;
    }

}
