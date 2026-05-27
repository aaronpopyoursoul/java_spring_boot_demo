package com.example.financial.insurance.auth.infrastructure.repository;

import com.example.financial.insurance.auth.domain.entity.AppUserEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class AppUserRepository {

    private final JdbcTemplate jdbcTemplate;

    public AppUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<AppUserEntity> findByUsername(String username) {
        String sql = """
                SELECT u.id,
                       u.username,
                       u.password_hash,
                       u.display_name,
                       u.enabled,
                       ur.role_name
                FROM app_user u
                LEFT JOIN user_role ur ON u.id = ur.user_id
                WHERE u.username = ?
                ORDER BY ur.role_name
                """;

        return jdbcTemplate.query(sql, (ResultSetExtractor<Optional<AppUserEntity>>) this::mapUser, username);
    }

    private Optional<AppUserEntity> mapUser(ResultSet resultSet) throws SQLException {
        AppUserEntity.AppUserEntityBuilder builder = null;
        List<String> roles = new ArrayList<>();

        while (resultSet.next()) {
            if (builder == null) {
                builder = AppUserEntity.builder()
                        .id(resultSet.getLong("id"))
                        .username(resultSet.getString("username"))
                        .passwordHash(resultSet.getString("password_hash"))
                        .displayName(resultSet.getString("display_name"))
                        .enabled(resultSet.getBoolean("enabled"));
            }
            String roleName = resultSet.getString("role_name");
            if (roleName != null) {
                roles.add(roleName);
            }
        }

        if (builder == null) {
            return Optional.empty();
        }

        return Optional.of(builder.roles(List.copyOf(roles)).build());
    }
}