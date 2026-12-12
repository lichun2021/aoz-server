package akka.quickstart;

import akka.actor.typed.ActorRef;
import akka.actor.typed.Behavior;
import akka.actor.typed.javadsl.AbstractBehavior;
import akka.actor.typed.javadsl.ActorContext;
import akka.actor.typed.javadsl.Behaviors;
import akka.actor.typed.javadsl.Receive;

public class GreeterMain extends AbstractBehavior<GreeterMain.ISayHello> {

    /**
     * command to the GreeterMain to start the greeting process
     * 
     * 通知GreeterMain Actor开始打招呼的命令
     */
    public static class ISayHello {
        public final String name;

        public ISayHello(String name) {
            this.name = name;
        }
    }

    private final ActorRef<Greeter.IGreet> greeter;

    public static Behavior<ISayHello> create() {
        return Behaviors.setup(GreeterMain::new);
    }

    private GreeterMain(ActorContext<ISayHello> context) {
        super(context);
        // #create-actors
        greeter = context.spawn(Greeter.create(), "greeter");
        // #create-actors
    }

    @Override
    public Receive<ISayHello> createReceive() {
        return newReceiveBuilder().onMessage(ISayHello.class, this::onSayHello).build();
    }

    private Behavior<ISayHello> onSayHello(ISayHello command) {
        // #create-actors
        ActorRef<Greeter.IGreeted> replyTo = getContext().spawn(GreeterBot.create(3), command.name);
        greeter.tell(new Greeter.IGreet(command.name, replyTo));
        // #create-actors
        return this;
    }
}
