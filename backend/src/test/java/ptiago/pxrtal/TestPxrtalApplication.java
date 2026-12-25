package ptiago.pxrtal;

import org.springframework.boot.SpringApplication;

public class TestPxrtalApplication {

	public static void main(String[] args) {
		SpringApplication.from(PxrtalApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
