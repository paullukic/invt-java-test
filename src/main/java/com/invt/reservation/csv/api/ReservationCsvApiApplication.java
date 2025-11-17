package com.invt.reservation.csv.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ReservationCsvApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReservationCsvApiApplication.class, args);
	}

}
