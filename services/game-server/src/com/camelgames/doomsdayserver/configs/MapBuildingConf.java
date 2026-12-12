package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.List;

public class MapBuildingConf extends MessageBase implements Comparable<MapBuildingConf> {
    int gid;
    int type;
    int level;
    int width;
    int height;
    Integer rotate;
    float scale;
    Float offset;
    String res;
    String destroyRes;
    int category;
    float nameHeight;
    String effectString;
    //bufftype value 
    List<Integer> buffEffectList;

    public MapBuildingConf() {
    }

    public void init(Row row) {
        this.type = this.gid = row.getCellByName("gid").getInt();
        this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        this.width = row.getCellByName("width").getInt(0);
        this.height = row.getCellByName("height").getInt(0);
        this.scale = row.getCellByName("scale").getFloat(0);
        this.res = row.getCellByName("res").getString();
        this.destroyRes = row.getCellByName("destroy_res").getString();
        this.category = row.getCellByName("category").getInt();
        String offsetStr = row.getCellByName("offset").getString();
        this.offset = StringUtil.isNullOrTrimEmpty(offsetStr) ? null : Float.parseFloat(offsetStr);
        this.nameHeight = row.getCellByName("nameHeight").getFloat(0);
        int rotateVal = row.getCellByName("rotate").getInt(-1);
        if (rotateVal != -1) {
            this.rotate = rotateVal;
        }
        this.effectString = row.getCellByName("effect").getString();
        buffEffectList = Lists.newArrayList();
        if(!StringUtil.isNullOrTrimEmpty(this.effectString)){
        	String[] effectArray = this.effectString.split(";");
        	for(String s : effectArray){
        		String[] eff = s.split(",");
        		buffEffectList.add(Integer.valueOf(eff[0]));
        		buffEffectList.add(Integer.valueOf(eff[1]));
        	}
        }

        if (this.type == GlobalType.mapCity.id() || this.type == GlobalType.mapAllianceCity.id()) {
            if (this.width != 2 || this.height != 2) {
                //联盟迁城坐标计算需要保证玩家主城/联盟主殿的长度为2，否则会导致计算错误
                LoggerService.error("map building %s level %d height or width not 2! AllianceMove pos check will wrong!", GlobalType.get(this.type).toString(),
                        this.level);
            }
        }
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "w")
    public int getWidth() {
        return width;
    }

    @MessageField(name = "h")
    public int getHeight() {
        return height;
    }

    @MessageField(name = "scal")
    public float getScale() {
        return scale;
    }

    @MessageField(name = "res")
    public String getRes() {
        return res;
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "destroy_res")
    public String getDestroyRes() {
        return destroyRes;
    }

    @MessageField(name = "cate")
    public int getCategory() {
        return category;
    }

    @MessageField(name = "rotate")
    public Integer getRotate() {
        return rotate;
    }

    @MessageField(name = "offset")
    public Float getOffset() {
        return offset;
    }

    @MessageField(name = "n_h")
    public float getNameHeight() {
        return nameHeight;
    }
    
    @MessageField(name = "eff_l")
    public List<Integer> getBuffEffectList(){
    	return buffEffectList;
    }

    @Override
    public int compareTo(MapBuildingConf o) {
        if (this.getGid() < o.getGid()) {
            return -1;
        } else if (this.getGid() > o.getGid()) {
            return 1;
        }

        if (this.getLevel() < o.getLevel()) {
            return -1;
        } else if (this.getLevel() > o.getLevel()) {
            return 1;
        } else {
            return 0;
        }
    }

    @MessageField(name = "cand")
    public boolean canDemolish() {
        AllianceBuildingConf allianceBuildingConf = ConfigManager.getInstance().getAllianceBuildingConfMap().get(gid);
        if (allianceBuildingConf == null) {
            return false;
        } else {
            return ConfigManager.getInstance().getAllianceBuildingConfMap().get(gid).canDemolish();
        }
    }

    @MessageField(name = "alli")
    public AllianceBuildingConf getAllianceBuildingConf() {
        return ConfigManager.getInstance().getAllianceBuildingConfMap().get(gid);
    }

    @MessageField(name = "farm_point")
    public FarmPointConf.FarmPointLevelConf getResourceConf() {
        FarmPointConf farmPointConf = ConfigManager.getInstance().getFarmPointConfMap().get(gid);
        if (farmPointConf == null) {
            return null;
        } else {
            return farmPointConf.getLevelConfs().get(level);
        }
    }

    @MessageField(name = "npc1")
    public NpcConf getNpc1Conf() {
        if (gid == GlobalType.mapNpc1.getId()) {
            return NpcConfManager.getInstance().getNpcConfig(gid, level);
        } else {
            return null;
        }
    }

    @MessageField(name = "npc4")
    public List<NpcConf> getNpc4Conf() {
        if (gid == GlobalType.mapNpc4.getId()) {
            return NpcConfManager.getInstance().getNpcConfigs(gid);
        } else {
            return null;
        }
    }

    @MessageField(name = "npc6")
    public NpcConf getNpc6Conf() {
        if (gid == GlobalType.mapNpc6_1.getId()) {
            return NpcConfManager.getInstance().getNpcConfig(gid, level);
        } else if (gid == GlobalType.mapNpc6_2.getId()) {
            return NpcConfManager.getInstance().getNpcConfig(gid, level);
        } else {
            return null;
        }
    }

    @MessageField(name = "ty")
    public int getType() {
        return type;
    }

}
