package apap.ti._5.tour_package_2306219575_be.config;

import apap.ti._5.tour_package_2306219575_be.model.Activity;
import apap.ti._5.tour_package_2306219575_be.model.EndUser;
import apap.ti._5.tour_package_2306219575_be.repository.ActivityDb;
import apap.ti._5.tour_package_2306219575_be.repository.UserDb;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.javafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Configuration
public class DataLoader {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Bean
    CommandLineRunner initDatabase(ActivityDb activityDb, UserDb userDb) {
        return args -> {
            // Check if data already exists
            if (activityDb.count() > 0) {
                System.out.println("Database already has data. Skipping data generation.");
                return;
            }
            
            // Get first user as creator (Superadmin or any vendor)
            EndUser creator = userDb.findAll().stream().findFirst().orElse(null);
            if (creator == null) {
                System.out.println("No users found in database. Cannot create activities without a creator. Skipping data generation.");
                return;
            }
            System.out.println("Using user '" + creator.getUsername() + "' as creator for dummy activities.");

            // Fetch provinces and regencies data
            Map<String, List<String>> provinceRegencies = fetchProvinceRegencies();
            if (provinceRegencies.isEmpty()) {
                System.out.println("Failed to fetch province/regency data. Skipping data generation.");
                return;
            }

            Faker faker = new Faker();
            List<Activity> activities = new ArrayList<>();

            // Activity types based on the requirement
            String[] activityTypes = {"Flight", "Accommodation", "Vehicle Rental"};
            
            // Counter untuk generate ID incremental
            int activityCounter = 1;
            
            // Generate 20 dummy activities
            for (int i = 0; i < 20; i++) {
                String activityType = activityTypes[i % 3];
                
                // Generate ID dengan format FLT-001, FLT-002, dll
                String activityId = String.format("FLT-%03d", activityCounter++);
                
                // Select random province and regency
                String[] provinceCodes = provinceRegencies.keySet().toArray(new String[0]);
                String randomProvinceCode = provinceCodes[faker.random().nextInt(provinceCodes.length)];
                String randomProvinceCode2 = provinceCodes[faker.random().nextInt(provinceCodes.length)];

                
                List<String> regencies = provinceRegencies.get(randomProvinceCode);
                List<String> regencies2 = provinceRegencies.get(randomProvinceCode2);
                String randomRegency = regencies.get(faker.random().nextInt(regencies.size()));
                String randomRegency2 = regencies2.get(faker.random().nextInt(regencies2.size()));

                
                // Get province name (assuming we have it from API, but for simplicity, we'll use code)
                // Actually, we need province name too. Let's modify fetch to return Map<String, Map<String, List<String>>> or something
                // For now, let's fetch province name separately or store it
                
                // Better: create a map for province names
                Map<String, String> provinceNames = fetchProvinceNames();
                
                String provinceName = provinceNames.get(randomProvinceCode);
                String provinceName2 = provinceNames.get(randomProvinceCode2);

                String location = randomRegency + " (" + provinceName + ")";
                String location2= randomRegency2 + " (" + provinceName2 + ")";

                // Generate dates ensuring start < end
                LocalDateTime startDate = generateStartDate(faker);
                LocalDateTime endDate = generateEndDate(faker, startDate);

                if (activityType.equals("Accommodation")){
                    location2 = location;
                }
                
                Activity activity = Activity.builder()
                        .id(activityId)  // Menggunakan format FLT-001, FLT-002, dll
                        .activityName(generateActivityName(faker, activityType))
                        .activityItem(generateActivityItem(faker, activityType))
                        .capacity(faker.number().numberBetween(10, 200))
                        .price(faker.number().numberBetween(100000L, 10000000L))
                        .activityType(activityType)
                        .startDate(startDate)
                        .endDate(endDate)
                        .startLocation(location)
                        .endLocation(location2) // Assuming same location for simplicity
                        .createdBy(creator.getId())
                        .build();
                
                activities.add(activity);
            }

            // Save all activities to database
            activityDb.saveAll(activities);
            System.out.println("Generated " + activities.size() + " dummy activities with IDs: FLT-001 to FLT-" + String.format("%03d", activityCounter - 1));
        };
    }

