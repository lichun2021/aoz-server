package com.camelgames.slg.gmtools.impl;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.AllianceInfo;
import com.camelgames.slg.gmtools.bean.Reward;
import com.camelgames.slg.gmtools.bean.UserAccount;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.GameUserService;
import com.camelgames.slg.gmtools.service.MailService;
import com.camelgames.slg.gmtools.service.NormalJobService;
import com.camelgames.slg.gmtools.service.QueryService;
import com.camelgames.slg.gmtools.service.RewardService;
import com.camelgames.superkingserver.configs.ConfUtil;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;

@RPCAnnotation
public class RewardMailHandler {
    // 老邮件
    @RPCMethodAnnotation(name = "add_broadcast", params = "group_id;server_id;expire_time;sender;rew_str;title;content;is_popup;url;version;ios_url;ios_version;web_url;web_version;link_url;level_reward?")
    public boolean addBroadcast(int groupId, String serverIdsStr, long expireTime, String sender, String reward, String titleStr, String contentStr, boolean isPopup, String updateUrl, String version,
            String iosUrl, String iosVersion, String webUrl, String webVersion, String linkUrl, String levelReward) throws Exception {
        if (levelReward != null && levelReward.contains("67174411")) {
            throw new Exception("reward error,contain mojo:67174411");
        }
        if (reward != null && reward.contains("67174411")) {
            throw new Exception("reward error,contain mojo:67174411");
        }
        return NormalJobService.instance.addBroadcast(groupId, serverIdsStr, expireTime, sender, reward, titleStr, contentStr, isPopup, updateUrl, version, iosUrl, iosVersion, webUrl, webVersion,
                linkUrl, levelReward);
    }

    @RPCMethodAnnotation(name = "send_reward", params = "mail;group_id;server_id?;uid;aid;rewardType?;isConfigRewardLevel?;welfare?", auth = true)
    public Map sendReward( String mail, int groupId, int serverId, String uid, String aid, int rewardType, boolean isConfigRewardLevel, boolean welfare) throws Exception {
        return sendMail(mail, groupId, serverId, uid, aid, false, false, rewardType, isConfigRewardLevel, welfare);
    }

    @RPCMethodAnnotation(name = "pay_reward", params = "mail;group_id;server_id?;uid;aid;is_backBuilding?;rewardType?;isConfigRewardLevel?", auth = true)
    public Map payReward(String mail, int groupId, int serverId, String uid, String aid, boolean isBackBuilding, int rewardType, boolean isConfigRewardLevel) throws Exception {
        return sendMail(mail, groupId, serverId, uid, aid, true, isBackBuilding, rewardType, isConfigRewardLevel, false);
    }
    
