package com.camelgames.doomsdayserver.lua.server;

import java.util.ArrayList;
import java.util.List;

strictfp public class EventHandler {
    public static abstract class Handler {
        public EventHandler owner;

        public Handler(EventHandler owner) {
            this.owner = owner;
        }

        abstract public void Handle(Object... args);
    }

    public List<Handler> handlers = new ArrayList<>();

    public void Add(Handler handler) {
        handlers.add(handler);
    }

    public void Handle(Object... args) {
        for (Handler handler: this.handlers) {
            handler.Handle(args);
        }
    }
}
