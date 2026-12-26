package com.merchantops.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="shifts")
public class SupportShift {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public String shiftName; public String engineer; public String status="ACTIVE";
 @Column(length=3000) public String handoverNotes; public LocalDateTime startedAt=LocalDateTime.now(); public LocalDateTime endedAt;
 public SupportShift() {}
 public SupportShift(String s,String e,String n){shiftName=s;engineer=e;handoverNotes=n;}
}
