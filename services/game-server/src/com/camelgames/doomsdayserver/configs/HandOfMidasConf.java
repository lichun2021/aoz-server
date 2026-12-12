package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerCellObject;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerItemConf;
import com.google.common.collect.Lists;

public class HandOfMidasConf extends PaymentConf {
    protected List<Reward> rewards;

    public HandOfMidasConf(Row row, int index) {
        super(row, index);
        this.rewards = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
    }

    public void setRewards(List<Reward> rewards) {
        this.rewards = rewards;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public List<Integer> transferRewardToArray(List<Reward> rewards) {
        List<Integer> rewardArr = Lists.newArrayList();
        for (Reward r : rewards) {
            long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(r.getId(), r.getLevel());
            DungeonExplorerItemConf itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferGid);
            if (itemConf != null && DungeonExplorerCellObject.CellType.getCellTypeByTwoOriginalValue(itemConf.getType(), itemConf.getSubType()) == DungeonExplorerCellObject.CellType.PickBuff) {
                continue;
            }
            rewardArr.add(r.getId());
            rewardArr.add(r.getLevel());
            rewardArr.add(r.getCount());
        }
        return rewardArr;
    }


}