    @RPCMethodAnnotation(name = "gmDeleteItem", params = "mail;group_id;server_id?;uid;aid;is_backBuilding?;rewardType?;isConfigRewardLevel?", auth = true)
    public Map gmDeleteItem(String mail, int groupId, int serverId, String uid, String aid, boolean isBackBuilding, int rewardType, boolean isConfigRewardLevel) throws Exception {
        Map resultMap = new HashMap();
        if (rewardType == 1) {
            String resultMessage = "";
            List<Map> resultList = new ArrayList<Map>();
            Map<Long, List<Reward>> extReward = new HashMap<Long, List<Reward>>();
            if (rewardType == 1) {
                extReward = getRewawrdsMap(uid, isConfigRewardLevel);
            }
            List<Long> userIds = new ArrayList<Long>();
            for (Long v : extReward.keySet()) {
                userIds.add(v);

            }
            List<UserAccount> userList = GameUserService.instance.getUserAccount(groupId, userIds);
            for (UserAccount account : userList) {
                Map resultStrMap = new HashMap();
             
                List<Integer> reward = extReward.get(account.getId()) == null ? null : Reward.toIntegerList(extReward.get(account.getId()));
                try {
                    LoggerService.debug("准备开始进入扣除方法");
                    LoggerService.debug("传进去的参数{} {} {} {} {} {} {}",groupId, account.getServerId(), mail,  account.getId(), null, isBackBuilding, reward);
                    resultMessage = NormalJobService.instance.gmDeleteItem(groupId, account.getServerId(),account.getId(), null, isBackBuilding, reward);
                    LoggerService.debug("send mail success log," + account.getId() + "\t" + JsonUtils.toString(reward));
                    resultStrMap.put("id", account.getId());
                    resultStrMap.put("result", resultMessage);
                    resultList.add(resultStrMap);
                    LoggerService.debug("send mail success log," + account.getId() + "\t" + JsonUtils.toString(reward));
                    LoggerService.debug("send mail success,server=" + account.getServerId() + " users=" + account.getId() + " reward=" + JsonUtils.toString(reward));

                } catch (Exception e) {
                    LoggerService.logError("send mail error,server=" + account.getServerId() + " users=" + account.getId() + " reward=" + JsonUtils.toString(reward), e);
                    resultStrMap.put("id", account.getId());
                    resultStrMap.put("result", "error:" + e.getMessage());
                    resultList.add(resultStrMap);
                }
            }
            resultMap.put("status", true);
            resultMap.put("data", resultList);
           
        }
        LoggerService.debug("扣除道具返回的结果:::::"+resultMap.toString());
        return resultMap;
    }
    // / rewardType 0正常取，1发送字符串，2从文件取
    @RPCMethodAnnotation(name = "send_mail", params = "mail;group_id;server_id?;uid;aid;is_pay?;is_backBuilding?;rewardType?;isConfigRewardLevel?;welfare?", auth = true)
    public Map sendMail(String mail, int groupId, int serverId, String uid, String aid, boolean isPay, boolean isBackBuilding, int rewardType, boolean isConfigRewardLevel, boolean welfare)
            throws Exception {

        if (serverId > 0) {
            return sendMailToUser(mail, groupId, serverId, uid, aid, welfare);
        }
        if (rewardType <= 0) {
            return sendMailRewardNormal(mail, groupId, uid, aid, isPay, isBackBuilding, rewardType, isConfigRewardLevel, welfare);

        } else if (rewardType == 1) {
            return sendMailRewardFromIdStr(mail, groupId, serverId, uid, aid, isPay, isBackBuilding, rewardType, isConfigRewardLevel, welfare);
        } else if (rewardType == 2) {
            return null;

        }
        return null;
    }

    public Map sendMailRewardNormal(String mail, int groupId, String uid, String aid, boolean isPay, boolean isBackBuilding, int rewardType, boolean isConfigRewardLevel, boolean welfare) throws Exception {

        Map resultMap = new HashMap();
        Map<Integer, String> resultStrMap = new HashMap<Integer, String>();
        Map<Integer, String> errorMap = new HashMap<Integer, String>();
        if (!StringUtils.isEmpty(aid)) {
            Map<Integer, List<Long>> allianceIdMap = new HashMap<Integer, List<Long>>();
            List<Long> allianceIds = new ArrayList<Long>();
            String[] alids = StringUtils.split(aid, GMToolServerProtocol.joinSpliter);
            for (String id : alids) {
                if (!StringUtils.isEmpty(id)) {
                    allianceIds.add(Long.parseLong(id));
                }
            }
            List<AllianceInfo> allianceList = GameUserService.instance.getAllianceInfo(groupId, allianceIds);
            allianceIdMap.putAll(GameUserService.instance.getAllianceServers(allianceList));
            Set<Entry<Integer, List<Long>>> set = allianceIdMap.entrySet();
            for (Entry<Integer, List<Long>> entry : set) {
                try {
                    String resultStr = NormalJobService.instance.sendMailToUser(groupId, entry.getKey(), mail, null, entry.getValue(), isPay, isBackBuilding, null, welfare);
                    LoggerService.debug("send mail success,server=" + entry.getKey() + " users=" + JsonUtils.toString(entry.getValue()));
                    resultStrMap.put(entry.getKey(), "send mail success: users:" + JsonUtils.toString(entry.getValue()) + " result:" + resultStr);

                } catch (Exception e) {
                    LoggerService.logError("send mail error,server=" + entry.getKey() + " users=" + JsonUtils.toString(entry.getValue()), e);
                    errorMap.put(entry.getKey(), "send mail error: users:" + JsonUtils.toString(entry.getValue()));
                }

            }
        } else {

            Map<Integer, List<Long>> idMap = null;
            if (!StringUtils.isEmpty(uid)) {
                List<Long> userIds = new ArrayList<Long>();
                String[] names = StringUtils.split(uid, GMToolServerProtocol.joinSpliter);
                for (String id : names) {
                    if (!StringUtils.isEmpty(id.trim())) {
                        userIds.add(Long.parseLong(id.trim()));
                    }
                }
                List<UserAccount> userList = GameUserService.instance.getUserAccount(groupId, userIds);
                if (userList.size() != userIds.size()) {
                    resultMap.put("status", false);
                    resultMap.put("failed", "有不存在的用户Id");
                    return resultMap;
                }
                idMap = GameUserService.instance.getUserServers(userList);
            }
            Set<Entry<Integer, List<Long>>> set = idMap.entrySet();
            for (Entry<Integer, List<Long>> entry : set) {
                try {
                    String resultStr = NormalJobService.instance.sendMailToUser(groupId, entry.getKey(), mail, entry.getValue(), null, isPay, isBackBuilding, null,welfare);
                    LoggerService.debug("send mail success,server=" + entry.getKey() + " users=" + JsonUtils.toString(entry.getValue()));
                    resultStrMap.put(entry.getKey(), "send mail success: users:" + JsonUtils.toString(entry.getValue()) + " result:" + resultStr);
                } catch (Exception e) {
                    LoggerService.logError("send mail error,server=" + entry.getKey() + " users=" + JsonUtils.toString(entry.getValue()), e);
                    errorMap.put(entry.getKey(), "send mail error: users:" + JsonUtils.toString(entry.getValue()));
                }
            }

        }
        List<Map> resultList = new ArrayList<Map>();
        for (Entry<Integer, String> entry : errorMap.entrySet()) {
            Map rMap = new HashMap();
            rMap.put("id", entry.getKey());
            rMap.put("result", JsonUtils.toString(entry.getValue()));
            resultList.add(rMap);

        }
        for (Entry<Integer, String> entry : resultStrMap.entrySet()) {
            Map rMap = new HashMap();
            rMap.put("id", entry.getKey());
            rMap.put("result", JsonUtils.toString(entry.getValue()));
            resultList.add(rMap);

        }
        resultMap.put("data", resultList);
        if (!errorMap.isEmpty()) {
            resultMap.put("status", false);

        } else {
            resultMap.put("status", true);

        }
        return resultMap;
    }

