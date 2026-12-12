package com.camelgames.doomsdayserver.servlet;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.messages.MyMessagePack;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

//@WebServlet("/battle_test")
public class BattleTestUploadServlet extends HttpServlet {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public static String path = "conf/";
	public static String filePath = "conf/BattleTest.txt";
	public static String battleDataPath = "conf/BattleData.txt";

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
//        InputStream inputStream = request.getInputStream();
//        Workbook workbook = new XSSFWorkbook(inputStream);
//        Sheet sheet = workbook.getSheetAt(0);
		LoggerService.debug("BattleTestUploadServlet begin");
        Part filePart = request.getPart("excelFile");
        String fileName = getFileName(filePart); // 获取文件名
        String filePath = path + fileName; // 保存文件的路径
        InputStream inputStream = filePart.getInputStream();

        FileOutputStream outputStream = new FileOutputStream(filePath);
        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, bytesRead);
        }
        outputStream.close();
        inputStream.close();

        
        FileInputStream fileInputStream = new FileInputStream(filePath);
        InputStreamReader inputStreamReader = new InputStreamReader(fileInputStream, "UTF-8");
        BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

        StringBuilder stringBuilder = new StringBuilder();
        String line;
        while ((line = bufferedReader.readLine()) != null) {
            stringBuilder.append(line);
        }
        
        String fileContent = stringBuilder.toString();
        LoggerService.debug("BattleTestUploadServlet fileContent:{}",fileContent);
        
        
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode jsonNode = objectMapper.readTree(fileContent);
        
        BattleData battleData2 = new BattleData();
        try {
			battleData2.updateFromJson(jsonNode);
			FileOutputStream outputStream2 = new FileOutputStream(battleDataPath);
			String jsonString2 = GameUtility.transferToValidJson(battleData2);
			System.out.println(jsonString2);
			BASE64Encoder encoder = new BASE64Encoder();
			byte[] battleDataBytes = MyMessagePack.getInstance().write(battleData2);
			String battleDataStr = encoder.encode(battleDataBytes);
			outputStream2.write(battleDataBytes);
			
			//测试
//			BASE64Decoder decoder = new BASE64Decoder();
//			byte[] decodeData = decoder.decodeBuffer(battleDataStr);
//			BattleData battleData3 = MyMessagePack.getInstance().read(decodeData, BattleData.class);
//			System.out.println(battleDataStr);
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			LoggerService.error("BattleTestUploadServlet error :{}",e.getMessage());
			e.printStackTrace();
		}
        
        bufferedReader.close();
        inputStreamReader.close();
        fileInputStream.close();

        
        
        
//        String jsonString2 = GameUtility.transferToValidJson(battleData2);
//        System.out.println(jsonString2);

        response.setStatus(HttpServletResponse.SC_OK);
    }
	
	private String getFileName(Part part) {
	    String contentDisposition = part.getHeader("content-disposition");
	    String[] elements = contentDisposition.split(";");
	    for (String element : elements) {
	        if (element.trim().startsWith("filename")) {
	            return element.substring(element.indexOf('=') + 1).trim()
	                    .replace("\"", "");
	        }
	    }
	    return null;
	}
}