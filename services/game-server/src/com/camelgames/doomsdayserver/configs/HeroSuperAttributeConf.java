package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class HeroSuperAttributeConf extends MessageBase {
    private int id;
    private int group;
    private int rank;
    private int rankWeight;
    private int effectGid;
    private int tag;
    private List<Integer> effectValues;
    private List<Integer> fightPowers;
    private List<Integer> pieceStageWeight;
    
    public void init(Row row) {
        id = row.getCellByName("ID").getInt();
        group = row.getCellByName("group").getInt();
        rank = row.getCellByName("rank").getInt();
        rankWeight = row.getCellByName("rankWeight").getInt();
        effectGid = row.getCellByName("effect").getInt();
        tag = row.getCellByName("tag").getInt();
        effectValues = splitToList(row.getCellByName("effectValue").getString());
        fightPowers = splitToList(row.getCellByName("fightPower").getString());
        pieceStageWeight = splitToList(row.getCellByName("pieceStageWeight").getString());
    }
    
    private List<Integer> splitToList(String raw) {
        List<Integer> res = new ArrayList<>();
        if (raw != null && !raw.isEmpty()) {
            String[] values = raw.split(",");
            for (String s : values) {
                res.add(Integer.parseInt(s));
            }
        }
        return res;
    }
    
    @MessageField(name="id")
    public int getId() {
        return id;
    }
    
    @MessageField(name = "gid")
    public int getGid() {
        return effectGid;
    }
    
    @MessageField(name = "grp")
    public int getGroup() {
        return group;
    }
    
    @MessageField(name = "rnk")
    public int getRank() {
        return rank;
    }
    
    @MessageField(name = "wgt")
    public int getRankWeight() {
        return rankWeight;
    }
    
    @MessageField(name = "tag")
    public int getTag() {
        return tag;
    }
    
    @MessageField(name = "ev")
    public List<Integer> getEffectValues() {
        return effectValues;
    }
    
    @MessageField(name = "fp")
    public List<Integer> getFightPowers() {
        return fightPowers;
    }
    
    public int getEffectValue(int pos) {
        if (pos >= effectValues.size()) return -1;
        return effectValues.get(pos);
    }
    
    public int getFightPower(int pos) {
        if (pos >= fightPowers.size()) return -1;
        return fightPowers.get(pos);
    }
    
    public int getPieceStageWeight(int stage) {
        if (stage == 0 || pieceStageWeight.isEmpty()) {
            return rankWeight;
        }
        if (stage > pieceStageWeight.size()) {
            return pieceStageWeight.get(pieceStageWeight.size()-1);
        }
        return pieceStageWeight.get(stage-1);
    }
}