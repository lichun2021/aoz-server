package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode.BattleFieldNodeType;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.MathUtils;

public class AllianceWarNodeConf extends MessageBase {
    @MessageField(name = "id")
    public int id;
    public NodeTypeConf confType;
    @MessageField(name = "x")
    public float left;
    @MessageField(name = "y")
    public float top;
    @MessageField(name = "ty")
    public String typeStr;

    private AllianceWarNodeBuffConf buffConf;
    private List<Integer> npcTroopIds = new ArrayList<Integer>();

    static enum NodeTypeConf {
        SC("SC", BattleFieldNodeType.AlliWarHeadquarters), // 大本营,进攻
        N("N", BattleFieldNodeType.AlliWarTower), // 塔
        TC("TC", BattleFieldNodeType.AlliWarHeadquarters), // 大本营,防守
        ;

        private String value;
        private BattleFieldNodeType type;

        private NodeTypeConf(String str, BattleFieldNodeType type) {
            this.value = str;
            this.type = type;
        }

        public String getValue() {
            return value;
        }

        public BattleFieldNodeType getType() {
            return type;
        }

        public static NodeTypeConf getByStr(String str) {
            for (NodeTypeConf conf : NodeTypeConf.values()) {
                if (conf.value.equalsIgnoreCase(str)) {
                    return conf;
                }
            }
            return null;
        }
    }

    public AllianceWarNodeConf() {
    }

    public AllianceWarNodeConf(Map map) {
        id = MathUtils.parseInt(map.get("id"));
        confType = NodeTypeConf.getByStr(String.valueOf(map.get("ty")));
        typeStr = confType.getValue();
        left = Float.parseFloat(String.valueOf(map.get("x")));
        top = Float.parseFloat(String.valueOf(map.get("y")));

        Map proMap = (Map) map.get("pro");
        if (proMap != null) {
            int count = MathUtils.parseInt(proMap.get("c"));
            int effType = MathUtils.parseInt(proMap.get("ty"));
            double effVal = Double.parseDouble(String.valueOf(proMap.get("e")));
            try {
                if (effType > 0) {
                    buffConf = new AllianceWarNodeBuffConf(count, effType, effVal);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            List troopList = (List) proMap.get("f");
            if (troopList != null) {
                List<Integer> readInts = new ArrayList<Integer>();
                for (Object obj : troopList) {
                    String str = obj.toString();
                    if (StringUtils.isBlank(str)) {
                        if (readInts.size() > 0) {
                            npcTroopIds.add(readInts.get(readInts.size() - 1));
                        }
                        readInts.clear();
                    } else {
                        readInts.add(MathUtils.parseInt(str));
                    }
                }
                if (readInts.size() > 0) {
                    npcTroopIds.add(readInts.get(readInts.size() - 1));
                }
            }
        }
    }

    public int getId() {
        return id;
    }

    public float getLeft() {
        return left;
    }

    public float getTop() {
        return top;
    }

    public int getIndex() {
        return id;
    }

    public List<Integer> getNpcTroopIds() {
        return Collections.unmodifiableList(npcTroopIds);
    }

    public AllianceWarNodeBuffConf getBuffConf() {
        return buffConf;
    }

    public boolean isLeftHeader() {
        return confType == NodeTypeConf.SC;
    }

    public boolean isRightHeader() {
        return confType == NodeTypeConf.TC;
    }

    public double getBuffEffectValue() {
        if (buffConf != null) {
            return buffConf.getEffect();
        } else {
            return 0;
        }
    }

    public boolean hasRandomBuff() {
        if (buffConf == null) {
            return false;
        } else {
            return buffConf.isRandomNotGood();
        }
    }

    public BattleFieldNodeType getBattleFieldNodeType() {
        return confType.getType();
    }
}
