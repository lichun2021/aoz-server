package com.camelgames.doomsdayserver.service.battle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopWarriorData;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.rpc.RPCExceptions;

public class TroopFormation {
    final public static int battleFieldWidth = 20;
    final public static int battleFieldHeight = 24;
    final public static int startY = 8;
    final public static int enterBattleInterval = 1000;
    List<List<FormationSquare>> squares = new ArrayList<List<FormationSquare>>();
    int[] xConfig = new int[] { (int) (battleFieldWidth * 0.6), (int) (battleFieldWidth * 0.4), (int) (battleFieldWidth * 0.2), (int) (battleFieldWidth * 0.8) };
    boolean fixPosition = false;

    public TroopFormation(long sourceId, Map<Integer, Integer> soldiers) {
        this(sourceId, soldiers, false);
    }

    public TroopFormation(long sourceId, Map<Integer, Integer> soldiers, boolean fixPosition) {
        this.fixPosition = fixPosition;
        Map<Integer, Double> soldierDoubleMap = new HashMap<Integer, Double>();
        for (Integer key : soldiers.keySet()) {
            soldierDoubleMap.put(key, new Double(soldiers.get(key)));
        }
        buildSquares(sourceId, soldierDoubleMap);
    }

    public TroopFormation() {

    }

    public static TroopFormation createFloatNpcFormation(long sourceId, Map<Integer, Double> soldiers) {
        TroopFormation formation = new TroopFormation();
        formation.buildSquares(sourceId, soldiers);
        return formation;
    }

    private void buildSquares(long sourceId, final Map<Integer, Double> soldiers) {
        Map<String, FormationSquare> formationSquareMap = new HashMap<String, FormationSquare>();

        for (Integer type : WarriorConfManager.getInstance().getWarriorConfMap().keySet()) {
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(type);
            if (!fixPosition && !soldiers.containsKey(type)) {
                continue;
            }
            String key = conf.getWtype() + "_" + conf.getGroupId();
            FormationSquare square = formationSquareMap.get(key);
            if (square == null) {
                square = new FormationSquare();
                square.sourceId = sourceId;
                square.row = conf.getBattleRow();
                square.rowOrder = conf.getBattleRowOrder();
                if (GlobalType.isTitan(type)) {
                    square.fixPosition = true;
                }
                formationSquareMap.put(key, square);
            }
            if (soldiers.containsKey(type)) {
                square.soldiers.put(type, soldiers.get(type));
            }
        }
        List<FormationSquare> formationSquares = new ArrayList<FormationSquare>(formationSquareMap.values());
        Collections.sort(formationSquares, new Comparator<FormationSquare>() {
            @Override
            public int compare(FormationSquare o1, FormationSquare o2) {
                int value1 = o1.row * 100 + o1.rowOrder;
                int value2 = o2.row * 100 + o2.rowOrder;
                if (value1 == value2) {
                    return 0;
                } else {
                    return value2 - value1;
                }
            }
        });

        squares.add(new ArrayList<FormationSquare>());
        for (FormationSquare square : formationSquares) {
            List<FormationSquare> currentRow = squares.get(squares.size() - 1);
            if (currentRow.size() >= ConstantConfig.troop_row_square_count || (!currentRow.isEmpty() && currentRow.get(0).row != square.row)) {
                currentRow = new ArrayList<FormationSquare>();
                squares.add(currentRow);
            }
            currentRow.add(square);
        }
        List<List<FormationSquare>> squares2 = new ArrayList<List<FormationSquare>>(squares);
        for (List<FormationSquare> squareList : squares2) {
            boolean emptyRow = true;
            for (int i = 0; i < squareList.size(); i++) {
                FormationSquare square = squareList.get(i);
                if (!square.soldiers.isEmpty()) {
                    emptyRow = false;
                }
            }
            if (emptyRow) {
                squares.remove(squareList);
            }
        }
        int squareIndex = 0;
        for (List<FormationSquare> squareList : squares) {
            for (int i = 0; i < squareList.size(); i++) {
                FormationSquare square = squareList.get(i);
                if (fixPosition || square.fixPosition) {
                    square.y = square.row * 2;
                    square.x = xConfig[xConfig.length - Math.min(xConfig.length, Math.max(1, square.rowOrder))];
                } else {
                    square.y = startY - squareIndex * 2;
                    square.x = xConfig[i];
                }
            }
            squareIndex++;
        }
        LoggerService.trace("formation {}", squares);
    }

    public BattleTroopData buildData(BattleTroopData armyData, BattleFieldPosition enterField) {
        for (int i = 0; i < squares.size(); i++) {
            List<FormationSquare> squareList = squares.get(i);
            for (FormationSquare square : squareList) {
                if (!square.soldiers.isEmpty()) {
                    BattleTroopWarriorData groupData = square.getData(enterField);
                    //groupData.enterTimeOffset = 0;
                    //groupData.enterFrameOffset = groupData.enterTimeOffset / ConstantConfig.battle_frame_time;
                    armyData.warriors.add(groupData);
                }
            }
        }
        return armyData;
    }

    public class FormationSquare {
        int groupId;
        int row;
        int rowOrder;
        Map<Integer, Double> soldiers = new HashMap<Integer, Double>();
        int x;
        int y;
        long sourceId;
        int squareWidth;
        int squareHeight;
        boolean fixPosition = false;

        BattleTroopWarriorData getData(BattleFieldPosition fieldPosition) {

            BattleTroopWarriorData data = new BattleTroopWarriorData();
            data.soldiers = soldiers;
//            data.x = x;
//            data.y = y;
            data.sourceId = sourceId;
            switch (fieldPosition) {
            case top:
                //data.y = battleFieldHeight - data.y;
                break;
            case right:
            case left:
                throw RPCExceptions.unknow();
            default:
                break;
            }
            return data;
        }

        @Override
        public String toString() {
            return getData(BattleFieldPosition.bottom).toString();
        }
    }

}
