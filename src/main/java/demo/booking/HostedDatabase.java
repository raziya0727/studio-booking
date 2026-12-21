package demo.booking;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import javax.sql.DataSource;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "DATABASE_URL")
class HostedDatabase {
    @Bean
    DataSource hostedDataSource(@Value("${DATABASE_URL}") String connection) {
        URI uri;
        try {
            uri = new URI(connection);
        } catch (java.net.URISyntaxException exception) {
            throw new IllegalArgumentException("DATABASE_URL is not a valid PostgreSQL URL");
        }
        if (!"postgresql".equals(uri.getScheme()) && !"postgres".equals(uri.getScheme())) {
            throw new IllegalArgumentException("DATABASE_URL must be a PostgreSQL URL");
        }
        String credentials = uri.getRawUserInfo();
        if (uri.getHost() == null || credentials == null || !credentials.contains(":")) {
            throw new IllegalArgumentException("DATABASE_URL requires a host, user and password");
        }
        String[] parts = credentials.split(":", 2);
        String port = uri.getPort() == -1 ? "" : ":" + uri.getPort();
        String query = uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery();

        HikariDataSource pool = new HikariDataSource();
        pool.setJdbcUrl("jdbc:postgresql://" + uri.getHost() + port + uri.getRawPath() + query);
        pool.setUsername(decode(parts[0]));
        pool.setPassword(decode(parts[1]));
        pool.setMinimumIdle(0);
        pool.setMaximumPoolSize(3);
        return pool;
    }

    private static String decode(String value) {
        return URLDecoder.decode(value.replace("+", "%2B"), StandardCharsets.UTF_8);
    }
}
