package com.camelgames.doomsdayserver.utils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class FileTools {
    public static void write(String name, String content) throws Exception {
        BufferedWriter writer = null;
        try {
            FileOutputStream fos = new FileOutputStream(name);
            writer = new BufferedWriter(new OutputStreamWriter(fos, "UTF8"));
            writer.write(content);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    public static void deleteSpecialFile(String path, String endfix) throws Exception {
        File[] list = new File(path).listFiles();
        if (list != null) {
            for (int i = 0; i < list.length; i++) {
                if (list[i].isDirectory()) {
                    findAllFiles(list[i].getAbsolutePath(), endfix);
                } else if (list[i].getAbsolutePath().endsWith(endfix)) {
                    Files.delete(Paths.get(list[i].getAbsolutePath()));
                }
            }
        }
    }

    public static List<File> findAllFiles(String path, String endfix) {
        ArrayList<File> ret = new ArrayList<File>();
        File[] list = new File(path).listFiles();
        if (list != null) {
            for (int i = 0; i < list.length; i++) {
                if (list[i].isDirectory()) {
                    continue;
                }
                if (list[i].getAbsolutePath().endsWith(endfix)) {
                    ret.add(list[i]);
                }
            }
        }
        return ret;
    }
}
