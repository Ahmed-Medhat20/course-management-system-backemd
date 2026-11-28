package com.ahmedmedhat.course_management_system;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("password-migration")
public class PasswordMigrationRunner implements CommandLineRunner {

    private final PasswordMigrationService migrationService;

    public PasswordMigrationRunner(
            PasswordMigrationService migrationService) {
        this.migrationService = migrationService;
    }

    @Override
    public void run(String... args) {
        int count = migrationService.migratePasswords();

        System.out.println(
                "Password migration completed. Rows migrated: " + count
        );
    }
}
