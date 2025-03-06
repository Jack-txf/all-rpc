package com.feng.rpc.boot.autoconfig;

import com.feng.rpc.boot.annotation.EnableTrpc;
import lombok.Getter;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.type.AnnotationMetadata;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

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