package com.merchantops.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="incidents")
public class Incident {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public String title; public String merchantCode; public String transactionRef;
 public String severity="P3"; public String status="OPEN"; public String owner="L1 Support";
 @Column(length=3000) public String description; @Column(length=5000) public String investigation;
 public boolean escalated=false; public LocalDateTime createdAt=LocalDateTime.now(); public LocalDateTime updatedAt=LocalDateTime.now();
 public Incident() {}
}
