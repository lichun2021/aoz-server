package com.camelgames.doomsdayserver.lua.server.BattleEngine;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DWarriorType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SoldierRow;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.WarriorPBConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfigManager;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopWarriorData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.TreeMap;

public strictfp class BattleHelper {
    public final static int FPS = 50;
    public final static double FixedFrameTime = 1d / BattleHelper.FPS;
    public final static int PrepareCount = 3 * BattleHelper.FPS;
    public final static double DefaultAttackCD = 2;

    public final static int RowCount = 32;
    public final static int ColumnCount = 18;
    public final static int RowCount_Half = BattleHelper.RowCount / 2;
    public final static int ColumnCount_Half = BattleHelper.ColumnCount / 2;
    
    
    public final static double CenterRowOffset = 2.5;
    public final static double RowOffset = 1.5;    
    public final static double ColOffset = 1.5;        
    public final static double ColOffsetSmall = 1.25;
    
    public final static double SpellPosScale = 100;

    public final static double EvadeCountLimitFactor = 1d / 3000;
    public final static double AttackCriticalDamageRate = 1.5d;
    
    public final static int GridToPathScale = 4;
    

    /*
    下面这些代码应该是修改在这个类里面的默认
    local rawPairs = pairs
    local function defaultComp( op1, op2 )
    local type1 = type(op1)
    
    if type1 == "number" or type1 == "string" then
        return op1 < op2
    else -- ����ʣ�µ�:  function, table, thread, userdata
        return tostring(op1) < tostring(op2)  -- tostring��Ƚ��ַ���
    end
    end
    
    BattlePairs = function(tbl)
    local keys = {}
    for key, _ in rawPairs(tbl) do
        table.insert(keys, key)
    end
    
    table.sort(keys, defaultComp)
    
    local i = 0
    local iter = function ()
        i = i + 1
        if i <= #keys then
            local k = keys[i]
            return k, tbl[k]
        else
            return nil
        end
    end
    return iter
    end
    
    
    local pairs = BattlePairs
     
     */

    public static int EngineToPath(double value) {
        int result = (int) Math.round(value * BattleHelper.GridToPathScale);
        if (result < 1) {
            result = 1;
        }
        return result;
    }

    public static double PathToEngine(double value) {
        return value / BattleHelper.GridToPathScale;
    }

    /*
    function BattleHelper.GetDistance(x1, y1, x2, y2)
    return math.abs(x1 - x2) + math.abs(x2, y2)
    end
     
     */
    public static class WarriorData {
        public long sourceId;
        public TreeMap<Integer, Double> soldiers;
        public double totalCount;
        public int gid;
        public WarriorPBConfig config;
        public DWarriorType type;
        public double x;
        public double y;
        public Double immeDeadFrame;
        public TreeMap<Long, Double> player2Rate;

        public WarriorData() {}

        public WarriorData(long sourceId, TreeMap<Integer, Double> soldiers, double totalCount, int gid, WarriorPBConfig config,
                           DWarriorType type, double x, double y, Double immeDeadFrame, TreeMap<Long, Double> player2Rate) {
            this.sourceId = sourceId;
            this.soldiers = soldiers;
            this.totalCount = totalCount;
            this.gid = gid;
            this.config = config;
            this.type = type;
            this.x = x;
            this.y = y;
            this.immeDeadFrame = immeDeadFrame;
            this.player2Rate = player2Rate;
        }
    }

    public static void SortWarriors(List<WarriorData> warriors) {
        int count = warriors.size();
        for (int i = 0; i < count; ++i) { //Lua下标从1开始
            for (int j = 0; j < count - i - 1; ++j) { //Lua下标从1开始
                int data1 = warriors.get(j).config.battleRow * 1000 + warriors.get(j).config.wtype.id();
                int data2 = warriors.get(j + 1).config.battleRow * 1000 + warriors.get(j + 1).config.wtype.id();
                if (data1 > data2) {
                    WarriorData temp = warriors.get(j);
                    warriors.set(j, warriors.get(j + 1));
                    warriors.set(j + 1, temp);
                }
            }
        }
    }

    public static TreeMap<Integer, TreeMap<DWarriorType, List<WarriorData>>> ConvertWarriorListToRowTypes(List<WarriorData> warriors) {
        TreeMap<Integer, TreeMap<DWarriorType, List<WarriorData>>> rowTypes = new TreeMap<Integer, TreeMap<DWarriorType, List<WarriorData>>>();
        for (WarriorData warrior : warriors) {
            int row = warrior.config.battleRow;
            if (row == 0) {
                row = 1;
            }
            if (!rowTypes.containsKey(row)) {
                rowTypes.put(row, new TreeMap<>());
            }

            DWarriorType wtype = warrior.config.wtype;
            if (!rowTypes.get(row).containsKey(wtype)) {
                rowTypes.get(row).put(wtype, new ArrayList<BattleHelper.WarriorData>());
            }
            rowTypes.get(row).get(wtype).add(warrior);
        }
        return rowTypes;
    }

    public static TreeMap<Integer, Double> RowOffsetRate = new TreeMap<Integer, Double>() {
        {
            put(4, 0.5d);
        }
    };

    public static double GetRowOffsetRate(Integer rowType) {
        return rowType != null ? RowOffsetRate.getOrDefault(rowType, 1d) : 1d;
    }

    public static void PutTypeWarriorsInRow(TreeMap<DWarriorType, List<WarriorData>> typeWarriors, double row, Army army, Integer rowType, boolean hasTailRow) {
        boolean isAttack = army.IsAttackSide();
        boolean isTitan = rowType != null && rowType == SoldierRow.End.id();
        boolean changeStartCol = false;
        int count = typeWarriors.size();

        if (isTitan && count == 1 && hasTailRow) {
            if (typeWarriors.containsKey(DWarriorType.Titan_Bison)) {
                changeStartCol = true;
            }
            count = 2;
        }

        double offsetRate = isTitan ? 2 : 1;

        double startCol = BattleHelper.ColumnCount_Half - offsetRate * (count / 2d + (count - 1) * 0.25d - 0.5d);
        double endCol = startCol + (BattleHelper.ColOffset * offsetRate) * (count - 1d);
        double offset = BattleHelper.ColOffset * offsetRate;

        if (isAttack) {
            {
                double temp = startCol;
                startCol = endCol;
                endCol = temp;
            }
            offset = -offset;
        }

        if (rowType != null && rowType.intValue() == SoldierRow.Front.id()) {
            List<DWarriorType> types = new ArrayList<>(typeWarriors.keySet());

            int index = types.indexOf(DWarriorType.BioTech);
            if (index != -1) {
                int middleIndex = types.size() / 2; // local middleIndex = math.floor((#types + 1) / 2) Lua下标从1开始，Java从0开始
                {
                    DWarriorType temp = types.get(index);
                    types.set(index, types.get(middleIndex));
                    types.set(middleIndex, temp);
                }
            }

            for (DWarriorType wtype : types) {
                List<WarriorData> warriors = typeWarriors.get(wtype);
                for (WarriorData warrior : warriors) {
                    warrior.x = startCol;
                    warrior.y = row;
                    army.AddWarriorData(warrior);
                }
                startCol = startCol + offset;
            }
        } else {
            List<DWarriorType> wTypes;
            boolean hasBio;
            {
                Object[] wTypesAndBio = BattleHelper.GetBioTechCenter(typeWarriors);
                wTypes = (List<DWarriorType>) wTypesAndBio[0];
                hasBio = (Boolean) wTypesAndBio[1];
            }

            if (hasBio && !army.battleManager.isPvp) {
                offsetRate = 0.75d;
                startCol = BattleHelper.ColumnCount_Half - offsetRate * (count / 2d + (count - 1d) * 0.25d - 0.5d);
                endCol = startCol + (BattleHelper.ColOffset * offsetRate) * (count - 1d);
                offset = BattleHelper.ColOffset * offsetRate;

                if (isAttack) {
                    {
                        double temp = startCol;
                        startCol = endCol;
                        endCol = temp;
                    }
                    offset = -offset;
                }
            }
            if (changeStartCol) {
                startCol = startCol + offset;
            }
            for (DWarriorType wtype : wTypes) {
                List<WarriorData> warriors = typeWarriors.get(wtype);
                for (WarriorData warrior : warriors) {
                    warrior.x = startCol;
                    warrior.y = row;
                    army.AddWarriorData(warrior);
                }
                startCol = startCol + offset;
            }
        }
    }

    public static void GetWarriorPositionInternal(List<WarriorData> warriors, Army army) {
        TreeMap<Integer, TreeMap<DWarriorType, List<WarriorData>>> rowTypes = BattleHelper.ConvertWarriorListToRowTypes(warriors);
        boolean hasTailRow = rowTypes.containsKey(SoldierRow.Tail.id());
        boolean isAttack = army.IsAttackSide();
        double startRow = isAttack ? BattleHelper.RowCount / 2d - BattleHelper.CenterRowOffset : BattleHelper.RowCount / 2d + BattleHelper.CenterRowOffset;
        double rowOffset = isAttack ? -BattleHelper.RowOffset : BattleHelper.RowOffset;

        //--typeWarriors -- wtype warriors
        for (Entry<Integer, TreeMap<DWarriorType, List<WarriorData>>> entry : rowTypes.entrySet()) {
            int rowType = entry.getKey();
            TreeMap<DWarriorType, List<WarriorData>> typeWarriors = entry.getValue();
            BattleHelper.PutTypeWarriorsInRow(typeWarriors, startRow, army, rowType, hasTailRow);
            startRow = startRow + rowOffset * BattleHelper.GetRowOffsetRate(rowType);
        }
    }

    public static void GetWarriorsPositions(List<WarriorData> warriors, Army army) {
        //--if find in army, add now 
        for (int i = warriors.size() - 1; i >= 0; --i) { //Lua下标从1开始 
            WarriorData warrior = warriors.get(i);
            if (army.FindWarriorByType(warrior.type) != null) {
                army.AddWarriorData(warrior);
                warriors.remove(i);
            }
        }

        if (warriors.size() <= 0) {
            return;
        }

        BattleHelper.SortWarriors(warriors);

        if (army.warriors.size() == 0) {
            BattleHelper.GetWarriorPositionInternal(warriors, army);
        } else {
            BattleHelper.GetWarriorPositionForBattleEarly(warriors, army);
        }
    }

    public static class Row2LRTData {
        public Double left;
        public Double right;
        public Double row;
    }

    public static void GetWarriorPositionForBattleEarly(List<WarriorData> addWarriors, Army army) {
        TreeMap<Integer, TreeMap<DWarriorType, List<WarriorData>>> rowTypes = BattleHelper.ConvertWarriorListToRowTypes(addWarriors);

        boolean isAttack = army.IsAttackSide();

        TreeMap<Integer, Row2LRTData> row2LRT = new TreeMap<>();
        Double frontRow = null;
        boolean isFrontWarrior = true;
        if (army.warriors.size() > 0) {
            for (Warrior warrior : army.warriors) {
                int row = warrior.config.battleRow;
                if (!row2LRT.containsKey(row)) {
                    row2LRT.put(row, new Row2LRTData());
                }

                Row2LRTData data = row2LRT.get(row);

                if (data.left == null || warrior.x < data.left) {
                    data.left = warrior.x;
                }

                if (data.right == null || warrior.x > data.right) {
                    data.right = warrior.x;
                }

                if (isAttack) {
                    if (data.row == null || warrior.y > data.row) {
                        data.row = warrior.y;
                    }

                    if (frontRow == null || warrior.y > frontRow) {
                        frontRow = warrior.y;
                        isFrontWarrior = warrior.config.battleRow == 1;
                    }
                } else {
                    if (data.row == null || warrior.y < data.row) {
                        data.row = warrior.y;
                    }

                    if (frontRow == null || warrior.y < frontRow) {
                        frontRow = warrior.y;
                        isFrontWarrior = warrior.config.battleRow == 1;
                    }
                }
            }
        }

        if (!isFrontWarrior) {
            row2LRT.remove(1);
            //row2LRT.put(1, null); //TODO: 检查一下用法？
        }

        for (Entry<Integer, TreeMap<DWarriorType, List<WarriorData>>> entry : rowTypes.entrySet()) {
            int row = entry.getKey();
            TreeMap<DWarriorType, List<WarriorData>> warriorTypes = entry.getValue();
            if (row2LRT.get(row) != null) { //这里有点晕，可能有坑
                Row2LRTData data = row2LRT.get(row);
                boolean isLeft = isAttack;
                double left = data.left;
                double right = data.right;

                List<DWarriorType> wTypes;
                boolean hasBio;
                {
                    Object[] wTypesAndBio = BattleHelper.GetBioTechCenter(warriorTypes);
                    wTypes = (List<DWarriorType>) wTypesAndBio[0];
                    hasBio = (Boolean) wTypesAndBio[1];
                }

                for (DWarriorType wType : wTypes) {
                    List<WarriorData> warriors = warriorTypes.get(wType);
                    for (WarriorData warrior : warriors) {
                        warrior.x = isLeft ? left - BattleHelper.ColOffset : right + BattleHelper.ColOffset;
                        warrior.y = data.row;
                        army.AddWarriorData(warrior);
                        addWarriors.remove(warrior);
                    }
                    if (isLeft) {
                        left = left - BattleHelper.ColOffset;
                    } else {
                        right = right + BattleHelper.ColOffset;
                    }
                    isLeft = !isLeft;
                }

            } else {
                if (row == 1) {
                    double startRow = frontRow;
                    if (isAttack) {
                        startRow = startRow + BattleHelper.RowOffset;
                    } else {
                        startRow = startRow - BattleHelper.RowOffset;
                    }

                    for (List<WarriorData> warriors : warriorTypes.values()) {
                        for (WarriorData warrior : warriors) {
                            addWarriors.remove(warrior);
                        }
                    }
                    BattleHelper.PutTypeWarriorsInRow(warriorTypes, startRow, army, null, false);

                }
            }
        }
        if (addWarriors.size() > 0) {
            BattleHelper.GetWarriorPositionForBattleDefault(addWarriors, army);
        }
    }

    public static Object[] GetBioTechCenter(TreeMap<DWarriorType, List<WarriorData>> warriorTypes) {
        List<DWarriorType> result = new ArrayList<>();
        DWarriorType bioType = null;
        for (DWarriorType wtype : warriorTypes.keySet()) {
            if (wtype == DWarriorType.BioTech) {
                bioType = wtype;
            } else {
                result.add(wtype);
            }
        }

        if (bioType != null) {
            result.add(result.size() / 2, bioType); //table.insert(result, math.floor(#result / 2) + 1, bioType) Lua下标从1开始
        }

        return new Object[] { result, bioType != null };
    }

    public static void GetWarriorPositionForBattleDefault(List<WarriorData> warriors, Army army) {
        TreeMap<Integer, TreeMap<DWarriorType, List<WarriorData>>> rowTypes = BattleHelper.ConvertWarriorListToRowTypes(warriors);

        boolean isAttack = army.IsAttackSide();

        Double startRow = null, endRow = null;
        Warrior startWarrior = null, endWarrior = null;
        Double left = null, right = null;
        for (Warrior warrior : army.warriors) {
            if (isAttack) {
                if (startRow == null || warrior.y > startRow) {
                    startRow = warrior.y;
                    startWarrior = warrior;
                }
                if (endRow == null || warrior.y < endRow) {
                    endRow = warrior.y;
                    endWarrior = warrior;
                }
            } else {
                if (startRow == null || warrior.y < startRow) {
                    startRow = warrior.y;
                    startWarrior = warrior;
                }
                if (endRow == null || warrior.y > endRow) {
                    endRow = warrior.y;
                    endWarrior = warrior;
                }
            }

            if (left == null || warrior.x < left) {
                left = warrior.x;
            }

            if (right == null || warrior.x > right) {
                right = warrior.x;
            }
        }

        TreeMap<DWarriorType, List<WarriorData>> farWarriorTypes = rowTypes.get(3);
        if (farWarriorTypes != null) {
            if (endWarrior.config.battleRow >= 3) {
                double leftCol, rightCol;
                {
                    double[] leftAndRight = BattleHelper.GetLeftRightByRow(endRow, army.warriors);
                    leftCol = leftAndRight[0];
                    rightCol = leftAndRight[1];
                }
                leftCol = leftCol - BattleHelper.ColOffsetSmall;
                rightCol = rightCol + BattleHelper.ColOffsetSmall;

                boolean isLeft = BattleHelper.CheckAddToLeft(leftCol, rightCol);
                double row = isAttack ? endRow + 0.25d : endRow - 0.25d;

                for (Entry<DWarriorType, List<WarriorData>> entry : farWarriorTypes.entrySet()) {
                    DWarriorType wType = entry.getKey();
                    List<WarriorData> warriorDatas = entry.getValue(); //Lua支持局部变量覆盖，Java不支持，所以把warriors改名为warriorDatas
                    for (WarriorData warrior : warriorDatas) {
                        warrior.x = isLeft ? leftCol : rightCol;
                        warrior.y = row;
                        army.AddWarriorData(warrior);
                    }
                    if (isLeft) {
                        leftCol = leftCol - BattleHelper.ColOffsetSmall;
                    } else {
                        rightCol = rightCol + BattleHelper.ColOffsetSmall;
                    }
                    isLeft = BattleHelper.CheckAddToLeft(leftCol, rightCol);
                }
            } else {
                double row = isAttack ? endRow - 1.25d : endRow + 1.25d;
                BattleHelper.PutTypeWarriorsInRow(farWarriorTypes, row, army, null, false);
            }
        }

        rowTypes.remove(3);

        TreeMap<DWarriorType, List<WarriorData>> endWarriorTypes = rowTypes.get(4);
        if (endWarriorTypes != null) {
            double row = isAttack ? endRow - 1.25d : endRow + 1.25d;
            BattleHelper.PutTypeWarriorsInRow(endWarriorTypes, row, army, null, false);
        }
        rowTypes.remove(4);

        TreeMap<DWarriorType, List<WarriorData>> tailWarriorTypes = rowTypes.get(5);
        if (tailWarriorTypes != null) {
            double row = isAttack ? endRow - 1.75 : endRow + 1.75;
            BattleHelper.PutTypeWarriorsInRow(tailWarriorTypes, row, army, null, false);
        }
        rowTypes.remove(5);
        
        // -- 退后一点
        if (isAttack) {
            startRow = startRow - 0.5 * BattleHelper.RowOffset;
        } else {
            startRow = startRow + 0.5 * BattleHelper.RowOffset;
        }
        
        for (Entry<Integer, TreeMap<DWarriorType, List<WarriorData>>> entry : rowTypes.entrySet()) {
            int row = entry.getKey();
            TreeMap<DWarriorType, List<WarriorData>> warriorTypes = entry.getValue();
            double leftCol, rightCol;
            {
                double[] leftAndRight = BattleHelper.GetLeftRightByRow(startRow, army.warriors);
                leftCol = leftAndRight[0];
                rightCol = leftAndRight[1];
            }
            leftCol = leftCol - BattleHelper.ColOffset;
            rightCol = rightCol + BattleHelper.ColOffset;

            boolean isLeft = BattleHelper.CheckAddToLeft(leftCol, rightCol);

            for (Entry<DWarriorType, List<WarriorData>> entry1 : warriorTypes.entrySet()) {
                DWarriorType wType = entry1.getKey();
                List<WarriorData> warriorDatas = entry1.getValue(); //Lua支持局部变量覆盖，Java不支持，所以把warriors改名为warriorDatas
                for (WarriorData warrior : warriorDatas) {
                    warrior.x = isLeft ? leftCol : rightCol;
                    warrior.y = startRow;
                    army.AddWarriorData(warrior);
                }

                if (isLeft) {
                    leftCol = leftCol - BattleHelper.ColOffsetSmall;
                } else {
                    rightCol = rightCol + BattleHelper.ColOffsetSmall;
                }
                isLeft = BattleHelper.CheckAddToLeft(leftCol, rightCol);
            }

            if (isAttack) {
                startRow = startRow - BattleHelper.RowOffset;
            } else {
                startRow = startRow + BattleHelper.RowOffset;
            }
        }
    }

    public static boolean CheckAddToLeft(double leftCol, double rightCol) {
        double leftMargin = BattleHelper.ColumnCount_Half - leftCol;
        double rightMargin = rightCol - BattleHelper.ColumnCount_Half;

        if (leftMargin - rightMargin > 1) {
            return false;
        } else {
            return true;
        }
    }

    public static double[] GetLeftRightByRow(double row, List<Warrior> warriors) {
        Double minLeft = null;
        Double maxRight = null;
        Double left = null;
        Double right = null;

        for (Warrior warrior : warriors) {
            double dis = Math.abs(warrior.y - row);
            if (dis < 0.5d) {
                if (left == null || warrior.x < left) {
                    left = warrior.x;
                }

                if (right == null || warrior.x > right) {
                    right = warrior.x;
                }
            }

            if (minLeft == null || warrior.x < minLeft) {
                minLeft = warrior.x;
            }
            if (maxRight == null || warrior.x > maxRight) {
                maxRight = warrior.x;
            }
        }

        return new double[] { left != null ? left.doubleValue() : minLeft.doubleValue(), right != null ? right.doubleValue() : maxRight.doubleValue() };
    }

    public static WarriorData GetWarriorData(long sourceId, TreeMap<Integer, Double> soldiers) {
        WarriorData result = new WarriorData();
        result.sourceId = sourceId;
        result.soldiers = soldiers;

        result.totalCount = 0;
        for (Double count : soldiers.values()) {
            result.totalCount = result.totalCount + count;
        }

        result.gid = soldiers.keySet().iterator().next();
        result.config = BattleConfigManager.GetWarriorConfig(result.gid);
        result.type = result.config.wtype;

        return result;
    }

    public static double GetPopulationForTroop(BattleTroopData troop) {
        troop.population = 0;

        for (BattleTroopWarriorData v : troop.warriors) {
            v.soldiers.forEach((gid, count) -> {
                troop.population = troop.population + count * BattleConfigManager.GetWarriorConfig(gid).population;
            });
        }
        return troop.population;
    }

    /*
    function BattleHelper.EngineToWorldAngle(x, y)
    return Constrain360(90 - RadToDeg(math.atan2(y, x)))
    end
    
    local WarriorDirections = {
    [12] = 0,
    [22] = 1,
    [21] = 2,
    [20] = 3,
    [10] = 4,
    [0] = 5,
    [1] = 6,
    [2] = 7,
    }
    
    function BattleHelper.GetWarriorDirection(disX, disY)
    disX = (disX + 1) * 10
    disY = disY + 1
    
    return WarriorDirections[disX + disY]
    end 
     
     */
}
