package com.gramambuddy;
import jakarta.persistence.*;

@Entity
public class Notice {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String text;
    public Notice() {}
    public Notice(String text) { this.text = text; }
}