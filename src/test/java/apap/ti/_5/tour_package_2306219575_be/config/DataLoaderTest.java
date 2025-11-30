package apap.ti._5.tour_package_2306219575_be.config;

import apap.ti._5.tour_package_2306219575_be.model.Activity;
import apap.ti._5.tour_package_2306219575_be.model.EndUser;
import apap.ti._5.tour_package_2306219575_be.repository.ActivityDb;
import apap.ti._5.tour_package_2306219575_be.repository.UserDb;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.CommandLineRunner;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("DataLoader Tests")
class DataLoaderTest {

    private DataLoader dataLoader;

    @Mock
    private ActivityDb activityDb;

    @Mock
    private UserDb userDb;

    @Mock
    private RestTemplate restTemplate;

    @BeforeEach
    void setUp() {
        dataLoader = new DataLoader();
    }

    @Nested
    @DisplayName("initDatabase CommandLineRunner Tests")
    class InitDatabaseTests {

        @Test
        @DisplayName("Should create CommandLineRunner bean")
        void initDatabase_ShouldReturnCommandLineRunner() {
            CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);

            assertNotNull(runner);
        }

        @Test
        @DisplayName("Should skip data generation when database already has data")
        void initDatabase_ShouldSkipWhenDataExists() throws Exception {
            when(activityDb.count()).thenReturn(10L);

            CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);
            runner.run();

