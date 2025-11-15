package com.br.nfse;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Disabled("Context load desabilitado no momento enquanto configuramos conexoes multi-tenant")
class NfseApplicationTests {

	@Test
	void contextLoads() {
	}

}
