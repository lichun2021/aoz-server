import java.util.ArrayList;
import java.util.Date;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

import org.reflections.Reflections;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.core.type.filter.RegexPatternTypeFilter;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.battlechat.callbacks.BCCallbackEvent;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.cross.client.callbacks.CrossCallbackEvent;
import com.camelgames.doomsdayserver.cross.client.callbacks.CrossForwardRequestCallback;
import com.camelgames.doomsdayserver.crosskingdomwar.callbacks.CrossKingdomWarCallbackEvent;
import com.camelgames.doomsdayserver.crosslaba.callbacks.CLCallbackEvent;
import com.camelgames.doomsdayserver.crossmine.callbacks.CrossMineCallbackEvent;
import com.camelgames.doomsdayserver.expeditionwar.callbacks.EWCallbackEvent;
import com.camelgames.doomsdayserver.legendwar.callbacks.LWCallbackEvent;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.race.callback.AlliVsServerCallbackEvent;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.spacewar.callbacks.STWarCallbackEvent;
import com.camelgames.doomsdayserver.supercarnival.callback.SuperCarnivalWarCallbackEvent;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;

public class TestReflectScanner {
    public static void testMailManager() throws Exception {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(true);
        scanner.addIncludeFilter(new RegexPatternTypeFilter(Pattern.compile(".*")));
        Set<BeanDefinition> allMailClassList = scanner.findCandidateComponents("com.camelgames.doomsdayserver.bean");
        Set<String> springClassNames = new TreeSet<>();
        for (BeanDefinition bd : allMailClassList) {
            String className = bd.getBeanClassName();
            Class<?> beanClass = Class.forName(className);
            if (MailBasic.class.isAssignableFrom(beanClass)) {
                springClassNames.add(className);
            }
        }

        Set<String> reflectClassNames = new TreeSet<>();
        Reflections reflections = new Reflections("com.camelgames.doomsdayserver.bean");
        for (Class<? extends MailBasic> mailClass : reflections.getSubTypesOf(MailBasic.class)) {
            if (GameUtility.isSpringComponent(mailClass) && GameUtility.isInPackage(mailClass.getName(), "com.camelgames.doomsdayserver.bean")) {
                reflectClassNames.add(mailClass.getName());
            }
        }
        if (!compareSet(springClassNames, reflectClassNames)) {
            System.out.println("mailManager 扫描代码逻辑错误!");
            System.exit(0);
        } else {
            System.out.println("mailManager 扫描代码结果相同!");
        }
    }

    private static boolean compareSet(Set<String> s1, Set<String> s2) {
        for (String s : s1) {
            if (!s2.contains(s)) {
                System.out.println(s + "在集合s1中出现但是在s2中没有！");
                return false;
            }
        }

        for (String s : s2) {
            if (!s1.contains(s)) {
                System.out.println(s + "在集合s2中出现但是在s1中没有！");
                return false;
            }
        }
        return true;

    }

    private static void testAddRegister(Class<?> clazz) throws Exception {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(true);
        scanner.addIncludeFilter(new RegexPatternTypeFilter(Pattern.compile(".*")));
        Set<BeanDefinition> allMailClassList = scanner.findCandidateComponents(clazz.getPackage().getName());
        Set<String> springClassNames = new TreeSet<>();
        for (BeanDefinition bd : allMailClassList) {
            String className = bd.getBeanClassName();
            Class<?> beanClass = Class.forName(className);
            if (CrossCallbackEvent.class.isAssignableFrom(beanClass)) {
                springClassNames.add(className);
            }
        }

        Set<String> reflectClassNames = new TreeSet<>();
        Reflections reflections = new Reflections(clazz.getPackage().getName());
        for (Class<? extends CrossCallbackEvent> callbackClass : reflections.getSubTypesOf(CrossCallbackEvent.class)) {
            if (GameUtility.isSpringComponent(callbackClass) && GameUtility.isInPackage(callbackClass.getName(), clazz.getPackage().getName())) {
                reflectClassNames.add(callbackClass.getName());
            }
        }
        if (!compareSet(springClassNames, reflectClassNames)) {
            System.out.println("addRegister " + clazz.getName() + " 扫描代码逻辑错误!");
            System.exit(0);
        } else {
            System.out.println("addRegister " + clazz.getName() + " 扫描结果相同!");
        }

    }

    private static void testTcpRPCResponseHandler() throws Exception {
        testAddRegister(CrossCallbackEvent.class);
        testAddRegister(AlliVsServerCallbackEvent.class);
        testAddRegister(CrossForwardRequestCallback.class);
        testAddRegister(CrossKingdomWarCallbackEvent.class);
        testAddRegister(STWarCallbackEvent.class);
        testAddRegister(CLCallbackEvent.class);
        testAddRegister(LWCallbackEvent.class);
        testAddRegister(CrossMineCallbackEvent.class);
        testAddRegister(EWCallbackEvent.class);
        testAddRegister(BCCallbackEvent.class);
        testAddRegister(SuperCarnivalWarCallbackEvent.class);
    }

