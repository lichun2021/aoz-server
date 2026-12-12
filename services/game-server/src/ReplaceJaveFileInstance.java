import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.io.FileUtils;

public class ReplaceJaveFileInstance {
    public static void main(String[] args) {
        String sourceFileDir = "G:\\svn\\slg\\SLGServer1.0.1\\src";
        String[] files = FileUtils.getFilesFromExtension(sourceFileDir, new String[] { "java" });
        Map<String, String> replaceMap = getReplaceMap();
        for (String fileName : files) {
//            replaceFileNameAndRequired(fileName, replaceMap);
        }
    }
    
    


    static Map<String, String> getReplaceMap() {
        try {
            InputStreamReader reader = new InputStreamReader(new FileInputStream("e:/class_replace.log"), "utf-8");
            BufferedReader br = new BufferedReader(reader);
            String line = null;
            List<String> allList = new ArrayList<String>();
            while ((line = br.readLine()) != null) {
                allList.add(line);
            }

            Map<String, String> retMap = new HashMap<String, String>();
            for (int index = 0; index < allList.size(); index = index + 2) {
                retMap.put(allList.get(index), allList.get(index + 1));
            }
            return retMap;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