    public Map sendMailRewardFromIdStr(String mail, int groupId, int serverId, String uid, String aid, boolean isPay, boolean isBackBuilding, int rewardType, boolean isConfigRewardLevel, boolean welfare)
            throws Exception {

        Map resultMap = new HashMap();
        String resultMessage = "";

        List<Map> resultList = new ArrayList<Map>();
        if (!StringUtils.isEmpty(aid)) {
            Map<Long, List<Reward>> extReward = new HashMap<Long, List<Reward>>();
            if (rewardType == 1) {
                extReward = getRewawrdsMap(aid, isConfigRewardLevel);
            }
            List<Long> allianceIds = new ArrayList<Long>();
            for (Long v : extReward.keySet()) {
                allianceIds.add(v);

            }
            List<AllianceInfo> allianceList = GameUserService.instance.getAllianceInfo(groupId, allianceIds);
            for (AllianceInfo alliance : allianceList) {
                Map resultStrMap = new HashMap();
                List<Long> idList = new ArrayList<Long>();
                idList.add(alliance.getId());
                List<Integer> reward = extReward.get(alliance.getId()) == null ? null : Reward.toIntegerList(extReward.get(alliance.getId()));
                try {
                    resultMessage = NormalJobService.instance.sendMailToUser(groupId, alliance.getServerId(), mail, null, idList, isPay, isBackBuilding, reward, false);
                    LoggerService.debug("send mail success,server=" + alliance.getServerId() + " users=" + JsonUtils.toString(idList) + " result=" + resultMessage);
                    resultStrMap.put("id", alliance.getId());
                    resultStrMap.put("result", resultMessage);
                    resultList.add(resultStrMap);
                } catch (Exception e) {
                    LoggerService.logError("send mail error,server=" + alliance.getServerId() + " users=" + JsonUtils.toString(idList), e);
                    resultStrMap.put("id", alliance.getId());
                    resultStrMap.put("result", "error:" + e.getMessage());
                    resultList.add(resultStrMap);
                }

            }
        } else {
            Map<Long, List<Reward>> extReward = new HashMap<Long, List<Reward>>();
            if (rewardType == 1) {
                extReward = getRewawrdsMap(uid, isConfigRewardLevel);
            }
            List<Long> userIds = new ArrayList<Long>();
            for (Long v : extReward.keySet()) {
                userIds.add(v);

            }
            List<UserAccount> userList = GameUserService.instance.getUserAccount(groupId, userIds);

            for (UserAccount account : userList) {
                Map resultStrMap = new HashMap();

                List<Long> idList = new ArrayList<Long>();
                idList.add(account.getId());
                List<Integer> reward = extReward.get(account.getId()) == null ? null : Reward.toIntegerList(extReward.get(account.getId()));
                try {
                    resultMessage = NormalJobService.instance.sendMailToUser(groupId, account.getServerId(), mail, idList, null, isPay, isBackBuilding, reward,welfare);

                    resultStrMap.put("id", account.getId());
                    resultStrMap.put("result", resultMessage);
                    resultList.add(resultStrMap);
                    LoggerService.debug("send mail success log," + account.getId() + "\t" + JsonUtils.toString(reward));
                    LoggerService.debug("send mail success,server=" + account.getServerId() + " users=" + JsonUtils.toString(idList) + " reward=" + JsonUtils.toString(reward));

                } catch (Exception e) {
                    LoggerService.logError("send mail error,server=" + account.getServerId() + " users=" + JsonUtils.toString(idList) + " reward=" + JsonUtils.toString(reward), e);
                    resultStrMap.put("id", account.getId());
                    resultStrMap.put("result", "error:" + e.getMessage());
                    resultList.add(resultStrMap);
                }
            }

        }
        resultMap.put("status", true);
        resultMap.put("data", resultList);

        return resultMap;
    }

