package co.istad.restfulemployeeapi;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
@OpenAPIDefinition(security = {
        @SecurityRequirement(name = "bearerAuth"),
        @SecurityRequirement(name = "basicAuth")
})
public class RestfulEmployeeApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(RestfulEmployeeApiApplication.class, args);
    }

}
