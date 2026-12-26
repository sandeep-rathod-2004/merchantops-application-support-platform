package com.merchantops.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="application_logs")
public class AppLog {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public LocalDateTime timestamp=LocalDateTime.now(); public String severity; public String service; public String merchantCode; public String transactionRef;
 @Column(length=2000) public String message;
 public AppLog() {}
 public AppLog(String s,String svc,String m,String t,String msg){severity=s;service=svc;merchantCode=m;transactionRef=t;message=msg;}
}
