package com.camelgames.doomsdayserver.messagepack;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageAlias;
import com.camelgames.messages.MessageBase;
import com.camelgames.rpc.RPCErrorType;

public class MessageSchemaExporter {

    public static void main(String[] argv) throws Exception {

        List<Class> classes = GameUtility.getMessageBaseClasses("com.camelgames.doomsdayserver");
        classes.addAll(GameUtility.getMessageBaseClasses("com.camelgames.messages.view"));

        FileWriter schemeWriter = new FileWriter("schema/schema.txt");
        schemeWriter.write("------------------------------------------------------------------------------------------------------------------");
        schemeWriter.write('\r');
        schemeWriter.write('\n');
        schemeWriter.write("generated at " + new Date().toString());
        schemeWriter.write('\r');
        schemeWriter.write('\n');
        schemeWriter.write("------------------------------------------------------------------------------------------------------------------");
        schemeWriter.write('\r');
        schemeWriter.write('\n');
        schemeWriter.write('\r');
        schemeWriter.write('\n');
        schemeWriter.write('\r');
        schemeWriter.write('\n');
        schemeWriter.write('\r');
        schemeWriter.write('\n');
        StringBuilder sb = new StringBuilder();
        Collections.sort(classes, new Comparator<Class>() {
            @Override
            public int compare(Class o1, Class o2) {
                return o1.getCanonicalName().compareTo(o2.getCanonicalName());
            }
        });
        for (Class clazz : classes) {
            System.out.println(clazz.getName());
            if (clazz.getName().contains("ByteArrayResponseMessage"))
                continue;
            sb.append(((MessageBase) clazz.newInstance()).getScheme()).append('\r').append('\n');
        }
        schemeWriter.write(sb.toString());
        schemeWriter.close();
        System.out.println("Export schema.txt Success");

        FileWriter schemeWriterForDataDept = new FileWriter("schema/jsonSchemaForDataDept.txt");
        StringBuilder sbForDataDept = new StringBuilder();
        sbForDataDept.append("{ ").append('\r').append('\n');
        int size = classes.size();
        for (int i = 0; i < size; i++) {
            Class clazz = classes.get(i);
            System.out.println(clazz.getName());
            if (clazz.getName().contains("ByteArrayResponseMessage"))
                continue;
            sbForDataDept.append(((MessageBase) clazz.newInstance()).getStructureForDataDept(i == size - 1 ? false : true)).append('\r').append('\n');

        }
        sbForDataDept.append("}");

        schemeWriterForDataDept.write(sbForDataDept.toString());
        schemeWriterForDataDept.close();
        System.out.println("Export jsonSchemaForDataDept.txt Success");

        generateConfText();
        generateRpcAction();
        generateErrorType();
        copy("src/com/camelgames/doomsdayserver/GameEnums.java", "schema/GameEnums.java");
    }

