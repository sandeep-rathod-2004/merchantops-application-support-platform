package com.merchantops.service;
import com.merchantops.model.*;
import com.merchantops.repo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.UUID;
@Component
public class SeedData implements CommandLineRunner {
 private final MerchantRepository merchants; private final TransactionRepository txns; private final IncidentRepository incidents;
 private final LogRepository logs; private final ShiftRepository shifts;
 public SeedData(MerchantRepository m,TransactionRepository t,IncidentRepository i,LogRepository l,ShiftRepository s){merchants=m;txns=t;incidents=i;logs=l;shifts=s;}
 public void run(String... args) {
  if(merchants.count()>0)return;
  merchants.save(new Merchant("MRC-1001","Northstar Retail","ops@northstar.example","Retail","REST API",true));
  merchants.save(new Merchant("MRC-1002","Bluewave Travel","support@bluewave.example","Travel","REST API",true));
  merchants.save(new Merchant("MRC-1003","Urban Basket","tech@urbanbasket.example","E-commerce","JSON Webhook",true));
  merchants.save(new Merchant("MRC-1004","Cedar Finance","it@cedar.example","Financial Services","REST API",false));
  txns.save(new PaymentTransaction("TXN-90001","MRC-1001",2499,"SUCCESS","00","Approved"));
  txns.save(new PaymentTransaction("TXN-90002","MRC-1002",5890,"FAILED","GATEWAY_TIMEOUT","Gateway response timeout"));
  txns.save(new PaymentTransaction("TXN-90003","MRC-1003",1299,"SUCCESS","00","Approved"));
  txns.save(new PaymentTransaction("TXN-90004","MRC-1001",799,"PENDING","PENDING","Awaiting gateway response"));
  txns.save(new PaymentTransaction("TXN-90005","MRC-1002",4200,"FAILED","DB_CONN","Database connection unavailable"));
  Incident a=new Incident();a.title="Payment API response timeout";a.merchantCode="MRC-1002";a.transactionRef="TXN-90002";a.severity="P2";a.status="INVESTIGATING";a.description="Merchant reports intermittent payment timeouts.";a.investigation="Initial review: elevated gateway latency. Checking application logs.";incidents.save(a);
  Incident b=new Incident();b.title="Database connection pool warning";b.merchantCode="MRC-1002";b.severity="P1";b.status="OPEN";b.description="Connection pool utilization crossed the demo threshold.";incidents.save(b);
  logs.save(new AppLog("INFO","payment-api","MRC-1001","TXN-90001","Payment request accepted and processed."));
  logs.save(new AppLog("ERROR","payment-api","MRC-1002","TXN-90002","Gateway response timeout after 30 seconds."));
  logs.save(new AppLog("WARN","db-connector","MRC-1002","TXN-90005","Connection pool utilization at 92 percent."));
  logs.save(new AppLog("ERROR","db-connector","MRC-1002","TXN-90005","Database connection unavailable; retry exhausted."));
  logs.save(new AppLog("INFO","merchant-api","MRC-1003","TXN-90003","Merchant webhook delivered successfully."));
  shifts.save(new SupportShift("Morning","A. Kumar","Monitor MRC-1002 timeout incident; P1 database pool ticket is open."));
 }
}
