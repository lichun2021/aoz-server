package com.camelgames.robot.fsm2.model.fsm;

import akka.actor.AbstractLoggingFSM;

public abstract class AbstractModelFSM<S, D> extends AbstractLoggingFSM<S, D> {

    abstract void dsl();
}
