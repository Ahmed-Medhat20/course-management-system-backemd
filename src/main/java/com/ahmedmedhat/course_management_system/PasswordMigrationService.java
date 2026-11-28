package com.ahmedmedhat.course_management_system;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class PasswordMigrationService {

        private final JdbcTemplate jdbcTemplate;
        private final BCryptPasswordEncoder encoder =new BCryptPasswordEncoder();

        public PasswordMigrationService(JdbcTemplate jdbcTemplate) {
            this.jdbcTemplate = jdbcTemplate;
                new BCryptPasswordEncoder();
        }

    @Transactional
        public int migratePasswords() {
        List<Map<String, Object>> users =
                    jdbcTemplate.queryForList(
                            "SELECT id, password FROM users"
                    );

            int migrated = 0;

            for (Map<String, Object> user : users) {
                Object id = user.get("id");
                String password = (String) user.get("password");

                if (password == null || password.isEmpty()) {
                    continue;
                }

                // Skip passwords that already look like BCrypt hashes
                if (password.matches("^\\$2[aby]\\$\\d{2}\\$.*")) {
                    continue;
                }

                String hash = encoder.encode(password);

                jdbcTemplate.update(
                        "UPDATE users SET password = ? WHERE id = ?",
                        hash, id
                );

                migrated++;
            }

            return migrated;
        }
    }

