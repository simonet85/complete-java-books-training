package fr.exemple.bibliotheque;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import({ TestcontainersConfiguration.class, SecuriteTestConfiguration.class })
@SpringBootTest
class BibliothequeSpringApplicationTests {

	@Test
	void contextLoads() {
	}

}
