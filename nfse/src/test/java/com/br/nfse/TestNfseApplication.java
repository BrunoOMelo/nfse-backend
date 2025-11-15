package com.br.nfse;

import org.springframework.boot.SpringApplication;

public class TestNfseApplication {

	public static void main(String[] args) {
		SpringApplication.from(NfseApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
