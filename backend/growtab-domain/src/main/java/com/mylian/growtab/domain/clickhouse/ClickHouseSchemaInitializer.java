package com.mylian.growtab.domain.clickhouse;

import com.clickhouse.client.api.Client;
import com.clickhouse.client.api.command.CommandResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Comparator;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "clickhouse", name = "init-enabled", havingValue = "true", matchIfMissing = true)
public class ClickHouseSchemaInitializer implements InitializingBean {

	private static final String SCHEMA_LOCATION_PATTERN = "classpath*:db/clickhouse/*.sql";
	private static final long STATEMENT_TIMEOUT_SECONDS = 30;

	private final Client clickHouseClient;

	@Override
	public void afterPropertiesSet() {
		try {
			Resource[] resources = new PathMatchingResourcePatternResolver()
					.getResources(SCHEMA_LOCATION_PATTERN);

			Arrays.sort(resources, Comparator.comparing(r -> StringUtils.defaultString(r.getFilename())));

			for (Resource resource : resources) {
				executeScript(resource);
			}
		} catch (IOException ex) {
			throw new IllegalStateException("Failed to load ClickHouse schema scripts", ex);
		}
	}

	private void executeScript(Resource resource) throws IOException {
		String script = resource.getContentAsString(StandardCharsets.UTF_8);
		String withoutLineComments = script.replaceAll("(?m)^\\s*--.*$", "");
		String[] statements = withoutLineComments.split(";");

		int executed = 0;
		for (String rawStatement : statements) {
			String statement = rawStatement.trim();
			if (StringUtils.isBlank(statement)) {
				continue;
			}
			try (CommandResponse ignored = clickHouseClient.execute(statement)
					.get(STATEMENT_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
				executed++;
			} catch (InterruptedException ex) {
				Thread.currentThread().interrupt();
				throw new IllegalStateException("Interrupted while executing ClickHouse script " + resource.getFilename(), ex);
			} catch (Exception ex) {
				throw new IllegalStateException(
						"Failed to execute ClickHouse statement from " + resource.getFilename() + ": " + statement, ex);
			}
		}
		log.info("Applied ClickHouse schema script '{}' ({} statements)", resource.getFilename(), executed);
	}
}
