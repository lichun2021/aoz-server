package com.camelgames.doomsdayserver.configs;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.MyMessagePack;

public class LegendBigMapParamsConf extends BigMapParamsConf {

    @Override
    public void init(Sheet sheet) {
        List<Row> list = sheet.getRows();
        for (Row row : list) {
            rowMap.put(row.getCellByName("field").getString(), row);
        }
        gid = rowMap.get("gid").getCellByName("value").getInt();
        height = rowMap.get("height").getCellByName("value").getInt();
        width = rowMap.get("width").getCellByName("value").getInt();
        initObstacles();
    }


    @Override
    public void initObstacles() {
        File file = new File("conf/legend_mapdata.dat");
        if (!file.exists()) {
            file = new File("xml/legend_mapdata.dat");
        }
        if(!file.exists()){
        	LoggerService.error("initObstacles legend_mapdata.dat not exsit");
        	return;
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

}