package com.camelgames.doomsdayserver.configs.dungeonexplorer;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerCellObject;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;

/**
 * @ClassName DungeonNineteenthCellConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.dungeonexplorer
 * @Description: 每一个位置的格子原型
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/3/23
 * @Version V1.1.0
 */
public class DungeonNineteenthCellConf extends MessageBase {

    private int cellId;
    private int cellType;
    private int gid;
    private int level;
    private int cnt;
    private String addons;
    private long transferGid;

    public void init(Row row) {
        this.cellId = row.getInt("num");
        List<Integer> datas = GameUtility.convertStringToList(row.getString("data"), Integer.class);
        if (datas.size() == 0) {
            this.gid = 0;
            this.level = 0;
            this.cnt = 0;
            this.cellType = DungeonExplorerCellObject.CellType.None.getType();
        } else if (datas.size() == 2) {
            this.gid = datas.get(0);
            this.level = ConfUtil.getDataLevel(datas.get(1));
            this.cnt = 1;

            transferGid = DungeonExplorerItemConf.transferItemIdByLevel(this.gid, this.level);
            DungeonExplorerItemConf itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferGid);
            if (itemConf != null) {
                DungeonExplorerCellObject.CellType transferType = DungeonExplorerCellObject.CellType.getCellTypeByTwoOriginalValue(itemConf.getType(), itemConf.getSubType());
                this.cellType = transferType.getType();
            } else {
                DungeonExplorerMonsterConf monsterConf = ConfigManager.getInstance().getDungeonExplorerMonsterConfMap().get(transferGid);
                if (monsterConf != null) {
                    this.cellType = monsterConf.getTransferType();
                }
            }
        } else {
            throw new IllegalArgumentException("DungeonNineteenthCellConf conf error");
        }

        this.addons = row.getString("addons");
    }

    public int getCellId() {
        return cellId;
    }

    public int getCellType() {
        return cellType;
    }

    public int getGid() {
        return gid;
    }

    public int getLevel() {
        return level;
    }

    public int getCnt() {
        return cnt;
    }

    public String getAddons() {
        return addons;
    }

    public long getTransferGid() {
        return transferGid;
    }
}
