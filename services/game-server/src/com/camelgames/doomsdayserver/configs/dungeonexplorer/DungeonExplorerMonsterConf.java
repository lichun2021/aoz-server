package com.camelgames.doomsdayserver.configs.dungeonexplorer;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class DungeonExplorerMonsterConf extends MessageBase {
    int gid;
    int level;
    int count;
    int iconId;
    float scale;
    int type;
    int subType;
    /**
     * 第二个参数需要在使用的时候进行配置等级的转换。
     */
    List<Integer> dropBuffs = Lists.newArrayList();
    /**
     * 需要注意,在新加的finalBoss的效果值实际的意义是前置怪物的限制,对数字数组的第二位需要做ConfUtil.getDataLevel处理后使用
     */
    List<Integer> effectValues;
    boolean canSee;
    boolean canSkip;
    long basicPower;
    int basicPartNum;
    List<Integer> soldiers = Lists.newArrayList();
    String resName;
    long transferGid;
    int transferType;
    List<Long> preLimitBossIds = Lists.newArrayList();

    private Map<Integer, Integer> soldierMap = Maps.newHashMap();

    public static final int subTypeRay = 3;

    public void init(Row row) {
        gid = row.getInt("gid", 0);
        level = ConfUtil.getDataLevel(row.getInt("level", 0));
        count = 1;
        iconId = row.getInt("icon", 0);
        scale = row.getFloat("scale");
        subType = row.getInt("subType", 1);
        type = row.getInt("type", 1);
        dropBuffs = GameUtility.convertStringToList(row.getString("buff"), Integer.class);
        dropBuffs = Collections.unmodifiableList(dropBuffs);
        effectValues = GameUtility.convertStringToList(row.getString("effectValue"), Integer.class);
        effectValues = Collections.unmodifiableList(effectValues);
        if (type == 4) {
            int size = effectValues.size();
            for (int i = 0; i < size; i += 2) {
                preLimitBossIds.add(DungeonExplorerItemConf.transferItemIdByLevel(effectValues.get(i), ConfUtil.getDataLevel(effectValues.get(1))));
            }
        }
        canSee = row.getInt("canSee", 0) == 1 ? true : false;
        canSkip = row.getInt("canSkip", 0) == 1 ? true : false;
        basicPower = row.getInt("basicPower", 100);
        basicPartNum = row.getInt("basicComponents", 10);
        soldiers = GameUtility.convertStringToList(row.getString("soldiers"), Integer.class);
        soldiers = Collections.unmodifiableList(soldiers);
        resName = row.getString("resName");
        transferGid = DungeonExplorerItemConf.transferItemIdByLevel(gid, level);
        int size = soldiers.size();
        for (int index = 0; index < size; index += 2) {
            soldierMap.put(soldiers.get(index), soldiers.get(index + 1));
        }
        transferType = 20000 + type;
    }

    public long getPowerByUserGrow(DungeonExplorerPlayerGrowConf growConf) {
        long masterPowerByUser = this.getBasicPower() * growConf.getPowerRatio() / 1000L;
        return masterPowerByUser;
    }

    public Map<Integer, Integer> getSoldierMap() {
        return soldierMap;
    }

    public int getGid() {
        return gid;
    }

    public int getLevel() {
        return level;
    }

    public int getIconId() {
        return iconId;
    }

    public int getType() {
        return type;
    }

    public int getSubType() {
        return subType;
    }

    public List<Integer> getDropBuffs() {
        return dropBuffs;
    }

    public boolean isCanSee() {
        return canSee;
    }

    public boolean isCanSkip() {
        return canSkip;
    }

    public long getBasicPower() {
        return basicPower;
    }


    public int getBasicPartNum() {
        return basicPartNum;
    }

    public List<Integer> getSoldiers() {
        return soldiers;
    }

    public String getResName() {
        return resName;
    }

    public float getScale() {
        return scale;
    }

    public long getTransferGid() {
        return transferGid;
    }

    public List<Integer> getEffectValues() {
        return effectValues;
    }

    public int getCount() {
        return count;
    }

    public int getTransferType() {
        return transferType;
    }

    public List<Long> getPreLimitBossIds() {
        return preLimitBossIds;
    }
}
