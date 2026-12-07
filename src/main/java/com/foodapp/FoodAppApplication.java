package com.foodapp;

import com.foodapp.auth.entity.Role;
import com.foodapp.auth.entity.User;
import com.foodapp.auth.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@EnableAsync
@EnableScheduling
public class FoodAppApplication {

    private static final Logger log = LoggerFactory.getLogger(FoodAppApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(FoodAppApplication.class, args);
    }

    @Bean
    public FlywayMigrationStrategy repairAndMigrateStrategy() {
        return flyway -> {
            try (var conn = flyway.getConfiguration().getDataSource().getConnection();
                 var st = conn.createStatement();
                 var rs = st.executeQuery("SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'catalog_categories'")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    st.execute("DROP TABLE IF EXISTS flyway_schema_history");
                }
            } catch (Exception ignored) {}
            flyway.migrate();
        };
    }

    @Bean
    public CommandLineRunner initAdminUser(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JdbcTemplate jdbcTemplate,
            @Value("${app.admin.username:admin}") String adminUsername,
            @Value("${app.admin.email:admin@foodapp.com}") String adminEmail,
            @Value("${app.admin.password:Admin@123456}") String adminPassword,
            @Value("${app.admin.full-name:System Administrator}") String adminFullName
    ) {
        return args -> {
            if (userRepository.findByUsername(adminUsername).isEmpty() && userRepository.findByEmail(adminEmail).isEmpty()) {
                User admin = User.builder()
                        .username(adminUsername)
                        .email(adminEmail)
                        .fullName(adminFullName)
                        .password(passwordEncoder.encode(adminPassword))
                        .role(Role.ADMIN)
                        .build();
                userRepository.save(admin);
                log.info("Default ADMIN user seeded: username='{}', email='{}'", adminUsername, adminEmail);
            } else {
                log.info("Admin user already present; skipping seeder.");
            }

            if (userRepository.findByUsername("cook").isEmpty() && userRepository.findByEmail("cook@foodapp.com").isEmpty()) {
                try {
                    jdbcTemplate.execute("ALTER TABLE users MODIFY COLUMN role VARCHAR(20) NOT NULL");
                } catch (Exception ignored) {}
                User cook = User.builder()
                        .username("cook")
                        .email("cook@foodapp.com")
                        .fullName("Head Chef")
                        .password(passwordEncoder.encode("Cook@123456"))
                        .role(Role.COOK)
                        .build();
                userRepository.save(cook);
                log.info("Default COOK user seeded: username='cook', email='cook@foodapp.com'");
            }
        };
    }
}
