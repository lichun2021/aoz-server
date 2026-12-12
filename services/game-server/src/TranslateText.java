import java.net.URLDecoder;

public class TranslateText {

    public static void main(String[] args) throws Exception {
        String str = "%E5%87%BA%E5%94%AE11%E5%A0%A1";
        System.out.println(URLDecoder.decode(str, "utf8"));
    }

}