    public Map<Long, List<Reward>> getRewawrdsMap(String rewardStr, boolean isConfigLevel) {
        Map<Long, List<Reward>> rewardMap = new HashMap<Long, List<Reward>>();
        String[] rewardStrArr = rewardStr.split("\r");
        for (String s : rewardStrArr) {
            if (!StringUtils.isEmpty(s.trim())) {
                String[] ua = s.trim().split(" |    ");
                if (ua.length == 2) {
                    long uid = Long.parseLong(ua[0]);
                    List<Integer> reward = rewardStringToIntArray(ua[1]);
                    for (int index = 0; index < reward.size(); index += 3) {
                        int gid = reward.get(index);
                        int level = isConfigLevel ? reward.get(index + 1) : (reward.get(index + 1) + 1);
                        int count = reward.get(index + 2);
                        List<Reward> userRewards = rewardMap.get(uid);
                        if (userRewards == null) {
                            userRewards = new ArrayList<Reward>();
                            rewardMap.put(uid, userRewards);
                        }
                        Reward.combine(userRewards, new Reward(gid, level, count));
                    }

                }
            }

        }
        return rewardMap;

    }

    public static int getDataLevel(int level) {
        return level > 0 ? level - 1 : 0;
    }

    private List<Integer> rewardStringToIntArray(String value) {
        List<Integer> ar = new ArrayList<Integer>();
        String[] s1 = value.split(";");
        for (String s2 : s1) {
            String[] s3 = s2.split(",");
            for (String v : s3) {
                if (!StringUtils.isEmpty(v)) {
                    ar.add(Integer.parseInt(v));
                }
            }

        }
        return ar;
    }

