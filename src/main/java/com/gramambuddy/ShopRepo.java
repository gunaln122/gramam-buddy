package com.gramambuddy;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ShopRepo extends JpaRepository<ShopItem, Long> {}