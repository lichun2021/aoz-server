package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.rpc.RPCWarning;

public class WarningService {
    public static WarningService instance;
    protected GameStorageManager storageManager;

    public WarningService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public ResponseMessage defaulWaringProcess(RequestContext context) {
        RPCWarning warning = context.getWarning();
        if (warning == null) {
            throw RPCExceptions.warning(RPCErrorType.ErrorDataError, "no warning ");
        }
        switch (warning.getCode()) {

        default:
            throw warning;
        }
    }

}