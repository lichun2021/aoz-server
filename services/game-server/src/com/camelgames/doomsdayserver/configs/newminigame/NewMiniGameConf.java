package com.camelgames.doomsdayserver.configs.newminigame;

import com.camelgames.doomsdayserver.GameEnums.NewMiniGameLevelType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.tools.MathUtils;
import com.google.common.collect.Lists;

import java.util.List;

public class NewMiniGameConf {

    private int levelId;
    private List<Reward> rewardList;
    private int type;
    private List<UnlockConf> unlock;
    public int refreshRate;
    public int cost;

    public void init(Row row) {
        this.levelId = row.getInt("levelid");
        this.type = row.getInt("levelType");
        this.rewardList = ConfUtil.parseRewardStr(row.getString("reward"));
        this.unlock = parseUnlockStr(row.getString("unlockdata"));
        this.refreshRate = row.getInt("rate", 0);
        this.cost = row.getInt("cost", 0);
    }

    private List<UnlockConf> parseUnlockStr(String unlockStr) {
        List<UnlockConf> retList = Lists.newArrayList();
        if (unlockStr != null) {
            String[] unlock = unlockStr.split(";");
            for (String str : unlock) {
                String[] strArr = str.split(",");
                if (strArr.length != 2) {
                    continue;
                }
                int type = MathUtils.parseInt(strArr[0]);
                int levelId = MathUtils.parseInt(strArr[1]);
                retList.add(new UnlockConf(type, levelId));
            }
        }
        return retList;
    }

    public class UnlockConf {
        int type;
        int param;

        public UnlockConf(int type, int levelId) {
            this.type = type;
            this.param = levelId;
        }

        public int getType() {
            return type;
        }

        public int getParam() {
            return param;
        }
    }

    public int getLevelId() {
        return levelId;
    }

    public int getType() {
        return type;
    }

    public boolean isTheme() {
        return type == NewMiniGameLevelType.Theme.id();
    }

    public List<Reward> getRewardList() {
        return rewardList;
    }

    public List<UnlockConf> getUnlock() {
        return unlock;
    }

    public int getRefreshRate() {
        return refreshRate;
    }

    public int getCost() {
        return cost;
    }
}
