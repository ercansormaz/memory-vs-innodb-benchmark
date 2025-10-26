package dev.ercan.memory_vs_innodb_benchmark.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OtpService {

  private final JdbcTemplate jdbcTemplate;

  public void createOtp(String token) {
    jdbcTemplate.update("INSERT INTO otp_tokens (token, otp, created_at) VALUES (?, ?, NOW())", token, "123456");
  }

  public void getOtp(String token) {
    jdbcTemplate.queryForObject("SELECT token FROM otp_tokens WHERE token = ?", String.class, token);
  }

  public void setupTable(String engineType) {
    jdbcTemplate.execute("DROP TABLE IF EXISTS otp_tokens");
    jdbcTemplate.execute("CREATE TABLE otp_tokens (" +
        "token CHAR(36) PRIMARY KEY," +
        "otp VARCHAR(6)," +
        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
        ") ENGINE=" + engineType);
    System.out.println("✅ Table created with engine: " + engineType);
  }

  public void dropTable() {
    jdbcTemplate.execute("DROP TABLE IF EXISTS otp_tokens");
    System.out.println("✅ Table dropped");
  }
}
