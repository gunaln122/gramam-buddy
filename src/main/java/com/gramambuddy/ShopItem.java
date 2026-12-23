package com.gramambuddy;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class ShopItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String name;
    public int price;
    public String updatedDate;
    public ShopItem() {}
    public ShopItem(String name, int price) {
        this.name = name;
        this.price = price;
        this.updatedDate = LocalDate.now().toString();
    }
}