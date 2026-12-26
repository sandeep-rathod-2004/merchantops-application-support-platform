package com.merchantops.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="merchants")
public class Merchant {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,unique=true) public String merchantCode;
 @Column(nullable=false) public String name;
 public String email; public String category; public String integrationType; public boolean active=true;
 public LocalDateTime createdAt=LocalDateTime.now();
 public Merchant() {}
 public Merchant(String c,String n,String e,String cat,String t,boolean a){merchantCode=c;name=n;email=e;category=cat;integrationType=t;active=a;}
}
