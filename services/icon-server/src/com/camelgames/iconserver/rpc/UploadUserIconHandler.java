package com.camelgames.iconserver.rpc;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.apache.commons.lang.StringUtils;

import com.camelgames.Constants;
import com.camelgames.iconserver.messagepack.messages.rpc.RPCUploadIcon;
import com.camelgames.iconserver.service.LoggerService;
import com.camelgames.messages.internalrpc.BaseResponseMessage;

public class UploadUserIconHandler extends HttpServlet {

    private static final long serialVersionUID = 1L;

    public void doPost(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {
        doGet(pRequest, pResponse);
    }

    public void doGet(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {
        try {
            DiskFileItemFactory factory = new DiskFileItemFactory();
            ServletFileUpload upload = new ServletFileUpload(factory);

            List<FileItem> items = upload.parseRequest(pRequest);
            long userId = 0;
            String localPath = "";
            byte[] fileUpload = null;
            String token = null;
            for (FileItem file : items) {
                if (file.isFormField()) {
                    if (file.getFieldName().equals("uid")) {
                        userId = Long.parseLong(file.getString());
                    } else if(file.getFieldName().equals("localPath")) {
                        localPath = file.getString();
                    } else if (file.getFieldName().equals("token")) {
                        token = file.getString();
                    }
                } else {
                    fileUpload = file.get();
                }
            }
            LoggerService.debug("file path :" + localPath);
            
            if (fileUpload != null && userId != 0) {
                RPCUploadIcon.Request request = new RPCUploadIcon.Request();
                request.userId = userId;
                request.fileUpload = fileUpload;
                request.localPath = localPath;
                request.token = token;
                RequestContext context = RequestProcessor.getInstance().generateRequest(request);
                BaseResponseMessage result = RequestProcessor.getInstance().processRequest(context);
                output(pRequest, pResponse, context, result);
            } 
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void output(HttpServletRequest httpRequest, HttpServletResponse httpResponse, RequestContext context, BaseResponseMessage responseMessage) throws IOException {
        if (StringUtils.equals(httpRequest.getServletPath(), Constants.http_request_uri_upload_usericon_prefix)) {
            httpResponse.setContentType("text/html;charset=UTF-8");
            httpResponse.getOutputStream().write(responseMessage.toString().getBytes("utf-8"));
        } else {
            RequestProcessor.getInstance().getMsgpack().write(httpResponse.getOutputStream(), responseMessage);
        }
    }

}