    private static void generateErrorType() {
        try {
            FileWriter schemeWriter = new FileWriter("schema/ErrorType.txt");
            for (RPCErrorType type : RPCErrorType.values()) {
                if (type.id() > 0) {
                    StringBuilder sb = new StringBuilder();
                    sb.append(type.toString()).append(" = ").append(type.id()).append('\r').append('\n');
                    schemeWriter.write(sb.toString());
                }
            }
            schemeWriter.close();
            System.out.println("Export ErrorType Success ");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void generateConfText() {
        try {
            List<Class> classes = GameUtility.getMessageBaseClasses("com.camelgames.doomsdayserver");
            for (Class clazz : classes) {
                MessageAlias alias = (MessageAlias) clazz.getAnnotation(MessageAlias.class);
                String fileName = null;
                if (alias == null) {
                    fileName = clazz.getSimpleName();
                } else {
                    fileName = alias.name();
                }

                if (!fileName.startsWith("RPC") && !(fileName.indexOf("MessageBase") >= 0 || fileName.indexOf("Request") >= 0 || fileName.indexOf("Response") >= 0)) {
                    FileWriter schemeWriter = new FileWriter("schema/confText/" + fileName + ".txt");
                    schemeWriter.write(((MessageBase) clazz.newInstance()).getField());
                    schemeWriter.close();
                }
            }
            System.out.println("Export confText Success ");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void generateRpcAction() {
        try {
            FileWriter schemeWriter = new FileWriter("schema/ServerAPI.txt");
            List<Class> classes = GameUtility.getMessageBaseClasses("com.camelgames.doomsdayserver.messagepack.messages.rpc");
            schemeWriter.write(serverApiHeader());
            Map<String, String> actions = new HashMap<String, String>();
            for (Class clazz : classes) {
                if (clazz.getSimpleName().indexOf("Request") >= 0) {
                    actions.putAll(((MessageBase) clazz.newInstance()).getRpcActionRequest());
                }
            }
            List<Map.Entry<String, String>> list = new ArrayList<Map.Entry<String, String>>(actions.entrySet());
            Collections.sort(list, new Comparator<Map.Entry<String, String>>() {

                @Override
                public int compare(Entry<String, String> o1, Entry<String, String> o2) {
                    return o1.getKey().toLowerCase().compareTo(o2.getKey().toLowerCase());
                }
                
            });
            for (Map.Entry<String, String> mapping : list) {
                String action = mapping.getValue();
                schemeWriter.write(action);
            }
            
            schemeWriter.write("require 'Network/ServerAPIExt'");
            schemeWriter.write("\r\n");
            schemeWriter.write("return ServerAPI ");
            schemeWriter.close();
            System.out.println("Export RpcAction Success ");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static String serverApiHeader() {
        StringBuffer sb = new StringBuffer();
        sb.append("-- Auto generated. Donot modify it. If you want to extend the api, do it in ServerAPIExt.txt").append('\r').append('\n');
        sb.append("require \"Global\"").append('\r').append('\n');
        sb.append("require \"Network/NetworkManager\"").append('\r').append('\n').append('\r').append('\n');
        sb.append("-- Global instance").append('\r').append('\n');
        sb.append("ServerAPI={}").append('\r').append('\n').append('\r').append('\n');
        sb.append("ServerAPI.action = {").append('\r').append('\n');
        sb.append(generateRpcActionProtocol());
        sb.append("}").append('\r').append('\n').append('\r').append('\n');
        return sb.toString();
    }

    public static String generateRpcActionProtocol() {
        StringBuffer sb = new StringBuffer();
        try {
            Map<String, String> protoMap = new LinkedHashMap<String, String>();
            List<Class> classes = GameUtility.getMessageBaseClasses("com.camelgames.doomsdayserver.messagepack.messages.rpc");
            for (Class clazz : classes) {
                String[] proto = ((MessageBase) clazz.newInstance()).getRpcActionProtocol();
                protoMap.put(proto[1], proto[0]);
            }
            List<Map.Entry<String, String>> list = new ArrayList<Map.Entry<String, String>>(protoMap.entrySet());
            Collections.sort(list, new Comparator<Map.Entry<String, String>>() {

                @Override
                public int compare(Entry<String, String> o1, Entry<String, String> o2) {
                    return Integer.valueOf(o1.getKey()).compareTo(Integer.valueOf(o2.getKey()));
                }
                
            });
            for (Map.Entry<String, String> mapping : list) {
                String prtl = mapping.getValue();
                String num = mapping.getKey();
                if (prtl.indexOf(".") >= 0)
                    prtl = prtl.substring(0, prtl.indexOf("."));
                sb.append("    ").append(prtl).append("=").append(num).append(",").append('\r').append('\n');
            }
//            for (Entry<String, String> ent : protoMap.entrySet()) {
//                String prtl = ent.getValue();
//                String num = ent.getKey();
//                if (prtl.indexOf(".") >= 0)
//                    prtl = prtl.substring(0, prtl.indexOf("."));
//                sb.append("    ").append(prtl).append("=").append(num).append(",").append('\r').append('\n');
//            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sb.toString();
    }

    public static void copy(String from, String to) throws Exception {
        FileInputStream fi = new FileInputStream(new File(from));
        FileOutputStream fo = new FileOutputStream(new File(to));
        FileChannel in = fi.getChannel();// 得到对应的文件通道
        FileChannel out = fo.getChannel();// 得到对应的文件通道
        in.transferTo(0, in.size(), out);// 连接两个通道，并且从in通道读取，然后写入out通道

        if (fi != null)
            fi.close();

        if (in != null)
            in.close();

        if (fo != null)
            fo.close();

        if (out != null)
            out.close();
        System.out.println("Copy from :" + from + "  to :" + to);
    }
}
