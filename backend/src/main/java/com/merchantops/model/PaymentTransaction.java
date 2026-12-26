package com.merchantops.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="transactions")
public class PaymentTransaction {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,unique=true) public String transactionRef;
 public String merchantCode; public Double amount; public String currency="INR"; public String status; public String responseCode; public String message;
 public LocalDateTime createdAt=LocalDateTime.now();
 public PaymentTransaction() {}
 public PaymentTransaction(String r,String m,double a,String s,String c,String msg){transactionRef=r;merchantCode=m;amount=a;status=s;responseCode=c;message=msg;}
}