    private Map sendMailToUser(String mail, int groupId, int serverId, String uid, String aid, boolean welfare) throws Exception {
        Map resultMap = new HashMap();
        Map<String, Object> param = new HashMap<String, Object>();
        List<Long> userIds = new ArrayList<Long>();
        if (!StringUtils.isEmpty(uid)) {
            String[] names = StringUtils.split(uid, GMToolServerProtocol.joinSpliter);
            for (String id : names) {
                if (!StringUtils.isEmpty(id.trim())) {
                    userIds.add(Long.parseLong(id.trim()));
                }
            }
        }
        param.put("uids", userIds);

        List<Long> allianceIds = new ArrayList<Long>();
        if (!StringUtils.isEmpty(aid)) {
            String[] alids = StringUtils.split(aid, GMToolServerProtocol.joinSpliter);
            for (String id : alids) {
                if (!StringUtils.isEmpty(id)) {
                    allianceIds.add(Long.parseLong(id));
                }
            }

        }
        param.put("aids", allianceIds);

        param.put("et", 0);
        param.put("s", 0);
        param.put("lp", false);

        Map mailMap = JsonUtils.fromStringToMap(mail);
        param.put("tm", JsonUtils.fromStringToMap((String) mailMap.get("title")));
        param.put("url", JsonUtils.fromStringToMap((String) mailMap.get("urls")));
        param.put("cm", JsonUtils.fromStringToMap((String) mailMap.get("content")));
        List<Integer> reward = (List) mailMap.get("rewards");

        if (reward != null && reward.size() > 0) {
            for (int i = 0; i < reward.size(); i++) {
                if (reward.get(i) == 67174411) {
                    reward.set(i, 67174413);
                }
            }
        }

        param.put("rws", reward);
        param.put("mt", 100);
        param.put("token", GMToolServerProtocol.gmtool_token);

        String url = WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);
        String uri= "/api2/gmSendMail";
        if(welfare && userIds.size() >0 && reward !=null && reward.size()>0){
            uri = "/api2/gmSendWelfareMail";
            
        }
        String result = ServerUtility.call(url, uri, JsonUtils.toString(param).getBytes());
        LoggerService.debug("query from {} param={} result:{}", (url + "/api2/gmSendMail"), JsonUtils.toString(param), result);
        if (result != null) {
            Map map = JsonUtils.fromStringToMap(result);
            if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {

                resultMap.put("status", true);
            } else {
                throw new Exception("send mail error:" + result);
            }
        } else {
            throw new Exception("send mail error, result is null");
        }
        return resultMap;
    }

    /*
     * @RPCMethodAnnotation(name = "check_del_reward_building_level", params =
     * "group_id;uid;rewards;isFromIdStr?", auth = true) public Map
     * checkDeleteResourceBuildingLevel(int groupId, String uid, String rewards,
     * boolean isFromIdStr) throws Exception { List<Integer> rewardIntList =
     * (List<Integer>) JsonUtils.fromStringToList(rewards); List<Long> userIds =
     * new ArrayList<Long>(); String[] idsArr = StringUtils.split(uid,
     * GMToolServerProtocol.joinSpliter); for (String id : idsArr) { if
     * (!StringUtils.isEmpty(id.trim())) {
     * userIds.add(Long.parseLong(id.trim())); } } List<UserAccount> userList =
     * GameUserService.instance.getUserAccount(groupId, userIds); List<Map>
     * rList = new ArrayList<Map>(); for (UserAccount entry : userList) { Map
     * resultMap = new HashMap();
     * 
     * try { String resultMessage =
     * NormalJobService.instance.checkPayReward(groupId, entry.getServerId(),
     * entry.getId(), rewardIntList);
     * LoggerService.debug("checkPayReward success,user=" + entry.getId() +
     * " result=" + resultMessage); resultMap.put("id", entry.getId());
     * resultMap.put("result", resultMessage); rList.add(resultMap); } catch
     * (Exception e) { LoggerService.logError("checkPayReward error,server=" +
     * entry.getServerId() + "user=" + entry.getId(), e); resultMap.put("id",
     * entry.getId()); resultMap.put("result", e.getMessage());
     * rList.add(resultMap); } } Map returnMap = new HashMap();
     * returnMap.put("data", rList); return returnMap; }
     */

    @RPCMethodAnnotation(name = "check_del_reward_building_level", params = "group_id;uid;rewards;rewardType?;isConfigRewardLevel?", auth = true)
    public Map checkDeleteResourceBuildingLevel(int groupId, String uid, String rewards, int rewardType, boolean isConfigLevel) throws Exception {
        Map<Long, List<Reward>> extReward = new HashMap<Long, List<Reward>>();
        List<Long> userIds = new ArrayList<Long>();
        if (rewardType == 1) {
            extReward = getRewawrdsMap(uid, isConfigLevel);
            userIds.addAll(extReward.keySet());
        } else {
            String[] idsArr = StringUtils.split(uid, GMToolServerProtocol.joinSpliter);
            for (String id : idsArr) {
                if (!StringUtils.isEmpty(id.trim())) {
                    userIds.add(Long.parseLong(id.trim()));
                }
            }

        }
        List<Integer> rewardIntList = (List<Integer>) JsonUtils.fromStringToList(rewards);

        List<UserAccount> userList = GameUserService.instance.getUserAccount(groupId, userIds);
        List<Map> rList = new ArrayList<Map>();
        for (UserAccount entry : userList) {
            Map resultMap = new HashMap();

            try {
                if (rewardType == 1) {
                    rewardIntList = extReward.get(entry.getId()) == null ? null : Reward.toIntegerList(extReward.get(entry.getId()));
                }

                String resultMessage = NormalJobService.instance.checkPayReward(groupId, entry.getServerId(), entry.getId(), rewardIntList);
                LoggerService.debug("checkPayReward success,user=" + entry.getId() + " result=" + resultMessage);
                resultMap.put("id", entry.getId());
                resultMap.put("result", resultMessage);
                rList.add(resultMap);
            } catch (Exception e) {
                LoggerService.logError("checkPayReward error,server=" + entry.getServerId() + "user=" + entry.getId(), e);
                resultMap.put("id", entry.getId());
                resultMap.put("result", e.getMessage());
                rList.add(resultMap);
            }
        }
        Map returnMap = new HashMap();
        returnMap.put("data", rList);
        return returnMap;
    }

    /*
     * private void readAlreadyUserAndRewards(Map allreadyMap) throws Exception
     * { BufferedReader breader; File f = new
     * File("/data/superking_gmtool/already_back.txt"); if (!f.exists()) {
     * LoggerService.debug(
     * "/data/superking_gmtool/already_back.txt  not exist");
     * 
     * } breader = new BufferedReader(new FileReader(f)); String line = "";
     * while (breader.ready()) { line = breader.readLine();
     * LoggerService.debug("load already mojo read line =" + line); if
     * (!StringUtils.isEmpty(line)) { String[] array = line.split("\t"); if
     * (array.length == 2) { String userId = array[0]; String reward =
     * array[1].trim(); allreadyMap.put(userId, reward); }
     * 
     * } }
     * 
     * breader.close();
     * 
     * }
     */
    @RPCMethodAnnotation(name = "item_get_list", params = "", auth = false)
    public List<Map> getChannels() throws Exception {
        return RewardService.instance.getItemList();

    }

    @RPCMethodAnnotation(name = "item_add", params = "gid;type;name;level", auth = false)
    public List<Map> addItem(int gid, int type, String name, int level) throws Exception {
        RewardService.instance.createItem(gid, type, name, level);
        return RewardService.instance.getItemList();

    }

    @RPCMethodAnnotation(name = "item_update", params = "gid;type;name;level", auth = false)
    public List<Map> updateItem(int gid, int type, String name, int level) throws Exception {
        RewardService.instance.updateItem(gid, type, name, level);
        return RewardService.instance.getItemList();

    }

    @RPCMethodAnnotation(name = "item_delete", params = "gid", auth = false)
    public List<Map> delItem(String ids) throws Exception {
        RewardService.instance.deleteItem(ids);
        return RewardService.instance.getItemList();

    }

    @RPCMethodAnnotation(name = "alliance_fault_query", params = "group_id;a_ids", auth = false)
    public List<Map> getSearchResultOfAllianceFault(int groupId, String aids) throws Exception {
        return QueryService.instance.allianceFaultQuery(groupId, aids);
    }

    @RPCMethodAnnotation(name = "alliance_fault_compensate", params = "group_id;w_Ids", auth = true)
    public List<String> allianceCompensate(int groupId, String wIds) {
        wIds = wIds.trim();
        String[] arr = wIds.split(",");
        List<String> list = Arrays.asList(arr);
        list = new ArrayList<String>(list);
        for (String string : arr) {
            try {
                long warId = Long.valueOf(string);
                RewardService.instance.allianceCompensate(groupId, warId);
                list.remove(string);
            } catch (Exception e) {
                e.printStackTrace();
                return list;
            }
        }
        return list;
    }
    
    @RPCMethodAnnotation(name = "add_user_mail", params = "name;group_id;reveive_type;ids;reward;start_time;end_time;interval_hour;mail_data;")
    public List<Map> addBroadcastTemplate(String name, int groupId, int receive_type, String ids,String rewards,long startTime,long endTime,int interval_hour, String mailData) throws Exception {
        MailService.instance.addUserMail(name, mailData, groupId,receive_type, ids,rewards,startTime,endTime,interval_hour);
        return MailService.instance.getUserMailList();

    }

    @RPCMethodAnnotation(name = "update_user_mail", params = "id;name;group_id;reveive_type;ids;reward;start_time;end_time;interval_hour;mail_data;")
    public List<Map> updateUserMail(long id,String name, int groupId, int receive_type, String ids,String rewards,long startTime,long endTime,int interval_hour, String mailData) throws Exception {
        MailService.instance.updateUserMail(id,name, mailData, groupId,receive_type, ids,rewards,startTime,endTime,interval_hour);
        return MailService.instance.getUserMailList();

    }

    @RPCMethodAnnotation(name = "del_user_mail", params = "id", auth = true)
    public List<Map> dellMailTemplate(int id) throws Exception {
        MailService.instance.delUserMail(id);
        return MailService.instance.getUserMailList();

    }

    @RPCMethodAnnotation(name = "get_user_mail_list", params = "", auth = true)
    public List<Map> getUserMailList() throws Exception {
        return MailService.instance.getUserMailList();

    }

    @RPCMethodAnnotation(name = "back_reward_123", params = "", auth = false)
    public List backReward() {
        List<String> res = new ArrayList<String>();
        try {

            BufferedReader breader;
            File f = new File("20180627扣数据bug.txt");
            breader = new BufferedReader(new FileReader(f));
            String line = "";
            while (breader.ready()) {
                line = breader.readLine();
                String[] lines = line.split(" ");
                long userId = Long.parseLong(lines[0]);
                String[] rewA = lines[1].split(";");
                List<Integer> rewards = new ArrayList<Integer>();
                for (String rewStr : rewA) {
                    String[] rewStr2 = rewStr.split(",");
                    for (String s : rewStr2) {
                        rewards.add(Integer.parseInt(s));
                    }

                }
                UserAccount account = GameUserService.instance.getUserAccount(1, userId);
                JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getGameServerDataDbTemplate(1, account.getServerId());

                for (int idx = 0; idx < rewards.size(); idx += 3) {
                    int gid = rewards.get(idx);
                    int level = ConfUtil.getDataLevel(rewards.get(idx + 1));
                    int descCount = rewards.get(idx + 2);

                    int oldCount = (Integer) jdbcTemplate.query("select count from item_info where user_id=" + userId + " and gid=" + gid + " and level=" + level, new Object[] { }, new ResultSetExtractor() {
                        @Override
                        public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                            if (rs.next()) {
                                return rs.getInt("count");
                            }
                            return 0;
                        }
                    });
                    
                 //   int oldCount = jdbcTemplate.queryForInt("select count from item_info where user_id=" + userId + " and gid=" + gid + " and level=" + level);
                    int newCount = 0;
                    if(oldCount>0){
                     newCount = Math.max(oldCount - descCount, 1);
                    jdbcTemplate.execute("update item_info set count=" + newCount + " where user_id=" + userId + " and gid=" + gid + " and level=" + level);
                      }
                    LoggerService.logError("back_reward exec user_id  " + userId + " gid " + gid + " level " + level + " descCount " + descCount + " oldCount " + oldCount + " newCount " + newCount, new Object[] {});
                }

               

            }
        } catch (Exception e) {
            LoggerService.logError("backReward error: ", e);
        }
        return res;

    }

    public static void main(String[] args) {
        List<String> res = new ArrayList<String>();
        try {

            BufferedReader breader;
            File f = new File("20180627扣数据bug.txt");
            breader = new BufferedReader(new FileReader(f));
            String line = "";
            while (breader.ready()) {
                line = breader.readLine();
                String[] lines = line.split(" ");
                long userId = Long.parseLong(lines[0]);
                String[] rewA = lines[1].split(";");
                List<Integer> rewards = new ArrayList<Integer>();
                for (String rewStr : rewA) {
                    String[] rewStr2 = rewStr.split(",");
                    for (String s : rewStr2) {
                        rewards.add(Integer.parseInt(s));
                    }

                }

                // String resultMessage = null;
                // try {
                // resultMessage = NormalJobService.instance.sendMailToUser(1,
                // account.getServerId(), "{}", accountList, null, true, false,
                // rewards);
                // } catch (Exception e) {
                // resultMessage = " back error";
                // }
                res.add("user_id:" + userId + "  result:" + JsonUtils.toString(rewards));

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.print(JsonUtils.toString(res));

    }
}
