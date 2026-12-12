package com.camelgames.doomsdayserver.lua.server.BattleEngine;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleHelper.WarriorData;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleManager.FrameHandler;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.UnitData;
import com.camelgames.doomsdayserver.lua.server.EventHandler;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopWarriorData;
import com.camelgames.messages.view.ViewUserSimple;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

public strictfp class BattleLogicManager {
    public BattleManager battleManager;
    public int startTime;
    public BattleData battleData;
    public double worldDamage;
    public long battleId;

    public List<BattleTroopData> enteringTroops;
    public List<BattleRetreatUser> retreatingUsers;
    public TreeMap<Long, Boolean> retreatedUsers;
    public Map<Long, ViewUserSimple> users;
    public List<BattleTroopData> marchingTroops;
    public ViewUserSimple attackUser;
    public ViewUserSimple defenceUser;
    public Map<Long, Map<Integer, double []>> scores;
    public Integer attackTotalCD;

    public EventHandler onTroopArrive;
    public EventHandler onTroopFinishEnter;
    public EventHandler onUserRetreat;
    public EventHandler onWarriorAddCount;
    public EventHandler onWarriorSubCount;

    public EventHandler onStart;
    public EventHandler onAddWarrior;
    public EventHandler onFinished;

    public BattleManager.FrameHandler FrameUpdate;
    public Map<Long, Map<Integer, Map<Long, Double>>> specialArmyDamageSource;

    public BattleLogicManager() {

        this.onTroopArrive = new EventHandler();
        this.onTroopFinishEnter = new EventHandler();
        this.onUserRetreat = new EventHandler();
        
        this.onWarriorAddCount = new EventHandler();
        this.onWarriorSubCount = new EventHandler();
        
        BattleManager battleManager = new BattleManager(BattleHelper.RowCount, BattleHelper.ColumnCount, null);

        this.onStart = battleManager.onStart;
        this.onAddWarrior = battleManager.onAddWarrior;
        this.onFinished = battleManager.onFinished;
        
        this.battleManager = battleManager;
        this.startTime = 0;
        //this.battleManager.ClearDebugFile();
        battleManager.onAddWarrior.Add(new EventHandler.Handler(battleManager.onAddWarrior) {
            public void Handle(Object... args) {
                Warrior warrior = (Warrior) args[0];
                warrior.onDamageForEachPlayer.Add(new EventHandler.Handler(warrior.onDamageForEachPlayer) {

                    @Override
                    public void Handle(Object... args) {
                        HashMap<Long, HashMap<Integer, double[]>> attackDetail = (HashMap<Long, HashMap<Integer, double[]>>) args[0];
                        HashMap<Long, HashMap<Integer, Double>> deadDetail = (HashMap<Long, HashMap<Integer, Double>>) args[1];
                        for (Entry<Long, HashMap<Integer, double[]>> entry : attackDetail.entrySet()) {
                            long sourceId = entry.getKey();
                            HashMap<Integer, double[]> data = entry.getValue();
                            AddKill(sourceId, data);
                        }

                        for (Entry<Long, HashMap<Integer, Double>> entry : deadDetail.entrySet()) {
                            long sourceId = entry.getKey();
                            Map<Integer, Double> data = entry.getValue();
                            AddDead(sourceId, data);
                        }
                        if (warrior.isTitan || warrior.isWarPlane) {
                            AddSpecialArmyDamageSource(attackDetail, deadDetail);
                        }
                        //printScores();
                    }
                });

                warrior.onShowDamageAmount.Add(new EventHandler.Handler(warrior.onShowDamageAmount) {
                    @Override
                    public void Handle(Object... args) {
                        Double damage = (Double) args[0];
                        worldDamage += damage;
                    }
                });
            }
        });
        
        this.FrameUpdate = new FrameHandler() {
            @Override
            public void process(int frame) {
                UpdateByFrame(frame);

            }
        };
    }

    private void printScores() {
        StringBuilder sb = new StringBuilder();
        sb.append("FrameCount " + this.battleManager.frameCount + " ");
        for (Entry<Long, Map<Integer, double[]>> entry : scores.entrySet()) {
            sb.append(entry.getKey()).append("(");
            for (Entry<Integer, double[]> entry1 : entry.getValue().entrySet()) {
                double[] list = entry1.getValue();
                sb.append(entry1.getKey()).append(":[").append(list[0]).append(",").append(list[1]).append(",").append(list[2]).append("]");
            }
            sb.append(entry.getKey()).append(")");
        }
        this.battleManager.PrintDebugStringToFile(sb.toString() + "\n");
    }

    public void Fight(BattleData battleData) {
        this.battleData = battleData.getCopyForBattleEngine();
        this.specialArmyDamageSource = new HashMap<>();
    
        this.scores = new HashMap<>();
        //this.userDeads = {}; 这个好像是客户端弄的，服务器不需要
        //this.selfUserId = nil; 这个好像是客户端弄的，服务器不需要
        this.worldDamage = 0;
        
        this.battleId = battleData.id; 
        this.enteringTroops = this.battleData.enteringTroops != null ? this.battleData.enteringTroops : new ArrayList<>();
        this.retreatingUsers = this.battleData.retreatUsers != null ? this.battleData.retreatUsers : new ArrayList<>();
        
        this.battleManager.attackArmy.sourceId = battleData.attackArmySourceId;
        this.battleManager.defenceArmy.sourceId = battleData.defenceArmySourceId != null ? battleData.defenceArmySourceId : 0;
    
        this.battleManager.attackPowerRate = 1; //battleData.a_pr and battleData.a_pr / 1000 or 1; 服务器暂时没有传相关字段
        this.battleManager.defencePowerRate = battleData.defendProwerRadio != null ? battleData.defendProwerRadio / 1000d : 1;
        this.battleManager.pvpRate = battleData.pvpDamageRate != null ? 1 - battleData.pvpDamageRate / 1000d : 1;
        this.battleManager.attackRangeRate = battleData.attackRangeRate != null ? battleData.attackRangeRate : 1d;
        
        this.retreatedUsers = new TreeMap<Long, Boolean>();
        if (this.battleData.retreatedUserSoldiers != null) { 
            for (long id: battleData.retreatedUserSoldiers.keySet()) { 
                this.retreatedUsers.put(id,true);
            }
        }
    
        this.battleManager.Clear();
        
        //--user tech 
        this.users = new TreeMap<>();
        
        this.marchingTroops = new ArrayList<>();
        if  (this.battleData.marchingTroops != null) {
            for (BattleTroopData v :this.battleData.marchingTroops){
                this.AddMarchingTroop(v);
            }
        }
        
        
        this.SortMarchTroops();
        
        this.attackUser = this.users.get(battleData.attacker);
        this.defenceUser = this.users.get(battleData.defender);
    
        if (/*battleData.att and battleData.def and*/ battleData.attacker > 0 && battleData.defender > 0) {
            battleManager.isPvp = true;
            battleManager.isMine = (battleData.battleType != null && battleData.battleType.intValue() == 1);
        } else {
            battleManager.isMine = false;
            battleManager.isPvp = false;
            if (battleData.defender == -3) {    // --������ѵtype
                this.battleManager.isMine = (battleData.battleType != null && battleData.battleType.intValue() == 1);
            }
        }
    
        this.battleManager.disableTech = battleData.disableTech;
        this.battleManager.noSideTech = battleData.noSideTech;

        this.battleManager.battleRandom.Reset(this.battleData.randomSeed);
        
        this.battleManager.Prepare();

        int skipFrameCount = this.battleData.skipFrame;
        if (/*skipFrameCount and */ skipFrameCount > 0) {
            this.Update(BattleHelper.FixedFrameTime * skipFrameCount);
        }
        
        //似乎battleData里面没有atk_d这个字段
        //self.attackTotalCD = self.battleData.atk_d and self.battleData.atk_d * BattleHelper.FPS or nil          
        this.attackTotalCD = null;

    }

    public void SortMarchTroops() {
        int n = this.marchingTroops.size();
        
        for (int j = 0; j <= n - 2; ++j) { //Lua从1开始
            for (int i = 0; i <= n - j - 2; ++i) {//Lua从1开始
                if (this.marchingTroops.get(i).arriveFrame > this.marchingTroops.get(i + 1).arriveFrame) {
                    BattleTroopData temp = this.marchingTroops.get(i);
                    this.marchingTroops.set(i, this.marchingTroops.get(i + 1));
                    this.marchingTroops.set(i + 1, temp);
                }
            }
        }
    }

    public int GetFrameCount() {
        return this.battleManager.frameCount;
    }

    public double GetLeftSecondsByFrame(int frame) {
        return (frame - this.battleManager.frameCount) * BattleHelper.FixedFrameTime;
    }

    public ViewUserSimple GetUserDataByWarrior(Warrior warrior) {
        long firstPlayerId = warrior.playerIds.get(0); //Lua下标从1开始
        return this.users.get(firstPlayerId);
    }

    public ViewUserSimple GetUserDataByTroop(BattleTroopData troop) {
        if (troop.warriors.size() > 0) {
            return this.users.get(troop.warriors.get(0).sourceId); //Lua下标从1开始
        }
        return null;
    }

    public boolean IsAttackArmy(long asid) {
        return asid == this.attackUser.armySourceId;
    }
    
    public BattleRetreatUser GetRetreatUser(long uid) {
        for (BattleRetreatUser retreatUser : this.retreatingUsers) {
            if (retreatUser.userId == uid) {
                return retreatUser;
            }
        }
        return null;
    }
    
    public Boolean IsUserRetreated(long uid) {
        return this.retreatedUsers.get(uid);
    }

    public boolean IsUserAttackSide(long userId) {
        Long source1 = this.users.get(userId).armySourceId;
        Long source2 = this.battleData.attackArmySourceId;
        if (source1 == source2) {
            return true;
        } else if (source1 == null || source2 == null) {
            return false;
        } else {
            return source1.equals(source2);
        }
    }

    public boolean IsAllianceAttackSide(long aid) {
        return aid == this.battleData.attackArmySourceId;
    }

    public BattleTroopData GetMarchingTroopByUser(long uid) {
        for (BattleTroopData troop : this.marchingTroops) {
            if (troop.userId.longValue() == uid) {
                return troop;
            }
        }
        return null;
    }

    public int GetMarchingTroopCountBySide(boolean isAttack) {
        long sourceId = isAttack ? this.battleManager.attackArmy.sourceId : this.battleManager.defenceArmy.sourceId;
        int count = 0;
        for (BattleTroopData troop: this.marchingTroops) {
            if (troop.armySourceId == sourceId) { 
                count = count + 1;
            }
        }
        return count;
    }

    public boolean CheckBattleAlliance(long aid) {
        return aid == this.attackUser.armySourceId || aid == this.defenceUser.armySourceId;
    }

    public void AddKill(long userId, Map<Integer, double []>data) {
        Map<Integer, double []> userScore = this.scores.computeIfAbsent(userId, k->new HashMap<>());

        for (Entry<Integer, double[]> entry : data.entrySet()) {
            int gid = entry.getKey();
            double[] countAndPop = entry.getValue();
            double [] score = userScore.computeIfAbsent(gid, k->new double[3]);
            //            this.battleManager.PrintDebugStringToFile(
            //                    "FrameCount:" + this.GetFrameCount() + ",userId:" + userId + ",gid:" + gid + "addKill before:" + getScoreString(score));
            score[0] += countAndPop[0];
            score[2] += countAndPop[1];
            //score.set(0, score.get(0) + countAndPop[0]); //Lua下标从1开始 score[1] = score[1] + countAndPop[1]
            //score.set(2, score.get(2) + countAndPop[1]); //Lua下标从1开始 score[3] = score[3] + countAndPop[2]
            //this.battleManager.PrintDebugStringToFile(" after:" + getScoreString(score) + "\n");
        }
    }

    public String getScoreString(List<Double> score) {
        return formatDouble(score.get(0)) + "," + formatDouble(score.get(1)) + "," + formatDouble(score.get(2));
    }

    private String formatDouble(double d) {
        String result = String.format("%14.13e", d);
        int index = result.indexOf("e+");
        if (result.length() - index == 4) {
            return result.replace("e+", "e+0");
        }

        index = result.indexOf("e-");
        if (result.length() - index == 4) {
            return result.replace("e-", "e-0");
        } else {
            return result;
        }
    }


    public void AddDead(long userId, Map<Integer, Double> data) {
        Map<Integer, double []> userScore = this.scores.computeIfAbsent(userId,k->new HashMap<>());

        for (Entry<Integer, Double> entry : data.entrySet()) {
            int gid = entry.getKey();
            double count = entry.getValue();
            double [] score = userScore.computeIfAbsent(gid, k-> new double[3]);
            //this.battleManager.PrintDebugStringToFile(
            //"FrameCount:" + this.GetFrameCount() + ",userId:" + userId + ",gid:" + gid + "addDead before:" + getScoreString(score));
            score[1] += count;
            //score.set(1, score.get(1) + count);//Lua下标从1开始            userScore[gid][2] = userScore[gid][2] + count
            //this.battleManager.PrintDebugStringToFile(" after:" + getScoreString(score) + "\n");
        }
    }

    public void AddSpecialArmyDamageSource(HashMap<Long, HashMap<Integer, double[]>> attackDetail, HashMap<Long, HashMap<Integer, Double>> deadDetail) {
        double totalDamage = 0;
        for (Entry<Long, HashMap<Integer, double[]>> entry : attackDetail.entrySet()) {
            HashMap<Integer, double[]> warriorGidDamageMap = entry.getValue();
            for (Entry<Integer, double[]> damageEntry : warriorGidDamageMap.entrySet()) {
                double[] damage = damageEntry.getValue();
                totalDamage = totalDamage + damage[0];
            }
        }

        if (totalDamage <= 0) {
            return;
        }

        for (Entry<Long, HashMap<Integer, Double>> entry : deadDetail.entrySet()) {
            long hurtPlayerId = entry.getKey();
            HashMap<Integer, Double> hurtWarriorGidDamageMap = entry.getValue();
            Map<Integer, Map<Long, Double>> damageMap = specialArmyDamageSource.computeIfAbsent(hurtPlayerId, k -> new HashMap<>());
            for (Entry<Integer, Double> damageEntry : hurtWarriorGidDamageMap.entrySet()) {
                int hurtArmyGid = damageEntry.getKey();
                double hurt = damageEntry.getValue();
                Map<Long, Double> userDamageMap = damageMap.computeIfAbsent(hurtArmyGid, k -> new HashMap<>());
                for (Entry<Long, HashMap<Integer, double[]>> attackEntry : attackDetail.entrySet()) {
                    long attackPlayId = attackEntry.getKey();
                    HashMap<Integer, double[]> attackWarriorGidDamageMap = attackEntry.getValue();
                    double value = userDamageMap.getOrDefault(attackPlayId, 0d);
                    for (double[] damage : attackWarriorGidDamageMap.values()) {
                        value = value + (damage[1] / totalDamage) * hurt;
                    }
                    userDamageMap.put(attackPlayId, value);
                }
            }
        }
    }
    
    public boolean AddMarchingTroop(BattleTroopData addTroop) {
        long tid = addTroop.troopId;
        boolean find = false;
        for (int i = 0; i <= this.marchingTroops.size() - 1; ++i) { //Lua下标从1开始
            BattleTroopData troop = this.marchingTroops.get(i);
            if (troop.troopId == tid) {
                troop.arriveFrame = addTroop.arriveFrame;
                find = true;
                break;
            }
        }

        boolean dirty = false;
        if (!find) {
            if (addTroop.userId != null && addTroop.userView != null) {
                this.users.put(addTroop.userId, addTroop.userView);
                this.marchingTroops.add(addTroop);
            } else {
                dirty = true;
            }
        }

        this.SortMarchTroops();

        return dirty;
    }

    public void AddRetreatingUser(BattleRetreatUser retreatingUser) {
        this.retreatingUsers.add(retreatingUser);
    }

    public boolean DeleteMarchingTroop(long troopId) {
        for (int i = 0; i < this.marchingTroops.size(); ++i) { //Lua下标从1开始
            BattleTroopData troop = this.marchingTroops.get(i);
            if (troop.troopId == troopId) {
                this.marchingTroops.remove(i);
                return true;
            }
        }
        return false;
    }

    public void JumpPrepare() {
        this.Update(this.battleManager.GetPrepareLeftTime());
    }

    public void UpdateByFrame(int currentFrame) {
        if (this.marchingTroops.size() > 0) { 
            BattleTroopData marchingTroop = this.marchingTroops.get(0); //Lua下标从1开始
    
            List<BattleTroopData> arriveTroops = new ArrayList<>(); 
            while (marchingTroop != null) {
                if (marchingTroop.arriveFrame == currentFrame) {
                    this.enteringTroops.add(marchingTroop);
                    this.marchingTroops.remove(0); //Lua下标从1开始
                    arriveTroops.add(marchingTroop);
                } else {
                    break;
                }
                marchingTroop = this.marchingTroops.size() > 0 ? this.marchingTroops.get(0) : null; //Lua下标从1开始
            }
            if (arriveTroops.size() > 0) { 
                this.onTroopArrive.Handle(arriveTroops);
            }
        }
        
        int len = this.enteringTroops.size();
        if (len > 0) {
            List<WarriorData> attackWarriors = new ArrayList<>();
            List<WarriorData> defenceWarriors = new ArrayList<>();
            
            int i = 0; //Lua下标从1开始
            while (i <= this.enteringTroops.size() - 1) { //Lua下标从1开始
                BattleTroopData enteringTroop = this.enteringTroops.get(i);
                Army army = this.battleManager.FindArmyBySourceId(enteringTroop.armySourceId);
                if (army != null) {
                    List<WarriorData> warriors = army.IsAttackSide() ? attackWarriors : defenceWarriors;
                    //--update population
                    army.population = army.population + BattleHelper.GetPopulationForTroop(enteringTroop);

                    //--user data
                    this.battleManager.AddUserData(enteringTroop);
                    //--tech spell
                    this.battleManager.AddArmySpellByTroop(enteringTroop);

                    for (int j = enteringTroop.warriors.size() - 1; j >=0; --j) { //Lua下标从1开始 
                        BattleTroopWarriorData wd = enteringTroop.warriors.get(j); //warrs[j]   --same type warrior for one player
                        WarriorData warriorData = BattleHelper.GetWarriorData(wd.sourceId, new TreeMap<>(wd.soldiers));
                        enteringTroop.warriors.remove(j);
                        if (warriorData.totalCount > 0) {
                            this.onWarriorAddCount.Handle(warriorData);
                            warriors.add(warriorData);
                        }
                    }
                    army.userCount = army.userCount + 1;
                    army.isDirtyAdd = true;
                }
    
                if (enteringTroop.warriors.size() == 0) {
                    this.enteringTroops.remove(i);
                    this.onTroopFinishEnter.Handle(enteringTroop);
                    len = len - 1;
                } else {
                    i = i + 1;
                }
            }

            BattleHelper.GetWarriorsPositions(attackWarriors, this.battleManager.attackArmy);
            BattleHelper.GetWarriorsPositions(defenceWarriors, this.battleManager.defenceArmy);

            this.battleManager.attackArmy.RefreshAfterTroopAdd();
            this.battleManager.defenceArmy.RefreshAfterTroopAdd();
        }
            
        len = this.retreatingUsers.size();
        if (len > 0) {
            for (int i = len - 1; i >= 0; --i) { //Lua下标从1开始
                BattleRetreatUser retreatingUser = this.retreatingUsers.get(i);
                if (retreatingUser.frame == currentFrame) {
                    long armySourceId = retreatingUser.armySourceId;
                    Army army = this.battleManager.FindArmyBySourceId(armySourceId);
                    if (army != null) {
                        long userId = retreatingUser.userId;
                        List<UnitData> removeUnits = army.RetreatPlayer(userId);
                        this.onUserRetreat.Handle(retreatingUser, removeUnits);
                    }
                    this.retreatingUsers.remove(i);
                }
            }
        }
    }
    
    public void Update(double deltaTime) {
        this.battleManager.Update(deltaTime, this.FrameUpdate);
    }
    
    public boolean FightToEnd(BattleData battleData) {
        this.Fight(battleData);
        this.JumpPrepare();
        while (!this.battleManager.IsFinished()) {
            this.Update(BattleHelper.FixedFrameTime);
        }
        return this.battleManager.IsAttackWin();
    }
}
