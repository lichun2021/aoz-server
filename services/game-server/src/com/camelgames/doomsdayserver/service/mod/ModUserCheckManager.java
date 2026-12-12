package com.camelgames.doomsdayserver.service.mod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.mysql.JdbcDBTool;

//指定间隔更新mod用户的状态
public class ModUserCheckManager {
    public static ModUserCheckManager instance;
    ConcurrentHashMap<Long, ModUserOnline> modMap = new ConcurrentHashMap<Long, ModUserOnline>();
    List<Long> onlineUserList = new CopyOnWriteArrayList<Long>();
    ConcurrentHashMap<Integer, List<Long>> modLanguageMap = new ConcurrentHashMap<Integer, List<Long>>();

    public ModUserCheckManager() {
        instance = this;
    }

    public void init() {

    }

    public void onBootstrap() {
        refreshModUser();
    }

    public void refreshModUser() {
        String sql = "select * from " + ModUserOnline.EntryTableName + " ";
        JdbcDBTool tool = GameStorageManager.getInstance().getActivityDBTool();

        List<ModUserOnline> onlineList = tool.queryList(sql, ModUserOnline.class, new Object[0]);

        LoggerService.debug("load modUser size:" + onlineList.size());
        Map<Long, ModUserOnline> newMap = new HashMap<Long, ModUserOnline>();
        List<Long> newOnlineList = new ArrayList<Long>();
        Map<Integer, List<Long>> newLanguageMap = new HashMap<Integer, List<Long>>();
        List<ModUserOnline> onlineModifiedList = new ArrayList<ModUserOnline>();
        for (ModUserOnline mod : onlineList) {
            if (!mod.isValid()) {
                LoggerService.error("userId:" + mod.getUserId() + ",info:" + mod.getServerId() + " no simpleInfo");
                continue;
            }
            
            if (mod.getServerId() == ConstantConfig.server_id) {
                UserInfo serverUser = AccountService.instance.getUserInfo(mod.getUserId());
                if (serverUser != null) {
                    boolean isModified = false;
                    boolean newOnline = WorldUserManager.getInstance().isOnline(mod.getUserId());
                    if (mod.isOnline() != newOnline) {
                        mod.setOnline(WorldUserManager.getInstance().isOnline(mod.getUserId()));
                        isModified = true;
                    }
                    if (mod.getSimple().language == null || serverUser.getLanguage().id() != mod.getSimple().language) {
                        mod.setSimple(ViewService.instance.createSimplestUserInfoView(serverUser.getId()));
                        isModified = true;
                    }

                    if (isModified) {
                        onlineModifiedList.add(mod);
                    }
                }
            }

            newMap.put(mod.getUserId(), mod);
            if (mod.isOnline()) {
                newOnlineList.add(mod.getUserId());
            }

            Integer language = mod.getSimple().language;
            // 基本会出现这种情况
            if (language == null) {
                language = GameLanguage.en_US.id();
            }
            List<Long> nList = newLanguageMap.get(language);
            if (nList == null) {
                nList = new ArrayList<Long>();
                newLanguageMap.put(language, nList);
            }
            nList.add(mod.getUserId());
        }

        modMap = new ConcurrentHashMap<Long, ModUserOnline>(newMap);
        onlineUserList = new CopyOnWriteArrayList<Long>(newOnlineList);
        modLanguageMap = new ConcurrentHashMap<Integer, List<Long>>(newLanguageMap);

        if (onlineModifiedList.size() > 0) {
            syncModUserStatus(onlineModifiedList);
        }
    }

    private void syncModUserStatus(List<ModUserOnline> currentServerModList) {
        JdbcDBTool activityTool = GameStorageManager.getInstance().getActivityDBTool();
        boolean failed = false;
        try {
            activityTool.beginTransaction();
            for (ModUserOnline mod : currentServerModList) {
                activityTool.update(mod);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Assertion.isFalse(true, e.getMessage(), e);
        } finally {
            try {
                if (!failed) {
                    activityTool.commitTransaction();
                } else {
                    activityTool.rollbackTransaction();
                }
            } catch (Exception e) {
                Assertion.isFalse(true, e.getMessage(), e);
            }
        }

    }

    // 会抛出异常,没有符合条件的mod
    public ViewUserSimple findMod(UserInfo user) {
        // 在相同语言中找在线
        // ViewUserSimple simple = findOnlineModByLanguage(user.getLanguage(),
        // user.getId());
        // if (simple == null) {
        // // 在英语中找在线
        // simple = findOnlineModByLanguage(GameLanguage.en_US, user.getId());
        // }

        // 在相同语言中找离线
        // if (simple == null) {
        // simple = findofflineModByLanguage(user.getLanguage(), user.getId());
        // }

        // 在英语中找离线
        // if (simple == null) {
        // simple = findofflineModByLanguage(GameLanguage.en_US, user.getId());
        // }
        ViewUserSimple simple = null;
        // 在线随机找一个
        if (simple == null) {
            if (onlineUserList.size() > 0) {
                int randomIndex = GameUtility.randomInt(onlineUserList.size());
                long modUserId = onlineUserList.get(randomIndex);
                simple = modMap.get(modUserId).getSimple();
            }
        }

        if (simple == null) {
            // 随便找一个
            List<Long> allUser = new ArrayList<Long>(modMap.keySet());
            if (allUser.size() > 0) {
                int randomIndex = GameUtility.randomInt(allUser.size());
                long modUserId = allUser.get(randomIndex);
                simple = modMap.get(modUserId).getSimple();
            }
        }

        return simple;
    }

    protected ViewUserSimple findOnlineModByLanguage(GameLanguage language, long exceptUser) {
        List<Long> modList = modLanguageMap.get(language.id());
        if (modList == null) {
            return null;
        }
        List<Long> onlineModeList = new ArrayList<Long>();
        for (Long modUserId : modList) {
            if (modMap.get(modUserId).isOnline() && modUserId != exceptUser) {
                onlineModeList.add(modUserId);
            }
        }

        if (onlineModeList.size() > 0) {
            int randomIndex = GameUtility.randomInt(onlineModeList.size());
            long modUserId = onlineModeList.get(randomIndex);
            return modMap.get(modUserId).getSimple();
        }
        return null;
    }

    public ViewUserSimple getUserSimple(long receiver) {
        ModUserOnline u = modMap.get(receiver);
        Assertion.notNull(u, "no receiver:" + receiver);
        return u.getSimple();
    }

    public boolean hasUserSimple(long userId) {
        return modMap.containsKey(userId);
    }

}
