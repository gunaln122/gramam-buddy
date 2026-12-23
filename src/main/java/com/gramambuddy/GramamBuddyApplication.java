package com.gramambuddy;

import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import java.util.List;

@SpringBootApplication
public class GramamBuddyApplication {
    public static void main(String[] args) {
        SpringApplication.run(GramamBuddyApplication.class, args);
    }

    @Bean
    CommandLineRunner seed(NoticeRepo n, WorkerRepo w, ShopRepo s) {
        return args -> {
            if (n.count() == 0) n.saveAll(List.of(
                new Notice("Nalaiku kaalai 9-12 current cut"),
                new Notice("Evening 5 mani ku kudineer varum"),
                new Notice("Sunday free medical camp, school la")
            ));
            if (w.count() == 0) w.saveAll(List.of(
                new Worker("Murugan", "Plumber", "98XXX XXXXX"),
                new Worker("Selvam", "Electrician", "98XXX XXXXX"),
                new Worker("Karthi", "Tractor Rent - 800/hr", "98XXX XXXXX"),
                new Worker("Raja", "Kothanar (Mason)", "98XXX XXXXX"),
                new Worker("Mani", "Auto / Car Rent", "98XXX XXXXX")
            ));
            if (s.count() == 0) s.saveAll(List.of(
                new ShopItem("Arisi 1kg", 55),
                new ShopItem("Thuvaram Paruppu 1kg", 160),
                new ShopItem("Ennai 1L", 140),
                new ShopItem("Paal 500ml", 27),
                new ShopItem("Sarkarai 1kg", 45),
                new ShopItem("Muttai 1", 7)
            ));
        };
    }
}