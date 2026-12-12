package com.findoc.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(BackendApplication.class, args);

		HelloController controller = new HelloController();
		String s = controller.hello();
        System.out.println("Hellow wolrd");
	}

}
