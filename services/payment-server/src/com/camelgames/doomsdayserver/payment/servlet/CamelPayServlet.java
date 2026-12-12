package com.camelgames.doomsdayserver.payment.servlet;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.io.IOUtil;

import com.camelgames.doomsdayserver.payment.bean.CamelPaymentOrder;
import com.camelgames.doomsdayserver.payment.bean.CamelPaymentOrder.CamelOrderStatus;
import com.camelgames.doomsdayserver.payment.rpc.RequestContext;
import com.camelgames.doomsdayserver.payment.service.LoggerService;
import com.camelgames.doomsdayserver.payment.service.PaymentService;
import com.camelgames.tools.JsonUtils;

public class CamelPayServlet extends HttpServlet {
    private static final long serialVersionUID = -6245240334626096677L;
    
    public void doPost(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {
        doGet(pRequest, pResponse);
    }
 
    public void doGet(HttpServletRequest pRequest, HttpServletResponse pResponse) throws IOException, ServletException {
        RequestContext context = RequestContext.newInstance();
        pRequest.setAttribute("logName", "camel_pay");
        context.setHttpRequest(pRequest);
        InputStream is = null;
        String contentStr = null;
        try {
            //数据格式,参见appstore_callback表数据
            context.begin();
            is = pRequest.getInputStream();
            contentStr = IOUtil.toString(is, "utf-8");
            LoggerService.debug("from camel pay callback:"+contentStr);
            Map map = JsonUtils.fromStringToMap(contentStr);
            CamelOrderStatus result = CamelOrderStatus.SUCCESS;
            if(map == null || !map.containsKey("transaction_id")) {
                result = CamelOrderStatus.DATA_ERROR;
            }else {
                CamelPaymentOrder order = new CamelPaymentOrder();
                order.fromMap(map);
                if(order.notificationType == 2) {//退款
                    String gameOrderId = PaymentService.instance.getGameOrderIdBySourceOrderId(order.source, order.transaction_id);  
                    if(gameOrderId != null ) {
                        PaymentService.instance.updateOrderRefundStatus(gameOrderId);                        
                    }else {
                        LoggerService.error(" camel_pay callback the receive refund order event is not exist order=" + order.transaction_id);
                    }
                    result = CamelOrderStatus.SUCCESS;
                }else {
                    result = PaymentService.instance.camelpayToGameServer(order);
                }               
            }
                      
             PrintWriter writer = pResponse.getWriter();
            writer.print(result.name());
            writer.flush();
            context.end();
        } catch (Exception e) {
            LoggerService.error("camel pay callback error, data:" + contentStr, e);
            try {
                writeHtml(pResponse, CamelOrderStatus.INTERNAL_ERROR.name());
            }catch(Exception ex) {
                
            }
            context.fail();
        } finally {
           
        }
    }
    
    private void writeHtml(HttpServletResponse response, String content) throws IOException {
        PrintWriter out = response.getWriter();
        response.setContentType("text/html; charset=utf-8");
        out.print(content);
        out.flush();
    }
}
