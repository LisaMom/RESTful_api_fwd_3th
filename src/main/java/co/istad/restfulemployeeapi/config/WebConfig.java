package co.istad.restfulemployeeapi.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

@Configuration
public class WebConfig implements WebMvcConfigurer{

    @Value("${media.client-url}")
    private String clientUrl;

    @Value("${media.location}")
    private String mediaLocation;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        String resolvedPath = Path.of(mediaLocation)
                .toAbsolutePath()
                .normalize()
                .toString();

        registry.addResourceHandler(clientUrl + "/**")
                .addResourceLocations("file:" + resolvedPath + "/");

    }
}
