package com.mylian.growtab.domain.clickhouse;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "clickhouse")
public record ClickHouseProperties(
		String url,
		String database,
		String username,
		String password,
		boolean initEnabled
) {
}
