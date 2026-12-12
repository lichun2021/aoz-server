package com.camelgames.doomsdayserver.configs;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map.Entry;
import java.util.Properties;

import org.dom4j.DocumentException;
import org.msgpack.MessagePack;
import org.msgpack.type.MapValue;
import org.msgpack.type.Value;

import com.camelgames.doomsdayserver.messagepack.messages.conf.Conf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.messages.MyMessagePack;

public class ConfigExporter {

    /**
     * @param args
     * @throws DocumentException
     * @throws IOException
     */
    public static void main(String[] args) throws Exception {
        ConfigManager manager = new ConfigManager();
        Properties properties = new Properties();
        File confFile = new File("exporter.conf");

        XMLConfigLoader.path = "xml/";
        String binfileName = "conf.bin";
        new LoggerService();
        if (confFile.exists()) {
            InputStream is = new FileInputStream(confFile);
            properties.load(is);
            is.close();
            XMLConfigLoader.path = properties.getProperty("xml_path", "xml/");
            binfileName = properties.getProperty("export_path", "conf_local.bin");
        }

        manager.init();
        MessagePack msgpack = new MessagePack();
        FileOutputStream binOutput = new FileOutputStream(binfileName);
        //msgpack.write(binOutput, manager.getConf());
        Conf conf = manager.getConf();
        byte[] bytes = msgpack.write(conf);
        //byte[] bytes = GameUtility.gzip(msgpack.write(conf));
        binOutput.write(bytes);
        binOutput.close();

        FileOutputStream textOutput = new FileOutputStream(binfileName + ".txt");
        textOutput.write(manager.getConf().toString().getBytes("utf-8"));
        textOutput.close();
        System.out.println("success!");

        analysis(bytes);
    }

    private static void analysis(byte[] bytes) throws IOException {
        Value value = MyMessagePack.getInstance().read(bytes);
        MapValue mapValue = value.asMapValue();
        List<ConfItem> items = new ArrayList<ConfigExporter.ConfItem>();
        for (Entry<Value, Value> entry : mapValue.entrySet()) {
            ConfItem item = new ConfItem();
            item.name = entry.getKey().toString();
            item.size = MyMessagePack.getInstance().write(entry.getValue()).length;
            items.add(item);
        }
        Collections.sort(items, new Comparator<ConfItem>() {
            @Override
            public int compare(ConfItem arg0, ConfItem arg1) {
                if (arg0.size > arg1.size) {
                    return -1;
                } else if (arg0.size < arg1.size) {
                    return 1;
                }
                return arg0.name.compareTo(arg1.name);
            }
        });

        NumberFormat nt = NumberFormat.getPercentInstance();
        nt.setMinimumFractionDigits(2);
        for (ConfItem item : items) {
            System.out.println(item.name + "\t" + item.size + "\t" + nt.format(item.size * 1.0f / bytes.length));
        }
        System.out.println("配置成功生成!");
    }

    public static class ConfItem {
        String name;
        int size;
    }

}
