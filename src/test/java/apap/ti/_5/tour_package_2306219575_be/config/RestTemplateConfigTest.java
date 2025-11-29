package apap.ti._5.tour_package_2306219575_be.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RestTemplateConfig Tests")
class RestTemplateConfigTest {

    private RestTemplateConfig restTemplateConfig;

    @BeforeEach
    void setUp() {
        restTemplateConfig = new RestTemplateConfig();
    }

    @Nested
    @DisplayName("restTemplate Bean Tests")
    class RestTemplateBeanTests {

        @Test
        @DisplayName("Should create RestTemplate bean")
        void restTemplate_ShouldReturnRestTemplate() {
            RestTemplate restTemplate = restTemplateConfig.restTemplate();

            assertNotNull(restTemplate);
            assertTrue(restTemplate instanceof RestTemplate);
        }

        @Test
        @DisplayName("Should create new RestTemplate instance each time")
        void restTemplate_ShouldReturnNewInstance() {
            RestTemplate restTemplate1 = restTemplateConfig.restTemplate();
            RestTemplate restTemplate2 = restTemplateConfig.restTemplate();

            assertNotNull(restTemplate1);
            assertNotNull(restTemplate2);
            // Each call creates a new instance (not singleton by method itself)
            assertNotSame(restTemplate1, restTemplate2);
        }

        @Test
        @DisplayName("RestTemplate should have default message converters")
        void restTemplate_ShouldHaveDefaultConverters() {
            RestTemplate restTemplate = restTemplateConfig.restTemplate();

            assertNotNull(restTemplate.getMessageConverters());
            assertFalse(restTemplate.getMessageConverters().isEmpty());
        }

        @Test
        @DisplayName("RestTemplate should have default error handler")
        void restTemplate_ShouldHaveErrorHandler() {
            RestTemplate restTemplate = restTemplateConfig.restTemplate();

            assertNotNull(restTemplate.getErrorHandler());
        }

        @Test
        @DisplayName("RestTemplate should have default URI template handler")
        void restTemplate_ShouldHaveUriTemplateHandler() {
            RestTemplate restTemplate = restTemplateConfig.restTemplate();

            assertNotNull(restTemplate.getUriTemplateHandler());
        }
    }
}
