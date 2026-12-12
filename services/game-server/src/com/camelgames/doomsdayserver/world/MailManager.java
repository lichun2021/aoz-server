package com.camelgames.doomsdayserver.world;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import org.reflections.Reflections;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.RegexPatternTypeFilter;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class MailManager {

    public static final Map<MailType, Class<? extends MailBasic>> MailTypeCo = Maps.newConcurrentMap();

    public static final Map<MailType, String> MailEntryTableNameMap = Maps.newConcurrentMap();

    public static final Set<Class<? extends MailBasic>> MailClazzCo = Sets.newConcurrentHashSet();

    private static List<String> searchClassBySpring(String packageName) {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(true);
        scanner.addIncludeFilter(new RegexPatternTypeFilter(Pattern.compile(".*")));
        Set<BeanDefinition> classList = scanner.findCandidateComponents(packageName);
        List<String> list = new ArrayList<String>();
        for (BeanDefinition bd : classList) {
            list.add(bd.getBeanClassName());
        }
        return list;
    }

    private static List<String> searchMailClassByReflections(String packageName) {
        Reflections reflections = new Reflections(packageName);
        List<String> list = new ArrayList<>();
        for (Class<? extends MailBasic> mailClass : reflections.getSubTypesOf(MailBasic.class)) {
            if (GameUtility.isSpringComponent(mailClass) && GameUtility.isInPackage(mailClass.getName(), packageName)) {
                list.add(mailClass.getName());
            }
        }
        return list;
    }


    public static void init() {
        try {
            long startTime = Time.nowLong();
            String packageName = "com.camelgames.doomsdayserver.bean";
            List<String> mailClassNames = ConstantConfig.useNewReflectLib ? searchMailClassByReflections(packageName) : searchClassBySpring(packageName);
            LoggerService.debug("MailManager loadClass useTime:{}", Time.nowLong() - startTime);
            startTime = Time.nowLong();

            for (String className : mailClassNames) {
                Class<?> beanClass = Class.forName(className);
                if (MailBasic.class.isAssignableFrom(beanClass)) {
                    Field field = beanClass.getField("ValidateTypes");
                    Class<? extends MailBasic> basicClass = (Class<? extends MailBasic>) (beanClass);
                    MailBasic obj = basicClass.newInstance();

                    List<MailType> list = (List<MailType>) field.get(null);
                    Assertion.isFalse(MailClazzCo.contains(basicClass), "newClass:%s", basicClass);
                    for (MailType mt : list) {
                        Assertion.isFalse(MailTypeCo.containsKey(mt), "mt:%s,oldClass:%s", mt, MailTypeCo.get(mt));
                        Assertion.isFalse(MailEntryTableNameMap.containsKey(mt), "mt:%s,oldTableName:%s", mt, MailEntryTableNameMap.get(mt));

                        MailTypeCo.put(mt, basicClass);
                        MailEntryTableNameMap.put(mt, obj.getEntryTableName());
                    }
                    MailClazzCo.add(basicClass);
                }
            }

            LoggerService.debug("MailManager init useTime:{},mailTypeCoSize:{},mailEntryTableNameMapSize:{},MailClazzCoSize:{}", Time.nowLong() - startTime, MailTypeCo.size(), MailEntryTableNameMap
                    .size(), MailClazzCo.size());

        } catch (Exception e) {
            e.printStackTrace();
            throw RPCExceptions.unknow();
        }
    }
}
