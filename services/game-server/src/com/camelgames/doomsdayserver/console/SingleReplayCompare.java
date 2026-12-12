package com.camelgames.doomsdayserver.console;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.XMLConfigLoader;
import com.camelgames.doomsdayserver.lua.server.JavaBattleEngineWrapper;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.rpc.impl.TestHandler;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.tools.FileUtils;
import org.apache.commons.lang.StringUtils;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class SingleReplayCompare {
    private static final String REPLAY_FILE_NAME = "replay.txt";
    private static final String REPLAY_REQUEST_FILE_NAME = "replay.data";
    private static final String REPLAY_REQUEST_TXT_FILE_NAME = "replay.request.txt";
    private static final String JAVA_RESULT_FILE_NAME = "result_java.txt";
    private static final String LUA_RESULT_FILE_NAME = "result_lua.txt";

    public static void main(String[] args) throws Exception {
        ConfigManager manager = new ConfigManager();
        new LoggerService();
        XMLConfigLoader.path = "conf/";
        manager.init();
        new BattleService();
        BattleService.instance.onBootstrap();
        String replayText = FileUtils.readAllText(REPLAY_FILE_NAME);
        if (StringUtils.isEmpty(replayText)) {
            System.out.println("录像文件" + REPLAY_FILE_NAME + "读取数据失败!");
            return;
        }
        try {
            new File("test.txt").delete();
            new File("test_java.txt").delete();
        } catch (Exception e) {

        }

        RPCBattleFight.Request battleRequest = null;
        try {
            battleRequest = TestHandler.parseBase64BattleReplay(replayText);
            battleRequest.debugScore = true;
        } catch (Exception e) {
            System.out.println("文件" + REPLAY_FILE_NAME + " 的内容无法正确转换为fightRequest请求!");
            return;
        }

        System.out.println("输出录像二进制数据到文件 " + REPLAY_REQUEST_FILE_NAME);
        Files.write(Paths.get(REPLAY_REQUEST_FILE_NAME), MyMessagePack.getInstance().write(battleRequest));
        Files.write(Paths.get(REPLAY_REQUEST_TXT_FILE_NAME), GameUtility.transferToValidJson(battleRequest).getBytes(StandardCharsets.UTF_8));

        System.out.println("输出配置文件到conf.bin 和conf.bin.txt!");
        Files.write(Paths.get("conf.bin"), MyMessagePack.getInstance().write(manager.getConf()));
        Files.write(Paths.get("conf.bin.txt"), manager.getConf().toString().getBytes("utf-8"));

        RPCBattleFight.Response luaBattleResponse = null;
        boolean luaOk = true;
        try {
            luaBattleResponse = BattleService.instance.getEngineWrapper().processFightRequest(battleRequest);
            Files.write(Paths.get(LUA_RESULT_FILE_NAME), GameUtility.transferToValidJson(luaBattleResponse).getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            System.out.println("Lua版本战斗计算失败!");
            e.printStackTrace();
            luaOk = false;
        }

        RPCBattleFight.Response javaBattleResponse = null;
        boolean javaOk = true;
        try {
            javaBattleResponse = JavaBattleEngineWrapper.processFightRequest(battleRequest);
            Files.write(Paths.get(JAVA_RESULT_FILE_NAME), GameUtility.transferToValidJson(javaBattleResponse).getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            System.out.println("Java版本战斗计算失败!");
            e.printStackTrace();
            javaOk = false;
        }
        if (luaOk && javaOk) {
            String problem = TestHandler.compareBattleResult(luaBattleResponse, javaBattleResponse);
            if (problem == null) {
                System.out.println("没有发现不同!");
            } else {
                System.out.println("发现不同!");
                System.out.println(problem);
            }
        }
        System.out.println("计算结束!");
    }

}
