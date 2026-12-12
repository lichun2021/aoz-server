package com.camelgames.doomsdayserver.console;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.LongSummaryStatistics;
import java.util.stream.Collectors;

import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.XMLConfigLoader;
import com.camelgames.doomsdayserver.lua.server.JavaBattleEngineWrapper;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.rpc.impl.TestHandler;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.messages.MyMessagePack;

public class SingleReplayLoopRun {

    /**
     * 单个录像循环执行的程序，主要和arthos等profiling工具配合来进行战斗引擎性能分析
     * 
     * 只能用于Java版本
     * 
     * 
     * @param args
     */
    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            System.out.println(SingleReplayLoopRun.class.getName() + " <replay file> <loop count> ");
            System.exit(1);
        }

        prepareBattleEngine();

        String fileName = args[0];
        int count = Integer.parseInt(args[1]);
        RPCBattleFight.Request request = loadRequestFile(fileName);
        prepareForRunning(request, count);
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        while (true) {
            System.out.print("continue?(Y/N):");
            String inputStr = reader.readLine();
            if (inputStr.length() > 0) {
                char c = inputStr.charAt(0);
                if (c == 'Y' || c == 'y') {
                    break;
                } else if (c == 'N' || c == 'n') {
                    System.exit(0);
                }
            }
        }

        List<Long> timeCosts = new ArrayList<Long>();
        for (int i = 0; i < count; ++i) {
            try {
                long t = System.currentTimeMillis();
                JavaBattleEngineWrapper.processFightRequest(request);
                timeCosts.add(System.currentTimeMillis() - t);
            } catch (Exception e) {
                System.out.println("???????");
                e.printStackTrace();
                System.exit(1);
            }
        }
        LongSummaryStatistics stat = timeCosts.stream().mapToLong(Long::longValue).summaryStatistics();
        System.out.println("result:" + stat.toString());
        System.out.print("press Enter to exit:");
        reader.readLine();
        System.out.println("bye bye!");
    }

    private static void prepareForRunning(RPCBattleFight.Request request, int loopCount) {
        int battleDuration = 0;
        int attackTroopCount = 0;
        int defenceTroopCount = 0;
        try {
            long t = System.currentTimeMillis();
            RPCBattleFight.Response javaResponse = JavaBattleEngineWrapper.processFightRequest(request);
            long runTime = System.currentTimeMillis() - t;
            battleDuration = javaResponse.totalTime;
            for (BattleTroopData e : javaResponse.finalBattleData.joinedTroopDataList) {
                if (e.armySourceId.equals(request.battleData.attackArmySourceId)) {
                    attackTroopCount++;
                } else {
                    defenceTroopCount++;
                }
            }
            System.out.println("replay size:" + getRequestSize(request));
            System.out.println("attackTrropCount: " + attackTroopCount + "  defenceTroopCount: " + defenceTroopCount);
            System.out.println("battle duration(ms): " + battleDuration);
            System.out.println("single run time(ms): " + runTime);
            System.out.println("full run test will cost time(ms):" + runTime * loopCount);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("java battle engine compute error!");
            System.exit(1);
        }

    }

    private static int getRequestSize(RPCBattleFight.Request battleRequest) throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            MyMessagePack.getInstance().write(baos, battleRequest);
            return baos.toByteArray().length;
        }
    }

    private static RPCBattleFight.Request loadRequestFile(String fileName) {
        Path p = Paths.get(fileName);
        if (!p.toFile().exists() || p.toFile().isDirectory()) {
            System.out.println("file " + fileName + " is not exist or is directory!");
            System.exit(1);
        }
        String base64text = null;
        try {
            base64text = Files.readAllLines(p).stream().map(String::valueOf).collect(Collectors.joining());
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("read file " + fileName + " failed!");
        }
        RPCBattleFight.Request request = null;
        try {
            request = TestHandler.transferBase64BattleData(base64text);
            if (request.battleData.marchingTroops.size() > 0) {
                System.out.println("success read replay from " + fileName + ", type=BattleData");
            } else {
                request = null;
                System.out.println("try BattleData, marchingTroop = 0");
            }
        } catch (Exception e) {
        }

        if (request == null) {
            try {
                request = TestHandler.transferBase64FileRequest(base64text);
                if (request.battleData.marchingTroops.size() > 0) {
                    System.out.println("success read replay from " + fileName + ", type=RPCBattleFight.Request");
                } else {
                    request = null;
                    System.out.println("try RPCBattleFight.Request, marchingTroop = 0");
                }
            } catch (Exception e) {
            }
        }
        if (request == null) {
            System.out.println("can not transfer data to RPCBattleFight.request!");
            System.exit(1);
        }
        return request;
    }

    private static void prepareBattleEngine() {
        try {
            ConfigManager manager = new ConfigManager();
            new LoggerService();
            XMLConfigLoader.path = "conf/";
            manager.init();
            new BattleService();
            BattleService.instance.onBootstrap();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("init battle engine error!");
            System.exit(1);
        }
    }

}
