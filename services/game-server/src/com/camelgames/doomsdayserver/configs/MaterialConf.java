package com.camelgames.doomsdayserver.configs;

import java.util.List;

import org.msgpack.annotation.Message;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class MaterialConf extends MessageBase {

    int gid;
    String name;
    String desc;
    String icon;
    List<MaterialLevelConf> levelConfs = Lists.newArrayList();

    @Message
    public class MaterialLevelConf extends MessageBase {

        int level;

        public MaterialLevelConf() {

        }

        public MaterialLevelConf(Row row) {
            this.level = ConfUtil.getDataLevel(row.getCellByName("lv").getInt(0));
        }

        @MessageField(name = "lvl")
        public int getLevel() {
            return level;
        }

    }

    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt();
        this.name = row.getCellByName("name").getString();
        this.desc = row.getCellByName("desc").getString();
        this.icon = row.getCellByName("icon").getString();
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "name")
    public String getName() {
        return name;
    }

    @MessageField(name = "desc")
    public String getDesc() {
        return desc;
    }

    @MessageField(name = "icon")
    public String getIcon() {
        return icon;
    }

    @MessageField(name = "lvs")
    public List<MaterialLevelConf> getLevelConfs() {
        return levelConfs;
    }

    public void setLevelConfs(List<MaterialLevelConf> levelConfs) {
        this.levelConfs = levelConfs;
    }

    public void addMaterialLevelConf(Row row) {
        MaterialLevelConf lvlConf = new MaterialLevelConf();
        this.levelConfs.add(lvlConf);
    }

    public MaterialLevelConf getMaterialLevelConf(int level) {
        for (MaterialLevelConf conf : this.levelConfs) {
            if (conf.getLevel() == level)
                return conf;
        }
        return null;
    }

}
