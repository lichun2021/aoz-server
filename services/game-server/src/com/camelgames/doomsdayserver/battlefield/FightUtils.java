package com.camelgames.doomsdayserver.battlefield;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.lua.server.JavaBattleEngineWrapper;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.rpc.impl.TestHandler;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.tools.Time;

public class FightUtils {
    public static FightUtils instance = new FightUtils();
    //BattleEngineWrapper engineWrapper = new BattleEngineWrapper();

    public RPCBattleFight.Response fight(BattleData battleData, int fightTime) {
        try {
            RPCBattleFight.Request request = new RPCBattleFight.Request();
            battleData.setArmySourceId();
            request.battleData = battleData;
            request.fightTime = fightTime;
            String fileName = "battle_request/battle" + battleData.id + "." + Time.nowLong() + ".request";
            GameUtility.saveMessageBase(request, fileName);
            long time = Time.nowLong();

            RPCBattleFight.Response response = SystemConfigService.instance.isOpenJavaBattleEngineInAlliancePve()
                    ? JavaBattleEngineWrapper.processFightRequest(request) : BattleService.instance.getEngineWrapper().processFightRequest(request);
            LoggerService.debug("fight request duration: {},battleId:{} ,battleRequestFile:{}", (Time.nowLong() - time), battleData.id, fileName);

            if (SystemConfigService.instance.enableDebugBattleEngineTest()) {
                RPCBattleFight.Response otherResponse = !SystemConfigService.instance.isOpenJavaBattleEngineInAlliancePve()
                        ? JavaBattleEngineWrapper.processFightRequest(request) : BattleService.instance.getEngineWrapper().processFightRequest(request);
                String compareResult = TestHandler.compareBattleResult(response, otherResponse);
                if (compareResult != null) {
                    throw new RuntimeException("find java & lua diff!battleId=" + battleData.id);
                }
            }
            RequestContext.addBattleCost(Time.nowLong() - time);
            return response;
        } catch (Throwable e) {
            System.out.println(System.getProperty("java.library.path"));
            RuntimeException exception = new RuntimeException(e);
            throw exception;
        }
    }

    public List<Integer> calcSurvivedSoldier(List<Double> soldiers) {
        List<Integer> retList = new ArrayList<Integer>();
        for (int i = 0; i < soldiers.size(); i += 2) {
            Integer key = soldiers.get(i).intValue();
            Integer value = (int) Math.ceil(soldiers.get(i + 1));
            retList.add(key);
            retList.add(value);
        }
        return retList;

    }

    public static void main(String[] args) {
        System.out.println(System.getProperty("java.library.path"));
    }

}
