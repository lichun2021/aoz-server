package com.camelgames.doomsdayserver.configs;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.Assertion;
import com.camelgames.UnknownException;
import com.camelgames.doomsdayserver.GameEnums.MapBlockType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapNode;
import com.camelgames.doomsdayserver.service.path.BigMap;
import com.camelgames.doomsdayserver.service.path.Int2;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.MyMessagePack;

public class BigMapParamsConf extends MessageBase {
    int gid;
    int height;
    int width;
    float unusableRate;
    protected Map<String, Row> rowMap = new HashMap<String, Row>();
    int blackPlaneSize;
    int kingdomSize;

    List<Integer> invalidGrids = new ArrayList<Integer>();
    List<Long> obsList = new ArrayList<Long>();
    byte[][] mapData;
    List<Integer> waterMonsters;
    BigMapConf sourceConf = new BigMapConf();

    BigMap bigMap;

    public static HashMap<Integer, Integer> typeToGid = new HashMap<Integer, Integer>();
    static {
        // Hill1_11(100), Hill1_12(101), Hill1_21(102), Hill1_22(103),
        // Hill2_11(104), Hill2_12(105),
        // Hill2_21(106), Hill2_22(107), Hill3_11(108), Hill3_12(109),
        // Hill3_21(110), Hill3_22(111), Hill4_11(
        // 112), Hill4_12(113), Hill4_21(114), Hill4_22(115)
        typeToGid.put(100, 17104907);
        typeToGid.put(101, 17104908);
        typeToGid.put(102, 17104909);
        typeToGid.put(103, 17104910);
        typeToGid.put(104, 17104911);
        typeToGid.put(105, 17104912);
        typeToGid.put(106, 17104913);
        typeToGid.put(107, 17104914);
        typeToGid.put(108, 17104915);
        typeToGid.put(109, 17104916);
        typeToGid.put(110, 17104917);
        typeToGid.put(111, 17104918);

    }

    public void init(Sheet sheet) {
        List<Row> list = sheet.getRows();
        for (Row row : list) {
            rowMap.put(row.getCellByName("field").getString(), row);
        }
        gid = rowMap.get("gid").getCellByName("value").getInt();
        height = rowMap.get("height").getCellByName("value").getInt();
        width = rowMap.get("width").getCellByName("value").getInt();
        unusableRate = rowMap.get("unusableRate").getCellByName("value").getFloat();
        blackPlaneSize = rowMap.get("blackPlaneSize").getCellByName("value").getInt(50);
        kingdomSize = rowMap.get("kingdomSize").getCellByName("value").getInt(50);
//        initObstacles();
        initMapData();
    }

    public byte[][] getMapData() {
        return mapData;
    }

    public void initMapData() {
        try {
            mapData = new byte[height][width];
            BufferedReader br = new BufferedReader(new FileReader("conf/mapServer.txt"));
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

    public void initObstacles() {
        File file = new File("conf/mapdata.dat");
        if (!file.exists()) {
            file = new File("xml/mapdata.dat");
        }
        try {
            InputStream in = new FileInputStream(file);
            byte[] b = ConfUtil.readBytesFromIS(in);
            sourceConf = MyMessagePack.getInstance().read(b, BigMapConf.class);
            createViewMapNode(sourceConf.obstacles);
            invalidGrids = sourceConf.invalidGrids;
            waterMonsters = sourceConf.waterMonsters;
            in.close();
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
    }

    public void createViewMapNode(List<Integer> list) {
        if (list.size() % 4 == 0) {
            int size = list.size();
            for (int x = 0; x < size; x = x + 4) {
                long id = list.get(x + 1) * width + list.get(x);
                int type = list.get(x + 2);
                int level = list.get(x + 3);
                obsList.add(id);
                obsList.add(toTypeLv(typeToGid.get(type), level));
            }
        }
    }
    public void addMapNodeToObsList(ViewMapNode mapNode) {
    }

    public static long toTypeLv(int type, int lv) {
        return type * 100l + lv;
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "h")
    public int getHeight() {
        if (height == 0) {
            throw new UnknownException("map conf not initialized yet");
        }
        return height;
    }

    @MessageField(name = "w")
    public int getWidth() {
        if (width == 0) {
            throw new UnknownException("map conf not initialized yet");
        }
        return width;
    }

    @MessageField(name = "ur")
    public float getUnusableRate() {
        return unusableRate;
    }

    //    @MessageField(name = "obs")
    //    public List<Long> getObstaclesData() {
    //        return obsList;
    //    }

    @MessageField(name = "bps")
    public int getBlackPlaneSize() {
        return blackPlaneSize;
    }

    @MessageField(name = "kds")
    public int getKingdomSize() {
        return kingdomSize;
    }

    // @MessageField(name = "ivl_g")
    //    public List<Integer> getInvalidGrids() {
    //        return invalidGrids;
    //    }

    public BigMapConf getSourceConf() {
        return sourceConf;
    }

    public void setSourceConf(BigMapConf conf) {
        sourceConf = conf;
    }

    public List<Integer> getWaterMonsters() {
        return waterMonsters;
    }

    @MessageField(name = "b")
    public List<MapBuildingConf> getBuildings() {
        return ConfigManager.getInstance().getMapBuildingConfList();
    }

    public BigMap getBigMap() {
        return bigMap;
    }

}
