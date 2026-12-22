package com.emode.common.enums.register;

import com.emode.common.enums.converter.StringEnum;
import com.emode.common.enums.converter.StringEnumTypeHandler;
import org.apache.ibatis.type.TypeHandlerRegistry;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.util.ClassUtils;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

/**
 * @author zhonghanlu
 * @date 2025年5月16日17:47:22
 * @desc 枚举自动注册配置
 * 暂未验证 TODO
 */
//@Configuration
//public class EnumTypeAutoRegisterConfig {
//
//    private final TypeHandlerRegistry registry;
//
//    public EnumTypeAutoRegisterConfig(TypeHandlerRegistry registry) {
//        this.registry = registry;
//    }
//
//    @PostConstruct
//    public void registerEnumHandlers() {
//        try {
//            String basePackage = "com.emode.common.enums.str";
//            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
//            List<Class<?>> enumClasses = new ArrayList<>();
//
//            // 扫描包路径下所有的 .class 文件
//            Resource[] resources = resolver.getResources("classpath*:" + basePackage.replace('.', '/') + "/**/*.class");
//
//            for (Resource resource : resources) {
//                try {
//                    // 提取完整类名
//                    String resourcePath = resource.getURL().getPath();
//                    String className = ClassUtils.convertResourcePathToClassName(resourcePath);
//                    className = ClassUtils.getShortName(className); // 去掉内部类等干扰
//
//                    Class<?> clazz = Class.forName(className);
//
//                    // 判断是否是枚举 & 实现了 StringEnum 接口
//                    if (clazz.isEnum() && StringEnum.class.isAssignableFrom(clazz)) {
//                        enumClasses.add(clazz);
//                    }
//                } catch (Exception e) {
//                    // 忽略加载失败的类
//                    e.printStackTrace();
//                }
//            }
//
//            // 注册 TypeHandler
//            for (Class<?> enumClass : enumClasses) {
//                registry.register(enumClass, StringEnumTypeHandler.class);
//            }
//
//        } catch (Exception e) {
//            throw new RuntimeException("枚举 TypeHandler 自动注册失败", e);
//        }
//    }
//}
