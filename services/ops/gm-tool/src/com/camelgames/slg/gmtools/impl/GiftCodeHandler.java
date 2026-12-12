package com.camelgames.slg.gmtools.impl;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.service.NormalJobService;
@RPCAnnotation
public class GiftCodeHandler {


    @RPCMethodAnnotation(name = "get_gift_code_serise", params = "group_id", auth = true)
    public List<Map> getGiftCodeSerise(int groupId) throws Exception {
        return NormalJobService.instance.getGiftCodeSerise(groupId);
    }

    @RPCMethodAnnotation(name = "add_gift_code_config", params = "group_id;server_id;max_per_user_count;min_level;max_level;earlist_create_time;latest_create_time;channel;begin_time;end_time;rew_str;serise;is_exist_serise;max_use_count;sub_channel?;name", auth = true)
    public boolean addGiftCodeConfig(int groupId, String serverIdsStr, int singleUserMaxCount, int userMinLevel, int userMaxLevel, int userEarlistCreateTime, int userLatestCreateTime, String channel,
            long beginTime, long endTime, String rewards, String serise, boolean isExistSerise, int maxUserCount,String subChannel,String name ) throws Exception {
        return NormalJobService.instance.addGiftCodeConfig(groupId, serverIdsStr, singleUserMaxCount, userMinLevel, userMaxLevel, userEarlistCreateTime, userLatestCreateTime, channel, beginTime,
                endTime, rewards, serise, isExistSerise, maxUserCount, subChannel,name);
    }

    @RPCMethodAnnotation(name = "load_gift_code_info", params = "group_id", auth = true)
    public List<Map> loadGiftCodeInfo(int groupId) throws Exception {
        return NormalJobService.instance.getGiftCodeInfo(groupId);
    }

    @RPCMethodAnnotation(name = "get_uploaded_gift_code_count", params = "file", auth = true)
    public int getUploadGiftCodeCount(String file) throws Exception {
        String filePath = System.getProperty("user.dir");
        String uploadDir = "upload";
        String path = filePath + File.separator + uploadDir + File.separator + file;
        FileReader fileReader = new FileReader(path);
        BufferedReader reader = new BufferedReader(fileReader);
        int line = 0;
        while (reader.readLine() != null) {
            line++;
        }
        return line;
    }

    @RPCMethodAnnotation(name = "commit_uploaded_gift_code", params = "group_id;config_id;file", auth = true)
    public void commitUploadedGiftCode(int groupId, int configId, String file) throws Exception {
        String filePath = System.getProperty("user.dir");
        String uploadDir = "upload";
        String path = filePath + File.separator + uploadDir + File.separator + file;
        FileReader fileReader = new FileReader(path);
        BufferedReader reader = new BufferedReader(fileReader);
        String line = null;
        List<String> lines = new ArrayList<String>();
        while ((line = reader.readLine()) != null) {
            lines.add(line);
        }
        NormalJobService.instance.addGiftCode(groupId, configId, lines);
    }
}
