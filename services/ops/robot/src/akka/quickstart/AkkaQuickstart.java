package akka.quickstart;

import java.io.IOException;

import akka.actor.typed.ActorSystem;

/**
 * https://developer.lightbend.com/guides/akka-quickstart-java/index.html
 */
public class AkkaQuickstart {

    public static void main(String[] args) {
        // #actor-system
        final ActorSystem<GreeterMain.ISayHello> greeterMain = ActorSystem.create(GreeterMain.create(), "helloakka");
        // #actor-system

        // #main-send-messages
        greeterMain.tell(new GreeterMain.ISayHello("Charles"));
        // #main-send-messages

        try {
            System.out.println(">>> Press ENTER to exit <<<");
            System.in.read();
        } catch (IOException ignored) {
        } finally {
            greeterMain.terminate();
        }
    }

}
