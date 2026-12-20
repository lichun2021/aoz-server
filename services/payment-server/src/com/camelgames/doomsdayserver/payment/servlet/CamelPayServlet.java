package com.camelgames.doomsdayserver.payment.servlet;

import java.io.IOException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.camelgames.doomsdayserver.payment.bean.CamelPaymentOrder.CamelOrderStatus;

/** The legacy unsigned JSON endpoint has no authenticated receipt or refund identity.
 * Leave the upstream transaction pending for reconciliation. Never forward it as trusted RPC.
 */
public class CamelPayServlet extends HttpServlet {
    private static final long serialVersionUID = -6245240334626096677L;

    public void doPost(HttpServletRequest request,HttpServletResponse response) throws IOException {
        doGet(request,response);
    }

    public void doGet(HttpServletRequest request,HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        response.getWriter().print(CamelOrderStatus.NOTIFICATION_SERVER_ERROR.name());
    }
}
