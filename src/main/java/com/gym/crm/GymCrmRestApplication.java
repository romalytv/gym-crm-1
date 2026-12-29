package com.gym.crm;

import com.gym.crm.config.AppConfig;
import com.gym.crm.config.rest.RestWebConfig;
import com.gym.crm.rest.TransactionLoggingFilter;
import jakarta.servlet.DispatcherType;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.Wrapper;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.descriptor.web.FilterDef;
import org.apache.tomcat.util.descriptor.web.FilterMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;

public class GymCrmRestApplication {

    private static final Logger LOG = LoggerFactory.getLogger(GymCrmRestApplication.class);
    private static final String FILTER_NAME = "transactionLoggingFilter";

    public static void main(final String[] args) throws Exception {
        final var port = Integer.parseInt(System.getenv().getOrDefault("SERVER_PORT", "8080"));
        final var baseDirectory = Path.of(System.getProperty("java.io.tmpdir"), "gym-crm-tomcat");
        Files.createDirectories(baseDirectory);

        final var tomcat = new Tomcat();
        tomcat.setBaseDir(baseDirectory.toString());
        tomcat.setPort(port);
        tomcat.getConnector();

        final Context context = tomcat.addContext("", baseDirectory.toString());
        final var webApplicationContext = new AnnotationConfigWebApplicationContext();
        webApplicationContext.register(AppConfig.class, RestWebConfig.class);
        final var dispatcherServlet = new DispatcherServlet(webApplicationContext);
        final Wrapper dispatcher = Tomcat.addServlet(context, "dispatcher", dispatcherServlet);
        dispatcher.setLoadOnStartup(1);
        dispatcher.addMapping("/");

        registerTransactionLoggingFilter(context);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> stopTomcat(tomcat), "gym-crm-tomcat-shutdown"));
        tomcat.start();
        LOG.info("Gym CRM REST API listening on port {}", port);
        tomcat.getServer().await();
    }

    private static void registerTransactionLoggingFilter(final Context context) {
        final var filterDefinition = new FilterDef();
        filterDefinition.setFilterName(FILTER_NAME);
        filterDefinition.setFilterClass(TransactionLoggingFilter.class.getName());
        filterDefinition.setFilter(new TransactionLoggingFilter());
        context.addFilterDef(filterDefinition);

        final var filterMapping = new FilterMap();
        filterMapping.setFilterName(FILTER_NAME);
        filterMapping.addURLPattern("/*");
        filterMapping.setDispatcher(DispatcherType.REQUEST.name());
        context.addFilterMapBefore(filterMapping);
    }

    private static void stopTomcat(final Tomcat tomcat) {
        try {
            tomcat.stop();
            tomcat.destroy();
        } catch (final LifecycleException exception) {
            LOG.error("Failed to stop embedded Tomcat cleanly", exception);
        }
    }
}
