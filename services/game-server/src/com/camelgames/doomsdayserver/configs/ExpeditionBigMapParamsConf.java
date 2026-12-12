package com.camelgames.doomsdayserver.configs;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import com.camelgames.messages.MessageField;
import com.camelgames.messages.MyMessagePack;

public class ExpeditionBigMapParamsConf extends BigMapParamsConf {

    protected int battleSize = 184;

    @Override
    public void init(Sheet sheet) {
        List<Row> list = sheet.getRows();
        for (Row row : list) {
            rowMap.put(row.getCellByName("field").getString(), row);
        }
        gid = rowMap.get("gid").getCellByName("value").getInt();
        height = rowMap.get("height").getCellByName("value").getInt();
        width = rowMap.get("width").getCellByName("value").getInt();
        blackPlaneSize = rowMap.get("blackPlaneSize").getCellByName("value").getInt(50);
        kingdomSize = rowMap.get("kingdomSize").getCellByName("value").getInt(50);
        battleSize = rowMap.get("battleSize").getCellByName("value").getInt(184);
        initObstacles();
    }

    @Override
    public void initObstacles() {
        File file = new File("conf/expedition_mapdata.dat");
        if (!file.exists()) {
            file = new File("xml/expedition_mapdata.dat");
        }
        try {
            InputStream in = new FileInputStream(file);
            byte[] b = ConfUtil.readBytesFromIS(in);
            sourceConf = MyMessagePack.getInstance().read(b, BigMapConf.class);
            createViewMapNode(sourceConf.obstacles);
            invalidGrids = sourceConf.invalidGrids;
            in.close();
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
    }

    @MessageField(name = "b")
    public List<MapBuildingConf> getBuildings() {
        return null;
    }

    public int getBattleSize() {
        return battleSize;
    }

}