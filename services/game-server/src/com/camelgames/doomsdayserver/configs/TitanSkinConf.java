package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class TitanSkinConf extends MessageBase {
    int gid;
	List<TitanSkinLevelConf> levelConfs = Lists.newArrayList();
    
    public static class TitanSkinLevelConf extends MessageBase {
    	int starLv;
        int titanType;
        int itemGid;
    	int itemNum;
    	int power;
		List<Integer> attributeEffect = Lists.newArrayList();
		public TitanSkinLevelConf() {
			
		}

    	public TitanSkinLevelConf(Row row) {
            starLv = row.getCellByName("starLv").getInt();

            titanType = row.getCellByName("titanType").getInt();
            itemGid = row.getCellByName("itemGid").getInt();
            itemNum = row.getCellByName("itemNum").getInt();
            power = row.getCellByName("power").getInt();
            if(!StringUtil.isNullOrTrimEmpty(row.getCellByName("attributeEffect").getString())) {
            	attributeEffect = GameUtility.convertStringToList(row.getCellByName("attributeEffect").getString(), Integer.class);
            }
        }
    	

    	@MessageField(name = "s_lv")
    	public int getStarLv() {
    		return starLv;
    	}

    	@MessageField(name = "t_type")
    	public int getTitanType() {
    		return titanType;
    	}

    	@MessageField(name = "i_gid")
    	public int getItemGid() {
    		return itemGid;
    	}

    	@MessageField(name = "i_num")
    	public int getItemNum() {
    		return itemNum;
    	}

    	@MessageField(name = "att_eff")
    	public List<Integer> getAttributeEffect() {
    		return attributeEffect;
    	}
    	@MessageField(name = "power")
    	public int getPower() {
			return power;
		}

    }
    
    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt();
    }
    
    @MessageField(name = "gid")
    public int getGid() {
		return gid;
	}

    @MessageField(name = "lv_confs")
	public List<TitanSkinLevelConf> getLevelConfs() {
		return levelConfs;
	}
    
    public void addLevelConf(Row row) {
    	TitanSkinLevelConf levelConf = new TitanSkinLevelConf(row);
    	levelConfs.add(levelConf);
    }
    
    public TitanSkinLevelConf getMinLevelConf() {
    	return levelConfs.get(0);
    }
    
    public TitanSkinLevelConf getMaxLevelConf() {
    	return levelConfs.get(levelConfs.size()-1);
    }
    
    public TitanSkinLevelConf geTitanSkinLevelConf(int level) {
    	for(TitanSkinLevelConf levelConf : levelConfs) {
    		if(levelConf.getStarLv() == level) {
    			return levelConf;
    		}
    	}
    	return null;
    }

}
