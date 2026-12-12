import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.file.Paths;

import org.apache.commons.io.FileUtils;

import com.camelgames.tools.FileConfig;

public class BattleEngineConverter {

    public static void main(String[] argv) throws Exception {
        FileConfig config = new FileConfig();

        String configFileName = "conf/battleengine_convert.conf";
        if (argv.length > 0) {
            configFileName = argv[0];
        }
        config.setConfigFileName(configFileName);
        config.init();

        // 客户端战斗引擎
        String sourceEngineDir = config.getProperty("source_engine_dir");//"C:\\work\\doomsday\\client\\dev\\Assets\\HotRes\\Lua\\BattleEngine";
        // 客户端战斗引擎logicManager
        String sourceLogicManager = config.getProperty("source_logic_manager");//"C:\\work\\doomsday\\client\\dev\\Assets\\HotRes\\Lua\\BattleEngine\\BattleLogicManager.txt";
        // 目标目录
        String targetRootDir = config.getProperty("target_root_dir"); //"C:\\work\\doomsday\\server\\DoomsdayServer1.0\\battle\\server";
        String targetEngineDir = Paths.get(targetRootDir, "BattleEngine").toString();

        replaceFileNameAndRequired(Paths.get(sourceLogicManager).getParent().toString(), targetRootDir, sourceLogicManager);
        String[] files = FileUtils.getFilesFromExtension(sourceEngineDir, new String[] { "txt" });
        for (String fileName : files) {
            if (!fileName.equals("BattleLogicManager.txt")) {
                replaceFileNameAndRequired(sourceEngineDir, targetEngineDir, fileName);
            }
        }
    }

    protected static int findFirstNotSpaceChar(String line) {
        for (int i = 0; i < line.length(); ++i) {
            if (!Character.isWhitespace(line.charAt(i))) {
                return i;
            }
        }
        return -1;
    }

    protected static void replaceFileNameAndRequired(String sourceEngineDir, String targetEngineDir, String fileName)
            throws IOException, FileNotFoundException {
        String serverFileName = fileName.replace(sourceEngineDir, targetEngineDir);
        serverFileName = serverFileName.replace(".txt", ".lua");
        File targetFileDir = new File(serverFileName);
        targetFileDir.getParentFile().mkdirs();
        OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(serverFileName), "utf-8");
        InputStreamReader reader = new InputStreamReader(new FileInputStream(fileName), "utf-8");
        BufferedReader br = new BufferedReader(reader);
        String line = null;

        int status = 0; //0表示正常状态，1表示切换到客户端模块，需要对每一行进行注释，2表示切换到服务端模块，需要把注释打开
        int clientBlockCount = 0;
        int serverBlockCount = 0;

        while ((line = br.readLine()) != null) {
            if (line.contains("require ")) {
                line = line.replace("require \"", "require \"battle/server/");
                line = line.replace("require '", "require 'battle/server/");
            }
            switch (status) {
            case 0:
                if (line.trim().equals("--for client")) {
                    status = 1;
                } else if (line.trim().equals("--for server")) {
                    status = 2;
                }
                break;
            case 1:
                if (line.trim().equals("--for client end")) {
                    clientBlockCount++;
                    status = 0;
                } else if (line.trim().length() > 0) {
                    int k = findFirstNotSpaceChar(line);
                    line = line.substring(0, k) + "--" + line.substring(k);
                }
                break;
            case 2:
                if (line.trim().equals("--for server end")) {
                    serverBlockCount++;
                    status = 0;
                } else if (line.trim().length() > 0) {
                    int k = findFirstNotSpaceChar(line);
                    if (line.substring(k).startsWith("--")) {
                        line = line.substring(0, k) + line.substring(k + 2);
                    } else {
                        throw new RuntimeException("文件" + serverFileName + "替换错误, server模块注释处理有问题!");
                    }
                }
                break;
            }
            writer.write(line + "\n");
        }
        writer.close();
        br.close();
        reader.close();
        if (clientBlockCount != serverBlockCount) {
            System.out.println("警告 文件" + serverFileName + "替换错误, clientBlockClient=" + clientBlockCount + ", serverBlockCount=" + serverBlockCount);
        }
        if (status != 0) {
            throw new RuntimeException("文件" + serverFileName + "结束状态不对，结束状态是 " + status);
        }
        if (clientBlockCount > 0) {
            System.out.println("文件" + serverFileName + " 有" + clientBlockCount + "个模块修改!");
        }
    }
}