    private Map<String, List<String>> fetchProvinceRegencies() {
        Map<String, List<String>> provinceRegencies = new HashMap<>();
        try {
            // Fetch provinces
            String provincesUrl = "https://wilayah.id/api/provinces.json";
            String provincesResponse = restTemplate.getForObject(provincesUrl, String.class);
            JsonNode provincesNode = objectMapper.readTree(provincesResponse);
            JsonNode provincesData = provincesNode.get("data");
            
            for (JsonNode province : provincesData) {
                String provinceCode = province.get("code").asText();
                // Fetch regencies for this province
                String regenciesUrl = "https://wilayah.id/api/regencies/" + provinceCode + ".json";
                String regenciesResponse = restTemplate.getForObject(regenciesUrl, String.class);
                JsonNode regenciesNode = objectMapper.readTree(regenciesResponse);
                JsonNode regenciesData = regenciesNode.get("data");
                
                List<String> regencyNames = new ArrayList<>();
                for (JsonNode regency : regenciesData) {
                    regencyNames.add(regency.get("name").asText());
                }
                provinceRegencies.put(provinceCode, regencyNames);
            }
        } catch (Exception e) {
            System.err.println("Error fetching province/regency data: " + e.getMessage());
        }
        return provinceRegencies;
    }

    private Map<String, String> fetchProvinceNames() {
        Map<String, String> provinceNames = new HashMap<>();
        try {
            String provincesUrl = "https://wilayah.id/api/provinces.json";
            String provincesResponse = restTemplate.getForObject(provincesUrl, String.class);
            JsonNode provincesNode = objectMapper.readTree(provincesResponse);
            JsonNode provincesData = provincesNode.get("data");
            
            for (JsonNode province : provincesData) {
                String code = province.get("code").asText();
                String name = province.get("name").asText();
                provinceNames.put(code, name);
            }
        } catch (Exception e) {
            System.err.println("Error fetching province names: " + e.getMessage());
        }
        return provinceNames;
    }

    private String generateActivityName(Faker faker, String activityType) {
        switch (activityType) {
            case "Flight":
                return faker.company().name() + " - " + faker.aviation().aircraft();
            case "Accommodation":
                return faker.company().name() + " Hotel";
            case "Vehicle Rental":
                return faker.company().name() + " Car Rental";
            default:
                return faker.company().name() + " Activity";
        }
    }

    private String generateActivityItem(Faker faker, String activityType) {
        switch (activityType) {
            case "Flight":
                return "Tiket " + faker.aviation().airport() + " - " + faker.aviation().airport();
            case "Accommodation":
                return faker.address().cityName() + " " + faker.number().numberBetween(1, 5) + " Star Hotel";
            case "Vehicle Rental":
                return faker.color().name() + " " + faker.commerce().productName();
            default:
                return faker.commerce().productName();
        }
    }

    private LocalDateTime generateStartDate(Faker faker) {
        LocalDateTime startDate = LocalDateTime.ofInstant(
                faker.date().past(1830, TimeUnit.DAYS).toInstant(), // Menghasilkan tanggal dalam 1 tahun terakhir
                ZoneId.systemDefault()
        );
        // Set seconds dan nanoseconds ke 0
        return startDate.withSecond(0).withNano(0);
    }

    private LocalDateTime generateEndDate(Faker faker, LocalDateTime startDate) {
    // Pastikan endDate setelah startDate, antara 1-30 hari kemudian
        int daysToAdd = faker.number().numberBetween(1, 61);
        LocalDateTime endDate = startDate.plusDays(daysToAdd);
        // Set seconds dan nanoseconds ke 0
        return endDate.withSecond(0).withNano(0);
    }
}