            verify(activityDb).count();
            verify(activityDb, never()).saveAll(any());
            verify(userDb, never()).findAll();
        }

        @Test
        @DisplayName("Should skip data generation when no users exist")
        void initDatabase_ShouldSkipWhenNoUsersExist() throws Exception {
            when(activityDb.count()).thenReturn(0L);
            when(userDb.findAll()).thenReturn(Collections.emptyList());

            CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);
            runner.run();

            verify(activityDb).count();
            verify(userDb).findAll();
            verify(activityDb, never()).saveAll(any());
        }

        @Test
        @DisplayName("Should skip data generation when province/regency fetch fails")
        void initDatabase_ShouldSkipWhenApiFails() throws Exception {
            when(activityDb.count()).thenReturn(0L);
            
            EndUser mockUser = new EndUser();

            mockUser.setId(new UUID(0L, 1L));
            mockUser.setUsername("testuser");
            when(userDb.findAll()).thenReturn(List.of(mockUser));
            
            // Inject mock RestTemplate that throws exception
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            when(mockRestTemplate.getForObject(anyString(), eq(String.class)))
                    .thenThrow(new RestClientException("API Error"));
            ReflectionTestUtils.setField(dataLoader, "restTemplate", mockRestTemplate);

            CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);
            runner.run();

            verify(activityDb).count();
            verify(userDb).findAll();
            verify(activityDb, never()).saveAll(any());
        }

        @Test
        @DisplayName("Should generate 20 activities when conditions are met")
        void initDatabase_ShouldGenerate20Activities() throws Exception {
            when(activityDb.count()).thenReturn(0L);
            
            EndUser mockUser = new EndUser();
            mockUser.setId(new UUID(0L, 1L));
            mockUser.setUsername("testuser");
            when(userDb.findAll()).thenReturn(List.of(mockUser));
            
            // Setup mock RestTemplate with valid responses
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            
            // Mock provinces response
            String provincesJson = "{\"data\":[{\"code\":\"11\",\"name\":\"Aceh\"},{\"code\":\"12\",\"name\":\"Sumatera Utara\"}]}";
            when(mockRestTemplate.getForObject(eq("https://wilayah.id/api/provinces.json"), eq(String.class)))
                    .thenReturn(provincesJson);
            
            // Mock regencies response
            String regenciesJson = "{\"data\":[{\"code\":\"1101\",\"name\":\"Kab. Aceh Selatan\"},{\"code\":\"1102\",\"name\":\"Kab. Aceh Tenggara\"}]}";
            when(mockRestTemplate.getForObject(matches("https://wilayah.id/api/regencies/.*\\.json"), eq(String.class)))
                    .thenReturn(regenciesJson);
            
            ReflectionTestUtils.setField(dataLoader, "restTemplate", mockRestTemplate);

            CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);
            runner.run();

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<Activity>> captor = ArgumentCaptor.forClass(List.class);
            verify(activityDb).saveAll(captor.capture());
            
            List<Activity> savedActivities = captor.getValue();
            assertEquals(20, savedActivities.size());
        }

        @Test
        @DisplayName("Should generate activities with correct ID format")
        void initDatabase_ShouldGenerateCorrectIdFormat() throws Exception {
            when(activityDb.count()).thenReturn(0L);
            
            EndUser mockUser = new EndUser();
            mockUser.setId(new UUID(0L, 1L));
            mockUser.setUsername("testuser");
            when(userDb.findAll()).thenReturn(List.of(mockUser));
            
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            String provincesJson = "{\"data\":[{\"code\":\"11\",\"name\":\"Aceh\"}]}";
            when(mockRestTemplate.getForObject(eq("https://wilayah.id/api/provinces.json"), eq(String.class)))
                    .thenReturn(provincesJson);
            
            String regenciesJson = "{\"data\":[{\"code\":\"1101\",\"name\":\"Kab. Aceh\"}]}";
            when(mockRestTemplate.getForObject(matches("https://wilayah.id/api/regencies/.*\\.json"), eq(String.class)))
                    .thenReturn(regenciesJson);
            
            ReflectionTestUtils.setField(dataLoader, "restTemplate", mockRestTemplate);

            CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);
            runner.run();

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<Activity>> captor = ArgumentCaptor.forClass(List.class);
            verify(activityDb).saveAll(captor.capture());
            
            List<Activity> savedActivities = captor.getValue();
            
            // Check ID format: FLT-001, FLT-002, etc.
            assertTrue(savedActivities.get(0).getId().matches("FLT-\\d{3}"));
            assertEquals("FLT-001", savedActivities.get(0).getId());
            assertEquals("FLT-020", savedActivities.get(19).getId());
        }

        @Test
        @DisplayName("Should generate activities with different types")
        void initDatabase_ShouldGenerateDifferentActivityTypes() throws Exception {
            when(activityDb.count()).thenReturn(0L);
            
            EndUser mockUser = new EndUser();
            mockUser.setId(new UUID(0L, 1L));
            mockUser.setUsername("testuser");
            when(userDb.findAll()).thenReturn(List.of(mockUser));
            
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            String provincesJson = "{\"data\":[{\"code\":\"11\",\"name\":\"Aceh\"}]}";
            when(mockRestTemplate.getForObject(eq("https://wilayah.id/api/provinces.json"), eq(String.class)))
                    .thenReturn(provincesJson);
            
            String regenciesJson = "{\"data\":[{\"code\":\"1101\",\"name\":\"Kab. Aceh\"}]}";
            when(mockRestTemplate.getForObject(matches("https://wilayah.id/api/regencies/.*\\.json"), eq(String.class)))
                    .thenReturn(regenciesJson);
            
            ReflectionTestUtils.setField(dataLoader, "restTemplate", mockRestTemplate);

            CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);
            runner.run();

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<Activity>> captor = ArgumentCaptor.forClass(List.class);
            verify(activityDb).saveAll(captor.capture());
            
            List<Activity> savedActivities = captor.getValue();
            
            // Should have 3 types: Flight, Accommodation, Vehicle Rental (cycling through 20 items)
            long flightCount = savedActivities.stream()
                    .filter(a -> "Flight".equals(a.getActivityType())).count();
            long accommodationCount = savedActivities.stream()
                    .filter(a -> "Accommodation".equals(a.getActivityType())).count();
            long vehicleCount = savedActivities.stream()
                    .filter(a -> "Vehicle Rental".equals(a.getActivityType())).count();
            
            // 20 items cycling through 3 types: 7, 7, 6 or similar distribution
            assertTrue(flightCount >= 6 && flightCount <= 7);
            assertTrue(accommodationCount >= 6 && accommodationCount <= 7);
            assertTrue(vehicleCount >= 6 && vehicleCount <= 7);
        }

        // @Test
        // @DisplayName("Should set createdBy to first user ID")
        // void initDatabase_ShouldSetCreatedByToFirstUserId() throws Exception {
        //     when(activityDb.count()).thenReturn(0L);
            
        //     EndUser mockUser = new EndUser();
        //     mockUser.setId(new UUID(0L, 1L));
        //     mockUser.setUsername("creator");
        //     when(userDb.findAll()).thenReturn(List.of(mockUser));
            
        //     RestTemplate mockRestTemplate = mock(RestTemplate.class);
        //     String provincesJson = "{\"data\":[{\"code\":\"11\",\"name\":\"Aceh\"}]}";
        //     when(mockRestTemplate.getForObject(eq("https://wilayah.id/api/provinces.json"), eq(String.class)))
        //             .thenReturn(provincesJson);
            
        //     String regenciesJson = "{\"data\":[{\"code\":\"1101\",\"name\":\"Kab. Aceh\"}]}";
        //     when(mockRestTemplate.getForObject(matches("https://wilayah.id/api/regencies/.*\\.json"), eq(String.class)))
        //             .thenReturn(regenciesJson);
            
        //     ReflectionTestUtils.setField(dataLoader, "restTemplate", mockRestTemplate);

        //     CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);
        //     runner.run();

        //     @SuppressWarnings("unchecked")
        //     ArgumentCaptor<List<Activity>> captor = ArgumentCaptor.forClass(List.class);
        //     verify(activityDb).saveAll(captor.capture());
            
        //     List<Activity> savedActivities = captor.getValue();
        //     savedActivities.forEach(activity -> 
        //         assertEquals("creator-user-id", activity.getCreatedBy())
        //     );
        // }

        @Test
        @DisplayName("Should generate activities with valid date range")
        void initDatabase_ShouldGenerateValidDateRange() throws Exception {
            when(activityDb.count()).thenReturn(0L);
            
            EndUser mockUser = new EndUser();
            mockUser.setId(new UUID(0L, 1L));
            mockUser.setUsername("testuser");
            when(userDb.findAll()).thenReturn(List.of(mockUser));
            
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            String provincesJson = "{\"data\":[{\"code\":\"11\",\"name\":\"Aceh\"}]}";
            when(mockRestTemplate.getForObject(eq("https://wilayah.id/api/provinces.json"), eq(String.class)))
                    .thenReturn(provincesJson);
            
            String regenciesJson = "{\"data\":[{\"code\":\"1101\",\"name\":\"Kab. Aceh\"}]}";
            when(mockRestTemplate.getForObject(matches("https://wilayah.id/api/regencies/.*\\.json"), eq(String.class)))
                    .thenReturn(regenciesJson);
            
            ReflectionTestUtils.setField(dataLoader, "restTemplate", mockRestTemplate);

            CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);
            runner.run();

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<Activity>> captor = ArgumentCaptor.forClass(List.class);
            verify(activityDb).saveAll(captor.capture());
            
            List<Activity> savedActivities = captor.getValue();
            savedActivities.forEach(activity -> {
                assertNotNull(activity.getStartDate());
                assertNotNull(activity.getEndDate());
                // endDate should be after startDate
                assertTrue(activity.getEndDate().isAfter(activity.getStartDate()));
                // Seconds and nanoseconds should be 0
                assertEquals(0, activity.getStartDate().getSecond());
                assertEquals(0, activity.getStartDate().getNano());
                assertEquals(0, activity.getEndDate().getSecond());
                assertEquals(0, activity.getEndDate().getNano());
            });
        }

        @Test
        @DisplayName("Should generate activities with valid capacity and price")
        void initDatabase_ShouldGenerateValidCapacityAndPrice() throws Exception {
            when(activityDb.count()).thenReturn(0L);
            
            EndUser mockUser = new EndUser();
            mockUser.setId(new UUID(0L, 1L));
            mockUser.setUsername("testuser");
            when(userDb.findAll()).thenReturn(List.of(mockUser));
            
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            String provincesJson = "{\"data\":[{\"code\":\"11\",\"name\":\"Aceh\"}]}";
            when(mockRestTemplate.getForObject(eq("https://wilayah.id/api/provinces.json"), eq(String.class)))
                    .thenReturn(provincesJson);
            
            String regenciesJson = "{\"data\":[{\"code\":\"1101\",\"name\":\"Kab. Aceh\"}]}";
            when(mockRestTemplate.getForObject(matches("https://wilayah.id/api/regencies/.*\\.json"), eq(String.class)))
                    .thenReturn(regenciesJson);
            
            ReflectionTestUtils.setField(dataLoader, "restTemplate", mockRestTemplate);

            CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);
            runner.run();

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<Activity>> captor = ArgumentCaptor.forClass(List.class);
            verify(activityDb).saveAll(captor.capture());
            
            List<Activity> savedActivities = captor.getValue();
            savedActivities.forEach(activity -> {
                // Capacity: 10-200
                assertTrue(activity.getCapacity() >= 10 && activity.getCapacity() <= 200);
                // Price: 100000-10000000
                assertTrue(activity.getPrice() >= 100000L && activity.getPrice() <= 10000000L);
            });
        }

        @Test
        @DisplayName("Should set same start and end location for Accommodation")
        void initDatabase_ShouldSetSameLocationForAccommodation() throws Exception {
            when(activityDb.count()).thenReturn(0L);
            
            EndUser mockUser = new EndUser();
            mockUser.setId(new UUID(0L, 1L));
            mockUser.setUsername("testuser");
            when(userDb.findAll()).thenReturn(List.of(mockUser));
            
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            String provincesJson = "{\"data\":[{\"code\":\"11\",\"name\":\"Aceh\"}]}";
            when(mockRestTemplate.getForObject(eq("https://wilayah.id/api/provinces.json"), eq(String.class)))
                    .thenReturn(provincesJson);
            
            String regenciesJson = "{\"data\":[{\"code\":\"1101\",\"name\":\"Kab. Aceh\"}]}";
            when(mockRestTemplate.getForObject(matches("https://wilayah.id/api/regencies/.*\\.json"), eq(String.class)))
                    .thenReturn(regenciesJson);
            
            ReflectionTestUtils.setField(dataLoader, "restTemplate", mockRestTemplate);

            CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);
            runner.run();

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<Activity>> captor = ArgumentCaptor.forClass(List.class);
            verify(activityDb).saveAll(captor.capture());
            
            List<Activity> savedActivities = captor.getValue();
            savedActivities.stream()
                    .filter(a -> "Accommodation".equals(a.getActivityType()))
                    .forEach(activity -> 
                        assertEquals(activity.getStartLocation(), activity.getEndLocation())
                    );
        }

        @Test
        @DisplayName("Should generate activities with non-null required fields")
        void initDatabase_ShouldGenerateActivitiesWithRequiredFields() throws Exception {
            when(activityDb.count()).thenReturn(0L);
            
            EndUser mockUser = new EndUser();
            mockUser.setId(new UUID(0L, 1L));
            mockUser.setUsername("testuser");
            when(userDb.findAll()).thenReturn(List.of(mockUser));
            
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            String provincesJson = "{\"data\":[{\"code\":\"11\",\"name\":\"Aceh\"}]}";
            when(mockRestTemplate.getForObject(eq("https://wilayah.id/api/provinces.json"), eq(String.class)))
                    .thenReturn(provincesJson);
            
            String regenciesJson = "{\"data\":[{\"code\":\"1101\",\"name\":\"Kab. Aceh\"}]}";
            when(mockRestTemplate.getForObject(matches("https://wilayah.id/api/regencies/.*\\.json"), eq(String.class)))
                    .thenReturn(regenciesJson);
            
            ReflectionTestUtils.setField(dataLoader, "restTemplate", mockRestTemplate);

            CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);
            runner.run();

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<Activity>> captor = ArgumentCaptor.forClass(List.class);
            verify(activityDb).saveAll(captor.capture());
            
            List<Activity> savedActivities = captor.getValue();
            savedActivities.forEach(activity -> {
                assertNotNull(activity.getId());
                assertNotNull(activity.getActivityName());
                assertNotNull(activity.getActivityItem());
                assertNotNull(activity.getActivityType());
                assertNotNull(activity.getStartLocation());
                assertNotNull(activity.getEndLocation());
                assertNotNull(activity.getCreatedBy());
            });
        }
    }

    @Nested
    @DisplayName("Activity Name Generation Tests")
    class ActivityNameGenerationTests {

        @Test
        @DisplayName("Should generate Flight activity name with company and aircraft")
        void shouldGenerateFlightActivityName() throws Exception {
            when(activityDb.count()).thenReturn(0L);
            
            EndUser mockUser = new EndUser();
            mockUser.setId(new UUID(0L, 1L));
            mockUser.setUsername("testuser");
            when(userDb.findAll()).thenReturn(List.of(mockUser));
            
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            String provincesJson = "{\"data\":[{\"code\":\"11\",\"name\":\"Aceh\"}]}";
            when(mockRestTemplate.getForObject(eq("https://wilayah.id/api/provinces.json"), eq(String.class)))
                    .thenReturn(provincesJson);
            
            String regenciesJson = "{\"data\":[{\"code\":\"1101\",\"name\":\"Kab. Aceh\"}]}";
            when(mockRestTemplate.getForObject(matches("https://wilayah.id/api/regencies/.*\\.json"), eq(String.class)))
                    .thenReturn(regenciesJson);
            
            ReflectionTestUtils.setField(dataLoader, "restTemplate", mockRestTemplate);

            CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);
            runner.run();

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<Activity>> captor = ArgumentCaptor.forClass(List.class);
            verify(activityDb).saveAll(captor.capture());
            
            List<Activity> savedActivities = captor.getValue();
            savedActivities.stream()
                    .filter(a -> "Flight".equals(a.getActivityType()))
                    .forEach(activity -> {
                        assertNotNull(activity.getActivityName());
                        assertTrue(activity.getActivityName().contains(" - "));
                    });
        }

        @Test
        @DisplayName("Should generate Accommodation activity name with Hotel suffix")
        void shouldGenerateAccommodationActivityName() throws Exception {
            when(activityDb.count()).thenReturn(0L);
            
            EndUser mockUser = new EndUser();
            mockUser.setId(new UUID(0L, 1L));
            mockUser.setUsername("testuser");
            when(userDb.findAll()).thenReturn(List.of(mockUser));
            
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            String provincesJson = "{\"data\":[{\"code\":\"11\",\"name\":\"Aceh\"}]}";
            when(mockRestTemplate.getForObject(eq("https://wilayah.id/api/provinces.json"), eq(String.class)))
                    .thenReturn(provincesJson);
            
            String regenciesJson = "{\"data\":[{\"code\":\"1101\",\"name\":\"Kab. Aceh\"}]}";
            when(mockRestTemplate.getForObject(matches("https://wilayah.id/api/regencies/.*\\.json"), eq(String.class)))
                    .thenReturn(regenciesJson);
            
            ReflectionTestUtils.setField(dataLoader, "restTemplate", mockRestTemplate);

            CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);
            runner.run();

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<Activity>> captor = ArgumentCaptor.forClass(List.class);
            verify(activityDb).saveAll(captor.capture());
            
            List<Activity> savedActivities = captor.getValue();
            savedActivities.stream()
                    .filter(a -> "Accommodation".equals(a.getActivityType()))
                    .forEach(activity -> {
                        assertNotNull(activity.getActivityName());
                        assertTrue(activity.getActivityName().endsWith(" Hotel"));
                    });
        }

        @Test
        @DisplayName("Should generate Vehicle Rental activity name with Car Rental suffix")
        void shouldGenerateVehicleRentalActivityName() throws Exception {
            when(activityDb.count()).thenReturn(0L);
            
            EndUser mockUser = new EndUser();
            mockUser.setId(new UUID(0L, 1L));
            mockUser.setUsername("testuser");
            when(userDb.findAll()).thenReturn(List.of(mockUser));
            
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            String provincesJson = "{\"data\":[{\"code\":\"11\",\"name\":\"Aceh\"}]}";
            when(mockRestTemplate.getForObject(eq("https://wilayah.id/api/provinces.json"), eq(String.class)))
                    .thenReturn(provincesJson);
            
            String regenciesJson = "{\"data\":[{\"code\":\"1101\",\"name\":\"Kab. Aceh\"}]}";
            when(mockRestTemplate.getForObject(matches("https://wilayah.id/api/regencies/.*\\.json"), eq(String.class)))
                    .thenReturn(regenciesJson);
            
            ReflectionTestUtils.setField(dataLoader, "restTemplate", mockRestTemplate);

            CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);
            runner.run();

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<Activity>> captor = ArgumentCaptor.forClass(List.class);
            verify(activityDb).saveAll(captor.capture());
            
            List<Activity> savedActivities = captor.getValue();
            savedActivities.stream()
                    .filter(a -> "Vehicle Rental".equals(a.getActivityType()))
                    .forEach(activity -> {
                        assertNotNull(activity.getActivityName());
                        assertTrue(activity.getActivityName().endsWith(" Car Rental"));
                    });
        }
    }

    @Nested
    @DisplayName("Activity Item Generation Tests")
    class ActivityItemGenerationTests {

        @Test
        @DisplayName("Should generate Flight activity item with Tiket prefix")
        void shouldGenerateFlightActivityItem() throws Exception {
            when(activityDb.count()).thenReturn(0L);
            
            EndUser mockUser = new EndUser();
            mockUser.setId(new UUID(0L, 1L));
            mockUser.setUsername("testuser");
            when(userDb.findAll()).thenReturn(List.of(mockUser));
            
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            String provincesJson = "{\"data\":[{\"code\":\"11\",\"name\":\"Aceh\"}]}";
            when(mockRestTemplate.getForObject(eq("https://wilayah.id/api/provinces.json"), eq(String.class)))
                    .thenReturn(provincesJson);
            
            String regenciesJson = "{\"data\":[{\"code\":\"1101\",\"name\":\"Kab. Aceh\"}]}";
            when(mockRestTemplate.getForObject(matches("https://wilayah.id/api/regencies/.*\\.json"), eq(String.class)))
                    .thenReturn(regenciesJson);
            
            ReflectionTestUtils.setField(dataLoader, "restTemplate", mockRestTemplate);

            CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);
            runner.run();

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<Activity>> captor = ArgumentCaptor.forClass(List.class);
            verify(activityDb).saveAll(captor.capture());
            
            List<Activity> savedActivities = captor.getValue();
            savedActivities.stream()
                    .filter(a -> "Flight".equals(a.getActivityType()))
                    .forEach(activity -> {
                        assertNotNull(activity.getActivityItem());
                        assertTrue(activity.getActivityItem().startsWith("Tiket "));
                    });
        }

        @Test
        @DisplayName("Should generate Accommodation activity item with Star Hotel suffix")
        void shouldGenerateAccommodationActivityItem() throws Exception {
            when(activityDb.count()).thenReturn(0L);
            
            EndUser mockUser = new EndUser();
            mockUser.setId(new UUID(0L, 1L));
            mockUser.setUsername("testuser");
            when(userDb.findAll()).thenReturn(List.of(mockUser));
            
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            String provincesJson = "{\"data\":[{\"code\":\"11\",\"name\":\"Aceh\"}]}";
            when(mockRestTemplate.getForObject(eq("https://wilayah.id/api/provinces.json"), eq(String.class)))
                    .thenReturn(provincesJson);
            
            String regenciesJson = "{\"data\":[{\"code\":\"1101\",\"name\":\"Kab. Aceh\"}]}";
            when(mockRestTemplate.getForObject(matches("https://wilayah.id/api/regencies/.*\\.json"), eq(String.class)))
                    .thenReturn(regenciesJson);
            
            ReflectionTestUtils.setField(dataLoader, "restTemplate", mockRestTemplate);

            CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);
            runner.run();

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<Activity>> captor = ArgumentCaptor.forClass(List.class);
            verify(activityDb).saveAll(captor.capture());
            
            List<Activity> savedActivities = captor.getValue();
            savedActivities.stream()
                    .filter(a -> "Accommodation".equals(a.getActivityType()))
                    .forEach(activity -> {
                        assertNotNull(activity.getActivityItem());
                        assertTrue(activity.getActivityItem().contains("Star Hotel"));
                    });
        }
    }

    @Nested
    @DisplayName("Location Generation Tests")
    class LocationGenerationTests {

        @Test
        @DisplayName("Should generate location with province name in parentheses")
        void shouldGenerateLocationWithProvinceName() throws Exception {
            when(activityDb.count()).thenReturn(0L);
            
            EndUser mockUser = new EndUser();
            mockUser.setId(new UUID(0L, 1L));
            mockUser.setUsername("testuser");
            when(userDb.findAll()).thenReturn(List.of(mockUser));
            
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            String provincesJson = "{\"data\":[{\"code\":\"11\",\"name\":\"Aceh\"}]}";
            when(mockRestTemplate.getForObject(eq("https://wilayah.id/api/provinces.json"), eq(String.class)))
                    .thenReturn(provincesJson);
            
            String regenciesJson = "{\"data\":[{\"code\":\"1101\",\"name\":\"Banda Aceh\"}]}";
            when(mockRestTemplate.getForObject(matches("https://wilayah.id/api/regencies/.*\\.json"), eq(String.class)))
                    .thenReturn(regenciesJson);
            
            ReflectionTestUtils.setField(dataLoader, "restTemplate", mockRestTemplate);

            CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);
            runner.run();

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<Activity>> captor = ArgumentCaptor.forClass(List.class);
            verify(activityDb).saveAll(captor.capture());
            
            List<Activity> savedActivities = captor.getValue();
            savedActivities.forEach(activity -> {
                // Location format: "Regency (Province)"
                assertTrue(activity.getStartLocation().contains("("));
                assertTrue(activity.getStartLocation().contains(")"));
            });
        }
    }

    @Nested
    @DisplayName("API Error Handling Tests")
    class ApiErrorHandlingTests {

        @Test
        @DisplayName("Should handle exception when fetching provinces")
        void shouldHandleExceptionWhenFetchingProvinces() throws Exception {
            when(activityDb.count()).thenReturn(0L);
            
            EndUser mockUser = new EndUser();
            mockUser.setId(new UUID(0L, 1L));
            mockUser.setUsername("testuser");
            when(userDb.findAll()).thenReturn(List.of(mockUser));
            
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            when(mockRestTemplate.getForObject(anyString(), eq(String.class)))
                    .thenThrow(new RestClientException("Network error"));
            
            ReflectionTestUtils.setField(dataLoader, "restTemplate", mockRestTemplate);

            CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);
            
            // Should not throw exception
            assertDoesNotThrow(() -> runner.run());
            
            // Should not save any activities
            verify(activityDb, never()).saveAll(any());
        }

        @Test
        @DisplayName("Should handle malformed JSON response")
        void shouldHandleMalformedJsonResponse() throws Exception {
            when(activityDb.count()).thenReturn(0L);
            
            EndUser mockUser = new EndUser();
            mockUser.setId(new UUID(0L, 1L));
            mockUser.setUsername("testuser");
            when(userDb.findAll()).thenReturn(List.of(mockUser));
            
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            when(mockRestTemplate.getForObject(anyString(), eq(String.class)))
                    .thenReturn("invalid json");
            
            ReflectionTestUtils.setField(dataLoader, "restTemplate", mockRestTemplate);

            CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);
            
            // Should not throw exception
            assertDoesNotThrow(() -> runner.run());
            
            // Should not save any activities due to parsing error
            verify(activityDb, never()).saveAll(any());
        }

        @Test
        @DisplayName("Should handle null response from API")
        void shouldHandleNullResponse() throws Exception {
            when(activityDb.count()).thenReturn(0L);
            
            EndUser mockUser = new EndUser();
            mockUser.setId(new UUID(0L, 1L));
            mockUser.setUsername("testuser");
            when(userDb.findAll()).thenReturn(List.of(mockUser));
            
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            when(mockRestTemplate.getForObject(anyString(), eq(String.class)))
                    .thenReturn(null);
            
            ReflectionTestUtils.setField(dataLoader, "restTemplate", mockRestTemplate);

            CommandLineRunner runner = dataLoader.initDatabase(activityDb, userDb);
            
            // Should not throw exception
            assertDoesNotThrow(() -> runner.run());
        }
    }

    @Nested
    @DisplayName("ObjectMapper Tests")
    class ObjectMapperTests {

        @Test
        @DisplayName("DataLoader should have ObjectMapper field")
        void shouldHaveObjectMapperField() {
            ObjectMapper objectMapper = (ObjectMapper) ReflectionTestUtils.getField(dataLoader, "objectMapper");
            assertNotNull(objectMapper);
        }

        @Test
        @DisplayName("DataLoader should have RestTemplate field")
        void shouldHaveRestTemplateField() {
            RestTemplate restTemplate = (RestTemplate) ReflectionTestUtils.getField(dataLoader, "restTemplate");
            assertNotNull(restTemplate);
        }
    }
}
