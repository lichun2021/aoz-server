package com.camelgames.crossmineserver.service;

import com.camelgames.crossmineserver.schedule.CrossMineScheduleEvent;
import com.camelgames.crossmineserver.schedule.CrossMineScheduleEventManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.lua.server.JavaBattleEngineWrapper;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.rpc.impl.TestHandler;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.tools.FileUtils;
import com.camelgames.tools.Time;
import org.apache.commons.lang.StringUtils;
import org.keplerproject.luajava.LuaException;
import org.keplerproject.luajava.LuaObject;
import org.keplerproject.luajava.LuaState;
import org.keplerproject.luajava.LuaStateFactory;

import java.io.File;
import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class CrossMineBattleEngineWrapper {

    public static final int LUA_STATE_COUNT = 8;
    private LuaState[] luaStates;
    private AtomicInteger stateIndex;
    private static CrossMineBattleEngineWrapper instance = new CrossMineBattleEngineWrapper();

    public void initLuaStates() {
        try {
            luaStates = new LuaState[LUA_STATE_COUNT];
            stateIndex = new AtomicInteger();
            byte[] confData = MyMessagePack.getInstance().write(ConfigManager.getInstance().getConf());
            for (int i = 0; i < luaStates.length; ++i) {
                LuaState L = LuaStateFactory.newLuaState();
                L.openLibs();
                L.LdoFile("battle/server/BattleMain.lua");
                LuaObject loadConfigFunc = L.getLuaObject("loadConfig");
                loadConfigFunc.call(new Object[] { confData });
                luaStates[i] = L;
            }
            createBattleLogPath();
            CrossMineScheduleEventManager.instance.submitatFixedRate(new CrossMineScheduleEvent() {
                @Override
                public void exec() {
                    try {
                        createBattleLogPath();
                    } catch (Exception e) {
                        CrossMineLoggerService.error("create battle path error", e);
                    }
                }
            }, 10 * Time.Minute, Time.Day);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void createBattleLogPath() {
        long time = Time.nowLong();
        new File(GameUtility.getBattleLogPath(time)).mkdirs();
        new File(GameUtility.getBattleLogPath(time + Time.Day)).mkdirs();
    }

    public LuaState getLuaStateNew() {
        int index = stateIndex.incrementAndGet();
        if (index < 0) {
            index = 0;
            stateIndex.set(0);
        }
        return luaStates[index % luaStates.length];
    }

    public RPCBattleFight.Response processFightRequest(RPCBattleFight.Request request) throws LuaException, IOException {
        return processFightRequest(request, "fight");
    }

    public RPCBattleFight.Response processFightPveRequest(RPCBattleFight.Request request) throws LuaException, IOException {
        return processFightRequest(request, "fightPve");
    }

    private RPCBattleFight.Response processFightRequest(RPCBattleFight.Request request, String luaObjectName) throws LuaException, IOException {
        LuaState L = getLuaStateNew();
        long time = Time.nowLong();
        synchronized (L) {
            CrossMineLoggerService.debug("battle {} call synchronized time {}", request.battleData.id, Time.nowLong() - time);
            LuaObject func = L.getLuaObject(luaObjectName);
            byte[] requestData = MyMessagePack.getInstance().write(request);
            time = Time.nowLong();
            CrossMineLoggerService.debug("battle {} call fight thread{} at {}", request.battleData.id, Thread.currentThread().getName(), Time.nowLong());
            String ret = (String) func.call(new Object[] { requestData });
            CrossMineLoggerService.debug("batle {} fight time: {}", request.battleData.id, (Time.nowLong() - time));
            try {
                byte[] bytes = Base64.getDecoder().decode(ret);
                RPCBattleFight.Response response = MyMessagePack.getInstance().read(bytes, RPCBattleFight.Response.class);
                return response;
            } catch (Exception e) {
                FileUtils.writeAllText("battle_request/result" + request.battleData.id + "." + Time.nowLong() + ".data", ret);
                throw new RuntimeException(e);
            }
        }
    }

    public static CrossMineBattleEngineWrapper getInstance() {
        return instance;
    }

    public RPCBattleFight.Response fight(BattleData battleData, int fightTime) {
        try {
            RPCBattleFight.Request request = new RPCBattleFight.Request();
            battleData.setArmySourceId();
            request.battleData = battleData;
            request.fightTime = fightTime;
            long time = Time.nowLong();
            GameUtility.saveMessageBase(request, GameUtility.getBattleLogPath(time) + "/battle" + battleData.id + "." + Time.nowLong() + ".request");
            boolean javaBattleEngine = ServerMaintainceService.instance.isOpenJavaBattleEngine();
            RPCBattleFight.Response response = javaBattleEngine ? JavaBattleEngineWrapper.processFightRequest(request)
                    : processFightRequest(request);
            LoggerService.debug("fight request duration: {}, attack: {}, defence: {} , battletime: {}",
                    Time.nowLong() - time, request.battleData.attackArmySourceId, request.battleData.defenceArmySourceId,
                    response.totalTime);
//            CrossMineLoggerService.debug("fight request duration: " + (Time.nowLong() - time) + ", response " + response.toString());
//            CrossMineLoggerService.debug("fight request duration: " + (Time.nowLong() - time) + ", request " + request.toString());

            if (ServerMaintainceService.instance.enableDebugBattleEngineTest()) {
                RPCBattleFight.Response otherResponse = !javaBattleEngine ? JavaBattleEngineWrapper.processFightRequest(request)
                        : processFightRequest(request);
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

            return response;
        } catch (Throwable e) {
            RuntimeException exception = new RuntimeException("battleID:" + battleData.id, e);
            throw exception;
        }
    }

    public static void main(String[] argv) throws Exception {
        //        String ret = FileUtils.readAllText("battle_request/battle710501.1548673215410.request");
        //        BASE64Decoder decoder = new BASE64Decoder();
        //        byte[] bytes = decoder.decodeBuffer((String) ret);
        //        RPCBattleFight.Request request = MyMessagePack.getInstance().read(bytes, RPCBattleFight.Request.class);
        //        System.out.println(request.toString());
    }
}
