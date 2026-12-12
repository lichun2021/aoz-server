package com.camelgames.valleywarserver.service.battle;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.lua.server.JavaBattleEngineWrapper;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.rpc.impl.TestHandler;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.battle.BattleEngineWrapper;
import com.camelgames.tools.Time;
import com.camelgames.valleywarserver.service.ValleywarSystemConfigService;
import org.apache.commons.lang.StringUtils;

import java.util.List;
import java.util.Map;

public class BattleService {
    public static BattleService instance = new BattleService();

    BattleEngineWrapper engineWrapper = new BattleEngineWrapper();

    public void onBootstrap() {
        engineWrapper.initLuaStates();
        JavaBattleEngineWrapper.init(ConfigManager.getInstance().getConf());
    }

    public RPCBattleFight.Response fight(BattleData battleData, int fightTime) {
    	try {
            RPCBattleFight.Request request = new RPCBattleFight.Request();
            request.battleData = battleData;
            request.fightTime = fightTime;
            long time = Time.nowLong();
            GameUtility.saveMessageBase(request, "battle_request/battle" + battleData.id + "." + Time.nowLong() + ".request");
            boolean javaBattleEngine = ValleywarSystemConfigService.instance.isOpenJavaBattleEngine();
            RPCBattleFight.Response response = javaBattleEngine ? JavaBattleEngineWrapper.processFightRequest(request)
                    : this.engineWrapper.processFightRequest(request);

            if (ValleywarSystemConfigService.instance.enableDebugBattleEngineTest()) {
                RPCBattleFight.Response otherResponse = !javaBattleEngine ? JavaBattleEngineWrapper.processFightRequest(request)
                        : this.engineWrapper.processFightRequest(request);
                String compareResult = TestHandler.compareBattleResult(response, otherResponse);
                if (compareResult != null) {
                    RPCBattleFight.Response luaBattleResponse = javaBattleEngine ? otherResponse : response;
                    RPCBattleFight.Response javaBattleResponse = javaBattleEngine ? response : otherResponse;
                    if (!StringUtils.isEmpty(luaBattleResponse.scoreStr)) {
                        Map<Long, Map<Integer, List<Double>>> scores = TestHandler.parseBattleScoreStr(luaBattleResponse.scoreStr);
                        String compareScoreResultNew = TestHandler.compare(scores, javaBattleResponse.battleData.scores); //从Lua字符串中取出的scores,在某些机器上面Lua通过MessagePack转的数字可能有问题
                        if (compareScoreResultNew == null) {
                            LoggerService.debug("find battle {} score not same but msgpack string score is match!", battleData.id);
                            compareResult = null;
                        } else {
                            compareResult = "基于Msgpack字段比较结果:" + compareResult + "  基于Msgpack字符串比较结果:" + compareScoreResultNew;
                        }
                    }
                    if (compareResult != null) {
                        throw new RuntimeException("find java & lua diff!result=" + compareResult + ", battleId=" + battleData.id);
                    }
                }

                if (compareResult != null) {
                    throw new RuntimeException("find java & lua diff!result=" + compareResult + ", battleId=" + battleData.id);
                }
            }
            
            RequestContext.addBattleCost(Time.nowLong() - time);
            return response;
        } catch (Throwable e) {
            RuntimeException exception = new RuntimeException("battleID:" + battleData.id, e);
            throw exception;
        }
    }

}
