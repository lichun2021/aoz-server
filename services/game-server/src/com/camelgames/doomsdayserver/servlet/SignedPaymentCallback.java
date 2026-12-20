package com.camelgames.doomsdayserver.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import javax.servlet.http.*;
import com.camelgames.doomsdayserver.bean.*;
import com.camelgames.doomsdayserver.configs.*;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.*;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPay3PartyReceipt;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.messages.internalrpc.RPCPaymentReceipt;
import com.camelgames.messages.view.ViewReceiptResult;

/** Verification precedes lookup. No HTTP acknowledgement or client update before commit. */
public abstract class SignedPaymentCallback extends HttpServlet {
    protected static final class Notification {
        final String source, order, receipt;
        final BigDecimal amount;
        public Notification(String source,String order,String receipt,BigDecimal amount) {
            this.source=source; this.order=order; this.receipt=receipt; this.amount=amount;
        }
    }

    protected abstract Notification verify(HttpServletRequest request) throws Exception;
    protected String failure() { return "failure"; }

    @Override public final void doPost(HttpServletRequest req,HttpServletResponse res) throws IOException {
        doGet(req,res);
    }

    @Override public final void doGet(HttpServletRequest req,HttpServletResponse res) throws IOException {
        if (!com.camelgames.PaymentDelivery.external()) {
            res.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            res.getWriter().print(failure());
            return;
        }
        boolean committed=false;
        RequestContext context=null;
        try {
            Notification note=verify(req);
            if (note==null || note.order==null || note.receipt==null || note.receipt.trim().isEmpty()) return;
            context=RequestContext.newInstance();
            context.setHttpRequest(req);
            context.begin();
            PaymentService service=PaymentService.instance;
            PaymentOrder order=service.findPaymentOrder(note.order);
            if (order==null || !note.order.equals(order.getOrderId())) return;
            PaymentConf product=PaymentConfManager.instance.getPaymentConf(order.getConfKey());
            if (product==null || note.amount.signum()<=0 ||
                    note.amount.compareTo(new BigDecimal(Float.toString(product.getRmbPrice())))!=0) return;
            UserInfo user=AccountService.instance.getUserInfo(order.getUserId());
            if (user==null || !user.isLocalUser()) return;
            context.setCurrentUser(user);
            RPCPaymentReceipt.Response proof=new RPCPaymentReceipt.Response();
            proof.result=new ViewReceiptResult();
            proof.result.status=1;
            proof.result.gameOrderId=note.order;
            proof.result.sourceOrderId=note.receipt;
            proof.result.itemId=product.getProductId();
            RPCPay3PartyReceipt.Response response=service.processReceiptResult(user,note.source,"",proof,
                    note.order,user.getAOZCoinMap(),null);
            if (response==null || response.status!=1) return;
            context.end();
            committed=true;
            if (response.payType!=null) {
                ViewService.instance.fillResponseMessage(response);
                response.commonResponse=context.getDefaultCommonResponse().getMessage();
                WorldMessageManager.instance.send(user.getId(),response);
                context.sendAllMessages();
                context.syncViewData();
            }
        } catch (Exception ex) {
            LoggerService.error("Payment callback failed at "+(committed?"notification":"verification or settlement"));
        } finally {
            if (context!=null) {
                try { if (!committed) context.fail(); }
                finally { context.clear(); }
            }
            res.getWriter().print(committed?"success":failure());
        }
    }
}
