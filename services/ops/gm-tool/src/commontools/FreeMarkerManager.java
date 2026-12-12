package commontools;

import java.io.File;
import java.io.IOException;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.JsonUtils;
import freemarker.template.Configuration;
import freemarker.template.DefaultObjectWrapper;
import freemarker.template.Template;
import freemarker.template.TemplateException;

public class FreeMarkerManager {
	private Configuration templateConfig= new Configuration();
	private String templateDiretoryPath="WEB-INF/template";
	static private FreeMarkerManager instance;
	private FreeMarkerManager(){}
	
	public static FreeMarkerManager getInstance(){
		if(instance==null){
			instance=new FreeMarkerManager();
			init();
		};
		return instance;
	}
    /**
     * 初始化freemarker配置
     * */
    static private void init() {
        try {
            File path = ApplicationBeanFactory.getResource(instance.templateDiretoryPath).getFile();
            instance.templateConfig.setDirectoryForTemplateLoading(path);
            instance.templateConfig.setClassicCompatible(true);
        } catch (Exception e) {
            try {
            	instance.templateConfig.setDirectoryForTemplateLoading(new File(instance.templateDiretoryPath));
            	instance.templateConfig.setClassicCompatible(true);
            } catch (IOException e1) {
                throw new RuntimeException(e1);
            }
        }
        instance.templateConfig.setObjectWrapper(new DefaultObjectWrapper());
    }
    
    
    public String transform(String templateName, Map<String, ? extends Object> dataMap) throws IOException, TemplateException {
    	LoggerService.info("templateName data is {}", JsonUtils.toString(dataMap));
    	if(System.getProperty("os.name").toLowerCase().startsWith("win"))
    	    System.out.println("templateName data is \t"+JsonUtils.toString(dataMap));
        Template temp = null;
        temp = templateConfig.getTemplate(templateName, "utf8");
        StringWriter output = new StringWriter();
        temp.process(dataMap == null ? new HashMap<String, Object>() : dataMap, output);
        return output.getBuffer().toString();
    }
}
