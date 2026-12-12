package com.camelgames.doomsdayserver.sso.messagepack;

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

import com.camelgames.messages.MessageAlias;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.ServerUtility;

public class MessageSchemaExporter {

    public static void main(String[] argv) throws Exception {
        ArrayList<Class> classes = ServerUtility.getClasses("com.camelgames.superkingserver", false);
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
            sb.append(((MessageBase) clazz.newInstance()).getScheme()).append('\r').append('\n');
        }
        schemeWriter.write(sb.toString());
        schemeWriter.close();
        System.out.println("Export schema.txt Success");

        generateConfText();
        generateRpcAction();
    }

    public static void generateConfText() {
        try {
            ArrayList<Class> classes = ServerUtility.getClasses("com.camelgames.superkingserver", false);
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
            ArrayList<Class> classes = ServerUtility.getClasses("com.camelgames.superkingserver.messagepack.messages.rpc", false);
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
            ArrayList<Class> classes = ServerUtility.getClasses("com.camelgames.superkingserver.messagepack.messages.rpc", false);
            for (Class clazz : classes) {
                String[] proto = ((MessageBase) clazz.newInstance()).getRpcActionProtocol();
                protoMap.put(proto[1], proto[0]);
            }

            for (Entry<String, String> ent : protoMap.entrySet()) {
                String prtl = ent.getValue();
                String num = ent.getKey();
                if (prtl.indexOf(".") >= 0)
                    prtl = prtl.substring(0, prtl.indexOf("."));
                sb.append("    ").append(prtl).append("=").append(num).append(",").append('\r').append('\n');
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sb.toString();
    }

    public static void copyGameEnums(String from, String to) throws Exception {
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
