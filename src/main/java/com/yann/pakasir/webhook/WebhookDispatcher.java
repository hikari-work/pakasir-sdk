package com.yann.pakasir.webhook;

import com.yann.pakasir.model.WebhookPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.lang.NonNull;

import jakarta.annotation.PostConstruct;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class WebhookDispatcher implements ApplicationContextAware {

    private static final Logger log = LoggerFactory.getLogger(WebhookDispatcher.class);

    private ApplicationContext applicationContext;
    private final List<ListenerMethod> listenerMethods = new ArrayList<>();

    @PostConstruct
    public void discoverListeners() {
        Map<String, Object> beans = applicationContext.getBeansOfType(Object.class);
        for (Map.Entry<String, Object> entry : beans.entrySet()) {
            Object bean = entry.getValue();
            Class<?> beanClass = bean.getClass();
            // handle CGLIB proxies
            if (beanClass.getName().contains("$$")) {
                beanClass = beanClass.getSuperclass();
            }
            for (Method method : beanClass.getMethods()) {
                if (method.isAnnotationPresent(PakasirWebhookListener.class)) {
                    Class<?>[] params = method.getParameterTypes();
                    if (params.length == 1 && params[0].isAssignableFrom(WebhookPayload.class)) {
                        listenerMethods.add(new ListenerMethod(bean, method));
                        log.info("Registered Pakasir webhook listener: {}.{}",
                                beanClass.getSimpleName(), method.getName());
                    } else {
                        log.warn("Method {}.{} is annotated with @PakasirWebhookListener but does not accept WebhookPayload — skipping",
                                beanClass.getSimpleName(), method.getName());
                    }
                }
            }
        }
        if (listenerMethods.isEmpty()) {
            log.info("No @PakasirWebhookListener methods found. Webhooks will be received but not dispatched.");
        }
    }

    public void dispatch(WebhookPayload payload) {
        for (ListenerMethod listener : listenerMethods) {
            try {
                listener.invoke(payload);
            } catch (Exception e) {
                log.error("Error invoking webhook listener {}.{}",
                        listener.bean().getClass().getSimpleName(),
                        listener.method().getName(), e);
            }
        }
    }

    @Override
    public void setApplicationContext(@NonNull ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    private record ListenerMethod(Object bean, Method method) {
        void invoke(WebhookPayload payload) throws Exception {
            method.invoke(bean, payload);
        }
    }
}
