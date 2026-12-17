package com.gym.crm;

import com.gym.crm.config.AppConfig;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class GymCrmApplication {

    public static void main(final String[] args) {
        try (final var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            final var demo = context.getBean(GymCrmDemo.class);
            demo.run();
        }
    }
}
