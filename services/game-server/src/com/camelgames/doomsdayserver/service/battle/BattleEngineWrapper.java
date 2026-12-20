package com.camelgames.doomsdayserver.service.battle;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

import org.keplerproject.luajava.LuaException;
import org.keplerproject.luajava.LuaObject;
import org.keplerproject.luajava.LuaState;
import org.keplerproject.luajava.LuaStateFactory;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.lua.server.JavaBattleEngineWrapper;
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
        LoggerService.info("Native LuaJava battle engine is disabled; BattleEngineWrapper delegates to pure JavaBattleEngineWrapper (requested states={}).", luaStateCount);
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
        long bid = (request != null && request.battleData != null) ? request.battleData.id : -1L;
        throw new UnsupportedOperationException("Tower PVE battle (fightPve) is unsupported in pure Java battle engine: battleid=" + bid);
    }

    public RPCBattleFight.Response processFightRequest(RPCBattleFight.Request request, String luaObjectName, boolean needExceptionFile)
            throws LuaException, IOException {
        if ("fightPve".equals(luaObjectName)) {
            long bid = (request != null && request.battleData != null) ? request.battleData.id : -1L;
            throw new UnsupportedOperationException("Tower PVE battle (fightPve) is unsupported in pure Java battle engine: battleid=" + bid);
        }
        return JavaBattleEngineWrapper.processFightRequest(request, needExceptionFile);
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
