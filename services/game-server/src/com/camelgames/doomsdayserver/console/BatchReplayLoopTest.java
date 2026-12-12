package com.camelgames.doomsdayserver.console;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.XMLConfigLoader;
import com.camelgames.doomsdayserver.lua.server.JavaBattleEngineWrapper;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.rpc.impl.TestHandler;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.messages.MyMessagePack;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.LongSummaryStatistics;
import java.util.stream.Collectors;

public class BatchReplayLoopTest {

    /**
     * 针对一个目录的所有录像进行校验，包含两个功能
     * 1. 所有录像的Java/Lua正确性检查
     * 2. 所有录像的Java效率分析
     *
     * @param args
     */
    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            System.out.println(BatchReplayLoopTest.class.getName() + " <replay path> <loop count> ");
            System.exit(1);
        }

        prepareBattleEngine();

        String pathName = args[0];
        int count = Integer.parseInt(args[1]);
        File path = new File(pathName);
        if (!path.exists() || !path.isDirectory()) {
            System.out.println("replay path " + pathName + " not exists or not directory!");
            return;
        }
        for (File f: path.listFiles()) {
            if (!f.isDirectory()) {
                testFile(f.getAbsolutePath(), count);
            }
        }

        //RPCBattleFight.Request request = loadRequestFile(f.get);
        //prepareForRunning(request);
        /*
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
         */
    }

    private static void testFile(String fileName, int count) {
        RPCBattleFight.Request request = loadRequestFile(fileName);
        if (request == null) {
            return;
        }
        if (!prepareForRunning(request)) {
            System.out.println("prepare " + fileName + " failed!");
            return;
        }

        List<Long> timeCosts = new ArrayList<Long>();
        for (int i = 0; i < count + 2; ++i) {
            try {
                long t = System.currentTimeMillis();
                JavaBattleEngineWrapper.processFightRequest(request);
                timeCosts.add(System.currentTimeMillis() - t);
            } catch (Exception e) {
                System.out.println("???????");
                e.printStackTrace();
                return;
            }
        }
        LongSummaryStatistics stat = removeMinAndMax(timeCosts).stream().mapToLong(Long::longValue).summaryStatistics();
        System.out.println("File " + fileName + " result:" + stat.toString());
    }

    private static List<Long> removeMinAndMax(List<Long> list) {
        Collections.sort(list);
        return list.subList(1, list.size() - 1);
    }

    private static boolean prepareForRunning(RPCBattleFight.Request request) {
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

            RPCBattleFight.Response luaBattleResponse = BattleService.instance.getEngineWrapper().processFightRequest(request);

            String problem = TestHandler.compareBattleResult(luaBattleResponse, javaResponse);
            if (problem == null) {
                System.out.println("Java战斗结果和Lua相同!");
            } else {
                System.out.println("Java战斗结果和Lua不同!" + problem);
                return false;
            }

            System.out.println("replay size:" + getRequestSize(request));
            System.out.println("attackTroopCount: " + attackTroopCount + "  defenceTroopCount: " + defenceTroopCount);
            System.out.println("battle duration(ms): " + battleDuration);
            System.out.println("single java run time(ms): " + runTime);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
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
            System.out.println("can not read replay from " + fileName);
            return null;
        }
        request.debugScore = true;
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
