package com.cetinckaya.mizan;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class MizanApplicationTests {

	@Test
	void contextLoads() {
	}

}
