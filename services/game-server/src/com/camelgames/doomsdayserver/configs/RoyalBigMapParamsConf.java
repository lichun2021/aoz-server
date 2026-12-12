package com.camelgames.doomsdayserver.configs;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.MapBlockType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.service.path.BigMap;
import com.camelgames.doomsdayserver.service.path.Int2;
import com.camelgames.messages.MyMessagePack;
import org.apache.commons.lang.StringUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class RoyalBigMapParamsConf extends BigMapParamsConf {
    @Override
    public void init(Sheet sheet) {
        List<Row> list = sheet.getRows();
        for (Row row : list) {
            height = row.getInt("height", 300);
            width = row.getInt("width", 300);
        }
//        initObstacles();
        initMapData();
    }

    @Override
    public void initObstacles() {
        File file = new File("conf/royale_mapdata.dat");
        if (!file.exists()) {
            file = new File("xml/royale_mapdata.dat");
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

    public void initMapData() {
        try {
            mapData = new byte[height][width];
            BufferedReader br = new BufferedReader(new FileReader("conf/mapServer_royal.txt"));
            int y = 0;
            for (String line = br.readLine(); line != null; line = br.readLine()) {
                if (StringUtils.isBlank(line)) {
                    continue;
                }
                Integer [] lineData = GameUtility.splitAsIntegerArray(line, ",");
                Assertion.isTrue(lineData.length == this.width, "map line " + y + " data error!");
                for (int x = 0; x < lineData.length; x++) {
                    mapData[y][x] = lineData[x].byteValue();
                }
                y++;
            }
            br.close();
            Assertion.isTrue(y == this.height, "map line count error!");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("read mapServer.txt error!!!!!");
        }

        this.bigMap = new BigMap(this.width, this.height);
        for (int y = 0; y < mapData.length; ++y) {
            for (int x = 0; x < mapData[y].length; ++x) {
                if (mapData[y][x] == MapBlockType.eBlock.id()) {
                    bigMap.paint(new Int2(x, y), 1, 1, true);
                }
            }
        }
    }
}
