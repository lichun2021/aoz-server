package com.camelgames.doomsdayserver;

import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.XMLConfigLoader;
import com.camelgames.doomsdayserver.schedule.TestBattleEngineEventForFile;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.battle.BattleService;

public class BattleEngineCompareFile {
    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Usage:   java -classpath XXXX com.camelgames.doomsdayserver.BattleEngineCompareFile <search path> <result file> !");
            return;
        }
        ConfigManager manager = new ConfigManager();
        new LoggerService();
        XMLConfigLoader.path = "conf/";
        manager.init();
        new BattleService();
        BattleService.instance.onBootstrap();
        String searchPath = args[0];
        String resultFile = args[1];
        new TestBattleEngineEventForFile(searchPath, resultFile).exec();
    }
}
