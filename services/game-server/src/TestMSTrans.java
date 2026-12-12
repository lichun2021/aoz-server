import com.memetix.mst.language.Language;
import com.memetix.mst.translate.Translate;

public class TestMSTrans {
    public static void main(String[] args) throws Exception {
        String clientId = "9e6ba0ed-1dcb-4b2a-bd04-e927bc4552ee";
        String clientSecret = "JLNy+KUF6+9jXorVLNTdObLLlHTXr0Zr/kckDgfAHDI=";
        Translate.setClientId(clientId);
        Translate.setClientSecret(clientSecret);
        String slovakString = "什么回事";
        String txt = null;
        try {
            txt = Translate.execute(slovakString, Language.CHINESE_SIMPLIFIED, Language.ENGLISH);
            System.out.print(txt);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