    private static void testAddHandler(String basePackage) throws Exception {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(true);
        scanner.addIncludeFilter(new RegexPatternTypeFilter(Pattern.compile(".*Handler")));
        Set<String> springClassNames = new TreeSet<>();
        for (BeanDefinition bd : scanner.findCandidateComponents(basePackage)) {
            String className = bd.getBeanClassName();
            springClassNames.add(className);
        }
        
        Reflections reflections = new Reflections(basePackage);
        Set<String> reflectClassNames = new TreeSet<>();
        //System.out.println(reflections.getConfiguration().getScanners());        
        for (Class<? extends Object> handlerClass : reflections.getTypesAnnotatedWith(RPCAnnotation.class)) {
            if (GameUtility.isSpringComponent(handlerClass)) {
                if (handlerClass.getSimpleName().matches(".*Handler")) {
                    reflectClassNames.add(handlerClass.getName());
                }
            }
        }

        if (!compareSet(springClassNames, reflectClassNames)) {
            System.out.println("testAddHandler " + basePackage + " 扫描代码逻辑错误!");
            System.exit(0);
        } else {
            System.out.println("addAddHandler " + basePackage + " 扫描结果相同!");
        }
    }

    private static void testAddMessage() throws Exception {
        System.out.println(new Date());
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(true);
        scanner.addIncludeFilter(new AssignableTypeFilter(RequestMessage.class));
        scanner.addIncludeFilter(new AssignableTypeFilter(ResponseMessage.class));
        Set<BeanDefinition> beans = scanner.findCandidateComponents("com.camelgames.doomsdayserver");
        Set<String> springClassNames = new TreeSet<>();
        for (BeanDefinition beanDef : beans) {
            String className = beanDef.getBeanClassName();
            Class clazz = Class.forName(className, true, Thread.currentThread().getContextClassLoader());
            MessageAction methodAction = (MessageAction) clazz.getAnnotation(MessageAction.class);
            if (methodAction != null) {
                if (RequestMessage.class.isAssignableFrom(clazz)) {
                    springClassNames.add(methodAction.action().toString() + "_request_" + className);
                }
                if (ResponseMessage.class.isAssignableFrom(clazz)) {
                    springClassNames.add(methodAction.action().toString() + "_response_" + className);
                }
            }
        }

        Set<String> reflectClassNames = new TreeSet<>();
        Reflections reflections = new Reflections("com.camelgames.doomsdayserver");
        for (Class<? extends RequestMessage> requestMessageClass : reflections.getSubTypesOf(RequestMessage.class)) {
            if (GameUtility.isSpringComponent(requestMessageClass) && GameUtility.isInPackage(requestMessageClass.getName(), "com.camelgames.doomsdayserver")) {
                MessageAction methodAction = (MessageAction) requestMessageClass.getAnnotation(MessageAction.class);
                if (methodAction != null) {
                    reflectClassNames.add(methodAction.action().toString() + "_request_" + requestMessageClass.getName());
                }
            }
        }

        for (Class<? extends ResponseMessage> responseMessageClass : reflections.getSubTypesOf(ResponseMessage.class)) {
            if (GameUtility.isSpringComponent(responseMessageClass)
                    && GameUtility.isInPackage(responseMessageClass.getName(), "com.camelgames.doomsdayserver")) {
                MessageAction methodAction = (MessageAction) responseMessageClass.getAnnotation(MessageAction.class);
                if (methodAction != null) {
                    reflectClassNames.add(methodAction.action().toString() + "_response_" + responseMessageClass.getName());
                }
            }
        }
        if (!compareSet(springClassNames, reflectClassNames)) {
            System.out.println("addMessage  扫描代码逻辑错误!");
            System.exit(0);
        } else {
            System.out.println("addMessage  扫描结果相同!");
        }
    }
    
    public static ArrayList<Class> getClasses(String pckgname) throws Exception {
        ArrayList<Class> classes = new ArrayList<Class>();
        Reflections reflections = new Reflections(pckgname);

        for (Class<? extends MessageBase> messageClass : reflections.getSubTypesOf(MessageBase.class)) {
            if (GameUtility.isSpringComponent(messageClass) && GameUtility.isInPackage(messageClass.getName(), pckgname)) {
                MessageAction methodAction = (MessageAction) messageClass.getAnnotation(MessageAction.class);
                if ((methodAction == null || !methodAction.internal())) {
                    classes.add(messageClass);
                }
            }
        }
        return classes;
    }

    private static void testGetClasses(String packageName) throws Exception {
        Set<String> springClassNames = new TreeSet<>();
        for (Class c : GameUtility.getClasses(packageName, false)) {
            springClassNames.add(c.getName());
        }
        Set<String> reflectClassNames = new TreeSet<>();
        for (Class c : getClasses(packageName)) {
            reflectClassNames.add(c.getName());
        }

        if (!compareSet(springClassNames, reflectClassNames)) {
            System.out.println("getClasses" + packageName + " 扫描代码逻辑错误!");
            System.exit(0);
        } else {
            System.out.println("getClasses" + packageName + " 扫描结果相同!");
        }

    }

    public static void main(String[] args) throws Exception {
        //testSpringScanner();
        //testReflectionScanner();

        testMailManager();
        testTcpRPCResponseHandler();
        testAddHandler("com.camelgames.doomsdayserver.rpc.impl");
        testAddMessage();

        testGetClasses("com.camelgames.doomsdayserver");
        testGetClasses("com.camelgames.doomsdayserver.messagepack.messages.rpc");
        testGetClasses("com.camelgames.messages.view");

    }

}
