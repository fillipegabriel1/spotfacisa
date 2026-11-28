package com.spotfacisa.spotfacisa;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.mongodb.uri=mongodb://localhost:27017/spotfacisa-test")
class SpotfacisaApplicationTests {

	@Test
	void contextLoads() {
	}

}
