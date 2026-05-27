package com.example.financial.insurance.support;

import com.example.financial.insurance.auth.interfaces.dto.AuthLoginReqDto;
import com.example.financial.insurance.auth.interfaces.dto.AuthLoginRespDto;
import com.example.financial.insurance.common.ReturnMsg;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;

public abstract class AbstractMySqlContainerIT {

    protected static final MySQLContainer<?> MYSQL_CONTAINER;

    static {
        @SuppressWarnings("resource")
        MySQLContainer<?> container = new MySQLContainer<>("mysql:8.4")
            .withDatabaseName("insurance_test")
            .withUsername("test_user")
            .withPassword("test_pass");
        MYSQL_CONTAINER = container;
        MYSQL_CONTAINER.start();
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL_CONTAINER::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL_CONTAINER::getUsername);
        registry.add("spring.datasource.password", MYSQL_CONTAINER::getPassword);
        registry.add("spring.profiles.active", () -> "test");
    }

    protected HttpHeaders applicantHeaders(TestRestTemplate testRestTemplate) {
        return bearerHeaders(testRestTemplate, "applicant01", "Applicant123!");
    }

    protected HttpHeaders reviewerHeaders(TestRestTemplate testRestTemplate) {
        return bearerHeaders(testRestTemplate, "reviewer01", "Reviewer123!");
    }

    private HttpHeaders bearerHeaders(TestRestTemplate testRestTemplate, String username, String password) {
        AuthLoginReqDto reqDto = AuthLoginReqDto.builder()
                .username(username)
                .password(password)
                .build();

        ResponseEntity<ReturnMsg<AuthLoginRespDto>> response = testRestTemplate.exchange(
                "/api/v1/auth/login",
                HttpMethod.POST,
                new HttpEntity<>(reqDto),
                new ParameterizedTypeReference<>() {
                }
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(response.getBody().getData().getAccessToken());
        return headers;
    }
}