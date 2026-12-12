package com.camelgames.doomsdayserver.configs;

import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameEnums.VersionActState;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserUpdateVersionActivity;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.UpdateVersionActivityService;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class UpdateVersionActivityConf extends CommonActivityConf {
    
    //private static final String ELE_TEXT = "text";
    private static final String ELE_BASE_IMAGE = "base_image";
    private static final String ELE_VERSION = "version_update";
    private static final String ELE_REWARDS = "update_reward";
    
    // 0:只给有更新行为的用户发放奖励
    // 1:给所有登录最新版本的用户发放奖励
    private int rewards;
    private List<VersionUpdate> versionList = Lists.newArrayList();
    private Map<Integer, List<Reward>> rewardMap = Maps.newHashMap();
    
    @Override
    public void init() {
        parseBaseImage();
        parseVersion();
        parseRewards();
    }
    
    //conf
    private void parseRewards() {
        Map<Integer, List<Reward>> rewardMap = Maps.newHashMap();
        elements(ELE_REWARDS).forEach((e) -> {
            Row row = new Row(e);
            Integer id = row.getCellByName("id").getInt();
            String rewards = row.getCellByName("reward").getString();
            if (StringUtils.isBlank(rewards)) {
                return;
            }
            rewardMap.put(id, ConfUtil.parseRewardStr(rewards));
        });
        this.rewardMap = rewardMap;
    }
    
    //conf
    private void parseVersion() {
        List<VersionUpdate> versionList = Lists.newArrayList();
        elements(ELE_VERSION).forEach((e) -> {
            Row row = new Row(e);
            VersionUpdate versionUpdate = new VersionUpdate();
            versionUpdate.init(row);
            versionList.add(versionUpdate);
        });
        // 这里先用List存，根据实际情况换Map
        this.versionList = versionList;
    }
    
    //conf
    private void parseBaseImage() {
        List<Element> eleList = elements(ELE_BASE_IMAGE);
        if (eleList.isEmpty()) {
            return;
        }
        Row row = new Row((Element) eleList.get(0));
        rewards = row.getCellByName("rewards").getInt();
    }
    
    public int getRewards() {
        return rewards;
    }
    
    public List<VersionUpdate> getVersionList() {
        return versionList;
    }
    
    public Map<Integer, List<Reward>> getRewardMap() {
        return rewardMap;
    }
    
    public List<Reward> getRewardDefaultList() {
        return rewardMap.isEmpty() ? Lists.newArrayList() : rewardMap.get(1);
    }
    
    @Override
    public ActivityExhibitionItem toExhibitonItem(long userId) {
        if (isViewValid(userId)) {
            return super.toExhibitonItem(userId);
        }
        return null;
    }
    
    public boolean isViewValid(long userId) {
        UserUpdateVersionActivity userActInfo = UpdateVersionActivityService.instance.getUserUpdateVersionActivity(userId, base.getId());
        if (userActInfo != null && userActInfo.getRewardState() == VersionActState.RewardReceived.id()) {
            // 已领取奖励，不展示活动
            return false;
        }
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user != null) {
            for (VersionUpdate v : this.getVersionList()) {
                if (v.getChannel().equals(user.getLoginChannel())) {
                    return true;
                }
            }
        }
        return false;
    }
    
    public static class VersionUpdate extends MessageBase {
        private String channel;
        private String version;
        private String url;
        
        @Override
        public String toString() {
            return channel + "`" + version + "`" + url;
        }
        
        public VersionUpdate() {
        }
        
        public void init(Row row) {
            this.channel = row.getCellByName("channel").getString();
            this.version = row.getCellByName("current_version").getString();
            this.url = row.getCellByName("URL").getString();
        }
        
        @MessageField(name = "chan")
        public String getChannel() {
            return channel;
        }
        
        @MessageField(name = "version")
        public String getVersion() {
            return version;
        }
        
        @MessageField(name = "url")
        public String getUrl() {
            return url;
        }
    }

}
