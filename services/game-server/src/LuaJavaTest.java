

import java.io.IOException;

import org.dom4j.DocumentException;
import org.keplerproject.luajava.LuaException;
import org.keplerproject.luajava.LuaState;
import org.keplerproject.luajava.LuaStateFactory;

import com.camelgames.tools.Time;


public class LuaJavaTest {
    public static void main(String[] args) throws InterruptedException, LuaException, DocumentException, IOException {
        System.out.println(System.getProperty("java.library.path"));
        LuaState L = LuaStateFactory.newLuaState();
        L.openLibs();
        long time = Time.nowLong();
        L.LdoFile("battle/server/BattleTest.lua");
        System.out.println("fight request duration: " + (Time.nowLong() - time));

    }
}
