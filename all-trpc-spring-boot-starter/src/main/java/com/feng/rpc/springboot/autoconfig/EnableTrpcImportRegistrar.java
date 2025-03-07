package com.feng.rpc.springboot.autoconfig;


import com.feng.rpc.springboot.annotation.EnableTrpc;
import lombok.Getter;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.type.AnnotationMetadata;

import java.util.Map;

/**
 * Spring 启动时，会扫描到主启动类类，发现它被 @EnableTrpc 注解标记。
 * 由于 @EnableTrpc 注解中使用了 @Import(EnableTrpcImportRegistrar.class)，
 * Spring 会调用 EnableTrpcImportRegistrar 的 registerBeanDefinitions 方法。
 * 在调用时，Spring 会将 MyConfig 类的元数据（AnnotationMetadata）作为参数传入。
 *
 * 故在 registerBeanDefinitions 方法中，importingClassMetadata.getClassName() 返回的值是 "主启动类所在的包"。
 */
public class EnableTrpcImportRegistrar implements ImportBeanDefinitionRegistrar {

    // @Getter
    // private static final Set<String> basePackages = new HashSet<>();

    @Getter
    private static String basePackage;

    @Override
    public void registerBeanDefinitions(AnnotationMetadata importingClassMetadata, BeanDefinitionRegistry registry) {
        // 获取 @EnableTrpc 注解的属性
        Map<String, Object> attributes = importingClassMetadata
            .getAnnotationAttributes(EnableTrpc.class.getName());
        
        // 如果用户指定了 basePackage，优先使用
        String customBasePackage = (String) attributes.get("basePackage");
        if (!customBasePackage.isEmpty()) {
            basePackage = customBasePackage;
            // basePackages.add(customBasePackage);
            return;
        }

        // 否则获取注解所在类的包路径
        String className = importingClassMetadata.getClassName();
        try {
            Class<?> clazz = Class.forName(className);
            basePackage = clazz.getPackage().getName();
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("无法加载类: " + className, e);
        }
    }

}