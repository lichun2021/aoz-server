package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class HeroSkillConf extends MessageBase {
    int gid;
    int type;
    int maxLevel;
    int pieceId;
    int pieceCount;
    int sort;
    int quality;
    
    List<Integer> effectList;
    List<Integer> effectValues;
    String preview;
    
    
    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        type = row.getCellByName("type").getInt();
        maxLevel = ConfUtil.getDataLevel(row.getCellByName("maxLevel").getInt());
        this.pieceId = row.getCellByName("piecesID1").getInt();
        this.pieceCount = row.getCellByName("pieces").getInt();
        this.sort = row.getCellByName("sort").getInt();
        this.quality = row.getCellByName("quality").getInt();
        this.effectList = new ArrayList<Integer>();
        String[] effectArray = row.getCellByName("effect").getString().split(";");
        for(String effect : effectArray){
            effectList.add(Integer.valueOf(effect));
        }
        this.effectValues = new ArrayList<Integer>();
        String[] effectValueArray = row.getCellByName("effectValue").getString().split(",");
        for(String effectValue : effectValueArray){
            effectValues.add(Integer.valueOf(effectValue));
        }
        preview = row.getString("battleSpellPreview");
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }


    @MessageField(name = "m_lv")
    public int getMaxLevel() {
        return maxLevel;
    }


    @MessageField(name = "p_id")
    public int getPieceId() {
        return pieceId;
    }
    
    @MessageField(name = "p_co")
    public int getPieceCount(){
        return pieceCount;
    }
    
    @MessageField(name = "e_l")
    public List<Integer> getEffectList(){
        return effectList;
    }
    
    @MessageField(name = "e_v")
    public List<Integer> getEffectValues(){
        return effectValues;
    }
    
    @MessageField(name = "so")
    public int getSort(){
        return sort;
    }
    
    @MessageField(name = "qua")
    public int getQuality(){
        return quality;
    }

    @MessageField(name = "pr")
    public String getPreview() {
        return preview;
    }
}
