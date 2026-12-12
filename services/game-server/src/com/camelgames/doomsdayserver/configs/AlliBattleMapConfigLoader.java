package com.camelgames.doomsdayserver.configs;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.tools.JsonUtils;

public class AlliBattleMapConfigLoader {
    public static String path = "conf/alli_battle_map/server/";

    public static void load() throws Exception {
        loadAllianceWarMap();
    }

    private static void loadAllianceWarMap() throws Exception {
        Map<Integer, AllianceWarMapConf> confMap = ConfigManager.getInstance().getAllianceWarConfMap();
        List<File> files = GameUtility.getFilesByType(path, ".json$");
        for (File file : files) {
            if (file != null && file.exists()) {
//                if (file.getName().equals("45058.json") || file.getName().equals("45057.json")) {
//                    continue;
//                }
                String content = readContentFile(file);
                AllianceWarMapConf mapConf = new AllianceWarMapConf();
                mapConf.init(JsonUtils.fromStringToMap(content));
                confMap.put(mapConf.getRootId(), mapConf);
            }
        }
    }

    public static String readContentFile(File file) {
        try {
            String encoding = "UTF8";
            InputStreamReader read = new InputStreamReader(new FileInputStream(file), encoding);// 考虑到编码格式
            BufferedReader bufferedReader = new BufferedReader(read);
            String lineTxt = null;
            StringBuilder sb = new StringBuilder();
            while ((lineTxt = bufferedReader.readLine()) != null) {
                sb.append(lineTxt);
            }
            read.close();
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }
}
