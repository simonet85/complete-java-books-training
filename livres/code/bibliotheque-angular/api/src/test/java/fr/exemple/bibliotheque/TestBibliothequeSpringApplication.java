package fr.exemple.bibliotheque;

import org.springframework.boot.SpringApplication;

public class TestBibliothequeSpringApplication {

	public static void main(String[] args) {
		SpringApplication.from(BibliothequeSpringApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
