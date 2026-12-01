package com.mylian.growtab.domain.clickhouse;

import com.clickhouse.client.api.Client;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ClickHouseProperties.class)
public class ClickHouseConfig {

	@Bean(destroyMethod = "close")
	public Client clickHouseClient(ClickHouseProperties properties) {
		return new Client.Builder()
				.addEndpoint(properties.url())
				.setUsername(properties.username())
				.setPassword(properties.password())
				.setDefaultDatabase(properties.database())
				.build();
	}
}
