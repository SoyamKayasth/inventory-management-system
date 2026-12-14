package com.business.inventory;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties="server.address=127.0.0.1")
class InventoryManagementSystemApplicationTests extends TestDatabase {

	@Test
	void contextLoads() {
	}

}
