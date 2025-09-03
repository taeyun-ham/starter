package andalos.starter;

import javax.sql.DataSource;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
public class DataSourceConfig {

	@Bean(name = "starterDataSource")
	@ConfigurationProperties("spring.datasource.starter")
	@Primary // 기본 DataSource로 쓰고 싶다면
	public DataSource starterDataSource() {
		return DataSourceBuilder.create().type(com.zaxxer.hikari.HikariDataSource.class).build();
	}

}
