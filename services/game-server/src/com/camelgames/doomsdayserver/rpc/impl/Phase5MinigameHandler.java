package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService;
import com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.DirectFinishStageResult;
import com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.MoveFigureNewResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase5;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;

/**
 * AOZ 1.3.885 Phase 5 Official RPC Handler (final 2 non-excluded client RPCs -> 100.0% coverage).
 *
 * Auto-discovered by RequestProcessor (handlerPackages = com.camelgames.doomsdayserver.rpc.impl).
 *
 * Registered @RPCMethodAnnotation actions:
 *   1. 810042 DirectFinishStageTask (RPCAction.directFinishStageTask)
 *   2. 810065 RemoveMoveFigureNew   (RPCAction.removeMoveFigureNew)
 */
@RPCAnnotation
public class Phase5MinigameHandler {

    // 1. DirectFinishStageTask (810042)
    @RPCMethodAnnotation
    public RPCPhase5.DirectFinishStageTaskResponse directFinishStageTask(
            RequestContext context, RPCPhase5.DirectFinishStageTaskRequest request) {
        int tid = (request != null && request.taskId != null) ? request.taskId.intValue() : 1;
        DirectFinishStageResult res = Phase5MinigameService.instance.directFinishStageTask(context.getUser(), tid);

        RPCPhase5.DirectFinishStageTaskResponse resp = new RPCPhase5.DirectFinishStageTaskResponse();
        resp.taskId = Integer.valueOf(res.taskId);
        resp.finished = Boolean.valueOf(res.finished);
        resp.groupId = Integer.valueOf(res.groupId);
        resp.groupFinish = Boolean.valueOf(res.groupFinish);
        resp.rewards = res.rewards;
        resp.tasks = res.tasks;
        return resp;
    }

    // 2. RemoveMoveFigureNew (810065)
    @RPCMethodAnnotation
    public RPCPhase5.RemoveMoveFigureNewResponse removeMoveFigureNew(
            RequestContext context, RPCPhase5.RemoveMoveFigureNewRequest request) {
        MoveFigureNewResult res = Phase5MinigameService.instance.removeMoveFigureNew(
                context.getUser(), request != null ? request.gids : null);

        RPCPhase5.RemoveMoveFigureNewResponse resp = new RPCPhase5.RemoveMoveFigureNewResponse();
        resp.moveFigureNewGids = res.remainingGids;
        resp.removedGids = res.removedGids;
        resp.ok = Boolean.TRUE;
        return resp;
    }
}
