package com.mylian.growtab;

import com.clickhouse.client.api.Client;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class GrowtabApplicationTests {

	@MockitoBean
	private Client clickHouseClient;

	@Test
	void contextLoads() {
	}

}