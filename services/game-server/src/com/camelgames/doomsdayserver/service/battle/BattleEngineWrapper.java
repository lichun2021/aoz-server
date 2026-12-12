package com.camelgames.doomsdayserver.service.battle;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

import org.keplerproject.luajava.LuaException;
import org.keplerproject.luajava.LuaObject;
import org.keplerproject.luajava.LuaState;
import org.keplerproject.luajava.LuaStateFactory;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.tools.FileUtils;
import com.camelgames.tools.Time;

import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

public class BattleEngineWrapper {

    ThreadLocal<LuaState> luaStateLocal = new ThreadLocal<LuaState>();

    public static final int LUA_STATE_DEFAULT_COUNT = 8;
    private LuaState[] luaStates;
    private AtomicInteger stateIndex;

    public void initLuaStates(int luaStateCount) {
        try {
            luaStates = new LuaState[luaStateCount];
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

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void initLuaStates() {
        initLuaStates(LUA_STATE_DEFAULT_COUNT);
    }

    public LuaState getLuaStateNew() {
        int index = stateIndex.incrementAndGet();
        if (index < 0) {
            index = 0;
            stateIndex.set(0);
        }
        return luaStates[index % luaStates.length];
    }

    @Deprecated
    public LuaState getLuaState() {
        LuaState state = luaStateLocal.get();
        if (state == null) {
            state = createLocalEngine();
            luaStateLocal.set(state);
        }
        return state;
    }

    @Deprecated
    private LuaState createLocalEngine() {
        LuaState L = LuaStateFactory.newLuaState();
        L.openLibs();
        L.LdoFile("battle/server/BattleMain.lua");
        byte[] confData = null;
        try {
            confData = MyMessagePack.getInstance().write(ConfigManager.getInstance().getConf());
            LuaObject loadConfigFunc = L.getLuaObject("loadConfig");
            GameUtility.saveMessageBase(ConfigManager.getInstance().getConf(), "conf.bin");
            loadConfigFunc.call(new Object[] { confData });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return L;
    }

    public RPCBattleFight.Response processFightRequest(RPCBattleFight.Request request) throws LuaException, IOException {
        return processFightRequest(request, "fight", true);
    }

    public RPCBattleFight.Response processFightPveRequest(RPCBattleFight.Request request) throws LuaException, IOException {
        return processFightRequest(request, "fightPve", true);
    }

    public RPCBattleFight.Response processFightRequest(RPCBattleFight.Request request, String luaObjectName, boolean needExceptionFile)
            throws LuaException, IOException {
        LuaState L = getLuaStateNew();
        long time = Time.nowLong();
        String threadName = Thread.currentThread().getName();
        synchronized (L) {
            LoggerService.debug("battle {} thread {} call synchronized time {}", request.battleData.id, threadName, Time.nowLong() - time);
            LuaObject func = L.getLuaObject(luaObjectName);
            byte[] requestData = MyMessagePack.getInstance().write(request);
            time = Time.nowLong();
            LoggerService.debug("battle {} thread {} call fight at {}", request.battleData.id, threadName, Time.nowLong());
            String ret = null;
            try {
                ret = (String) func.call(new Object[] { requestData });
            } catch (Exception e) {
                byte[] data = MyMessagePack.getInstance().write(request.battleData);
                BASE64Encoder encoder = new BASE64Encoder();
                String errorRequestData = encoder.encode(data);
                LoggerService.error("find battle engine exception! battle id {}", request.battleData.id);
                if (needExceptionFile) {
                    FileUtils.writeAllText("battle_request/exception_request_" + request.battleData.id + "." + Time.nowLong() + ".data", errorRequestData);
                }
                throw new RuntimeException(e);
            }
            LoggerService.debug("batle {} thread {} fight time: {}", request.battleData.id, threadName, (Time.nowLong() - time));
            BASE64Decoder decoder = new BASE64Decoder();
            try {
                byte[] bytes = decoder.decodeBuffer((String) ret);
                RPCBattleFight.Response response = MyMessagePack.getInstance().read(bytes, RPCBattleFight.Response.class);
                return response;
            } catch (Exception e) {
                if (needExceptionFile) {
                    FileUtils.writeAllText("battle_request/result" + request.battleData.id + "." + Time.nowLong() + ".data", ret);
                }
                throw new RuntimeException(e);
            }
        }
    }

    // public RPCBattleFight.Response
    // processFightRequest2(RPCWatchBattle.Response request) throws
    // LuaException, IOException {
    // LuaState L = getLuaState();
    // LuaObject func = L.getLuaObject("fight2");
    // byte[] requestData = MyMessagePack.instance.write(request);
    // long time = Time.nowLong();
    // LoggerService.debug("call fight {} {}", new Object[] {
    // Thread.currentThread().getName(), Time.nowLong() });
    // String ret = (String) func.call(new Object[] { requestData });
    // System.out.println("time: " + (Time.nowLong() - time));
    // BASE64Decoder decoder = new BASE64Decoder();
    // byte[] bytes = decoder.decodeBuffer((String) ret);
    // RPCBattleFight.Response response = MyMessagePack.instance.read(bytes,
    // RPCBattleFight.Response.class);
    // return response;
    // }

    public static void main(String[] argv) throws Exception {
        String ret = FileUtils.readAllText("battle_request/battle710501.1548673215410.request");
        BASE64Decoder decoder = new BASE64Decoder();
        byte[] bytes = decoder.decodeBuffer((String) ret);
        RPCBattleFight.Request request = MyMessagePack.getInstance().read(bytes, RPCBattleFight.Request.class);
        System.out.println(request.toString());
    }

    // public static void main(String[] argv) throws LuaException, IOException,
    // DocumentException {
    // new ConfigManager().init();
    // RPCWatchBattle.Response request =
    // GameUtility.getMessageBase("watchbattle720000.1436189986566.request",
    // RPCWatchBattle.Response.class);
    // BattleEngineWrapper wrapper = new BattleEngineWrapper();
    //
    // }
}
