package com.camelgames.robot.fsm2.message;

import akka.actor.typed.ActorRef;

public class Message {

    private final Request request;
    public ActorRef<Response> replyTo;

    public Message(Request request, ActorRef<Response> replyTo) {
        this.request = request;
        this.replyTo = replyTo;
    }
}
