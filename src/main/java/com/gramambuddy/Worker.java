package com.gramambuddy;
import jakarta.persistence.*;

@Entity
public class Worker {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String name, work, phone;
    public Worker() {}
    public Worker(String name, String work, String phone) {
        this.name = name; this.work = work; this.phone = phone;
    }
}