package com.camelgames.doomsdayserver.payment.utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import com.camelgames.doomsdayserver.payment.ConstantConfig;
import com.camelgames.doomsdayserver.payment.service.LoggerService;

public class ItemTools {
    public static ItemTools instance = new ItemTools();
    //private static Map<String, String> gidVNStringMap = new TreeMap<>();
    /**
     * key: gid + "_" + level
     * 
     * value: vnName
     * 
     */
    private Map<String, String> vnItemGidLevelNames = new TreeMap<>();


    /**
     * key: gid
     * 
     * value: vnName
     */
    private Map<String, String> vnItemGidNames = new TreeMap<>();

    /**
     * key: gid
     * 
     * value: icon name
     */
    private Map<String, String> vnItemGidIcons = new TreeMap<>();

    /**
     * 已经存在的icon文件记录
     */
    private Set<String> existFiles = new HashSet<>();


    private ItemTools() {
        init();
    }

    private void init() {
        try {
            loadItemGidLevelNames();

            for (Entry<String, String> entry : vnItemGidLevelNames.entrySet()) {
                LoggerService.debug("vn name list! key={}, name={}", entry.getKey(), entry.getValue());
            }

            loadItemGidNames();

            loadItemGidIcons();
            for (Entry<String, String> entry : vnItemGidIcons.entrySet()) {
                LoggerService.debug("vn icon list! key={}, name={}", entry.getKey(), entry.getValue());
            }

            for (Entry<String, String> entry : vnItemGidNames.entrySet()) {
                LoggerService.debug("vn name list! key={}, name={}", entry.getKey(), entry.getValue());
            }

        } catch (Exception e) {
            LoggerService.error("load item vn names error", e);
        }
    }

    private void loadItemGidIcons() throws Exception {
        SAXReader reader = new SAXReader();
        Document doc = reader.read(new File("conf/goodsitem.xml"));
        List<Element> elementList = doc.getRootElement().elements();
        for (Element el : elementList) {
            String gid = el.elementText("gid");
            String icon = el.elementText("icon");
            String name = el.elementText("vnName");
            if (!StringUtils.isEmpty(name)) {
                vnItemGidNames.put(gid, name);
            }
            vnItemGidIcons.put(gid, icon);
        }
    }

    private void loadItemGidNames() {
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream("conf/string_vi.txt"), "utf-8"));
            for (String line = br.readLine(); line != null; line = br.readLine()) {
                String [] parts = line.split("=");
                if (parts.length != 2) {
                    continue;
                }
                String name = parts[0].trim();
                if (!name.matches("n[0-9]+")) {
                    continue;
                }
                name = name.substring(1);
                String value = parts[1].trim();
                if (!value.startsWith("\"") || !value.endsWith("\",")) {
                    continue;
                }
                value = value.substring(1, value.length() - 3);
                vnItemGidNames.put(name, value);
            }
            br.close();
        } catch (Exception e) {
            LoggerService.error("load vn gid names error", e);
        }

    }

    private void loadItemGidLevelNames() throws Exception {
        SAXReader reader = new SAXReader();
        Document doc = reader.read(new File("conf/item.xml"));
        List<Element> elementList = doc.getRootElement().elements();
        Map<String, String> names = new HashMap<>();
        for (Element el : elementList) {
            String gid = el.elementText("gid");
            Integer level = Integer.parseInt(el.elementText("level"));
            if(level>0) {
                level = level -1;
            }
            String name = el.elementText("vnName");
            names.put(gid + "_" + level, name);
        }
        vnItemGidLevelNames = names;
    }

    public String getItemIconName(int gid) {
        String key = gid + "";
        String iconName = vnItemGidIcons.get(key);
        if (iconName == null) {
            iconName = "icon" + "_" + key;
        }
        iconName += ".png";
        if (!existFiles.contains(key)) {
            if (ConstantConfig.vn_icon_local_path != null) {
                File file = new File(ConstantConfig.vn_icon_local_path, iconName);
                if (!file.exists() || !file.isFile()) {
                    LoggerService.error("can not find icon file! gid={}, name={}", gid, file.getAbsolutePath());
                } else {
                    existFiles.add(key);
                }
            }
        }
        return iconName;
    }
    public String getItemName(int gid, int level) {
        String key = gid + "_" + level;
        String name = vnItemGidLevelNames.get(key);
        if (name == null) {
            key = gid + "";
            name = vnItemGidNames.get(key);
        }
        if(name!= null) {
            return name;
        } else {
            LoggerService.debug("can not find vn name!gid={}, level={}", gid, level);
            return key;
        }
    }

    public String getItemName(int gid) {
        String key = String.valueOf(gid);
        return vnItemGidNames.get(key);
    }

    public static void main(String[] args) throws Exception {
        System.out.println(ItemTools.instance);
    }
}
