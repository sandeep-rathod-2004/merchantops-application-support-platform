package com.merchantops.controller;
import com.merchantops.model.*;
import com.merchantops.repo.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController @RequestMapping("/api")
public class ApiController {
 private final MerchantRepository merchants; private final TransactionRepository txns; private final IncidentRepository incidents;
 private final LogRepository logs; private final ShiftRepository shifts;
 public ApiController(MerchantRepository m,TransactionRepository t,IncidentRepository i,LogRepository l,ShiftRepository s){merchants=m;txns=t;incidents=i;logs=l;shifts=s;}

 @GetMapping("/health") public Map<String,Object> health(){return Map.of("status","UP","service","merchantops-api","timestamp",LocalDateTime.now());}
 @GetMapping("/dashboard") public Map<String,Object> dashboard(){
  var all=txns.findAll(); long success=all.stream().filter(x->"SUCCESS".equals(x.status)).count();
  long failed=all.stream().filter(x->"FAILED".equals(x.status)).count();
  long open=incidents.findAll().stream().filter(x->!"RESOLVED".equals(x.status)).count();
  double total=all.stream().mapToDouble(x->x.amount==null?0:x.amount).sum();
  return Map.of("transactions",all.size(),"successful",success,"failed",failed,"openIncidents",open,
   "activeMerchants",merchants.findAll().stream().filter(x->x.active).count(),
   "successRate",all.isEmpty()?0:Math.round(success*1000.0/all.size())/10.0,"volume",total,
   "apiStatus","OPERATIONAL","avgResponseMs",184,"uptime","99.95%");
 }
 @GetMapping("/merchants") public List<Merchant> merchants(){return merchants.findByOrderByCreatedAtDesc();}
 @GetMapping("/merchants/{id}") public ResponseEntity<Merchant> getMerchant(@PathVariable Long id){
  return merchants.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
 }
 @PostMapping("/merchants") public ResponseEntity<?> createMerchant(@RequestBody Map<String,String> body){
  String name=body.getOrDefault("name","").trim();
  String email=body.getOrDefault("email","").trim();
  if(name.isEmpty())return ResponseEntity.badRequest().body(Map.of("error","Merchant name is required"));
  if(!email.isEmpty()&&!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))return ResponseEntity.badRequest().body(Map.of("error","Enter a valid email address"));
  if(merchants.findAll().stream().anyMatch(m->m.name!=null&&m.name.equalsIgnoreCase(name)))return ResponseEntity.badRequest().body(Map.of("error","A merchant with this name already exists"));
  Merchant m=new Merchant("MRC-"+(1000+merchants.count()+1),name,body.getOrDefault("email",""),body.getOrDefault("category","General"),body.getOrDefault("integrationType","REST API"),true);
  return ResponseEntity.ok(merchants.save(m));
 }
 @PutMapping("/merchants/{id}") public ResponseEntity<?> updateMerchant(@PathVariable Long id,@RequestBody Map<String,String> body){
  return merchants.findById(id).map(m->{
   String name=body.getOrDefault("name",m.name).trim();
   String email=body.getOrDefault("email",m.email==null?"":m.email).trim();
   if(name.isEmpty())return ResponseEntity.badRequest().body(Map.of("error","Merchant name is required"));
   if(!email.isEmpty()&&!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))return ResponseEntity.badRequest().body(Map.of("error","Enter a valid email address"));
   if(merchants.findAll().stream().anyMatch(existing->!existing.id.equals(id)&&existing.name!=null&&existing.name.equalsIgnoreCase(name)))return ResponseEntity.badRequest().body(Map.of("error","A merchant with this name already exists"));
   m.name=name;m.email=email;m.category=body.getOrDefault("category",m.category);m.integrationType=body.getOrDefault("integrationType",m.integrationType);
   return ResponseEntity.ok(merchants.save(m));
  }).orElse(ResponseEntity.notFound().build());
 }
 @PostMapping("/merchants/{id}/toggle") public ResponseEntity<?> toggle(@PathVariable Long id){
  return merchants.findById(id).map(m->{m.active=!m.active;return ResponseEntity.ok(merchants.save(m));}).orElse(ResponseEntity.notFound().build());
 }
 @GetMapping("/transactions") public List<PaymentTransaction> transactions(){return txns.findTop100ByOrderByCreatedAtDesc();}
 @GetMapping("/transactions/{id}") public ResponseEntity<PaymentTransaction> getTransaction(@PathVariable Long id){
  return txns.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
 }
 @PostMapping("/transactions/simulate") public ResponseEntity<?> simulate(@RequestBody(required=false) Map<String,Object> body){
  var ms=merchants.findAll().stream().filter(x->x.active).toList();
  String mc=body!=null?String.valueOf(body.getOrDefault("merchantCode",ms.isEmpty()?"MRC-1001":ms.get(0).merchantCode)):(ms.isEmpty()?"MRC-1001":ms.get(0).merchantCode);
  double amount;
  try {
   amount=body!=null&&body.get("amount")!=null?Double.parseDouble(body.get("amount").toString().trim()):Math.round((100+Math.random()*9900)*100.0)/100.0;
  } catch(NumberFormatException ex){return ResponseEntity.badRequest().body(Map.of("error","Amount must be a valid number")); }
  if(amount<=0||amount>10000000)return ResponseEntity.badRequest().body(Map.of("error","Amount must be greater than zero and at most 10000000"));
  if(ms.isEmpty()&&merchants.findAll().stream().noneMatch(m->mc.equals(m.merchantCode)))return ResponseEntity.badRequest().body(Map.of("error","The selected merchant is not active"));
  int r=(int)(Math.random()*10);String status=r<8?"SUCCESS":r==8?"PENDING":"FAILED";String code="SUCCESS".equals(status)?"00":"PENDING".equals(status)?"PENDING":"GATEWAY_TIMEOUT";
  String ref="TXN-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();
  PaymentTransaction p=txns.save(new PaymentTransaction(ref,mc,amount,status,code,"SUCCESS".equals(status)?"Approved":"PENDING".equals(status)?"Awaiting response":"Simulated gateway timeout"));
  logs.save(new AppLog("SUCCESS".equals(status)?"INFO":"ERROR","payment-api",mc,ref,"Transaction "+status+"; response code "+code));
  return ResponseEntity.ok(p);
 }
 @GetMapping("/logs") public List<AppLog> getLogs(@RequestParam(required=false) String severity,@RequestParam(required=false) String search){
  return logs.findTop200ByOrderByTimestampDesc().stream().filter(x->severity==null||severity.isBlank()||x.severity.equalsIgnoreCase(severity))
   .filter(x->search==null||search.isBlank()||((x.message+" "+x.transactionRef+" "+x.merchantCode+" "+x.service).toLowerCase().contains(search.toLowerCase()))).collect(Collectors.toList());
 }
 @GetMapping("/incidents") public List<Incident> getIncidents(){return incidents.findTop100ByOrderByCreatedAtDesc();}
 @GetMapping("/incidents/{id}") public ResponseEntity<Incident> getIncident(@PathVariable Long id){
  return incidents.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
 }
 @PostMapping("/incidents") public ResponseEntity<?> createIncident(@RequestBody Incident i){
  if(i.title==null||i.title.trim().isEmpty())return ResponseEntity.badRequest().body(Map.of("error","Incident title is required"));
  if(i.description==null||i.description.trim().isEmpty())return ResponseEntity.badRequest().body(Map.of("error","Incident description is required"));
  i.title=i.title.trim();i.description=i.description.trim();i.status="OPEN";i.createdAt=LocalDateTime.now();i.updatedAt=LocalDateTime.now();
  if(i.owner==null||i.owner.trim().isEmpty())i.owner="L1 Support";
  return ResponseEntity.ok(incidents.save(i));
 }
 @PutMapping("/incidents/{id}") public ResponseEntity<?> updateIncident(@PathVariable Long id,@RequestBody Map<String,String> body){
  return incidents.findById(id).map(i->{
   if(body.containsKey("title")){String title=body.get("title").trim();if(title.isEmpty())return ResponseEntity.badRequest().body(Map.of("error","Incident title is required"));i.title=title;}
   if(body.containsKey("status")){String status=body.get("status").trim().toUpperCase();if(!List.of("OPEN","INVESTIGATING","ESCALATED","RESOLVED").contains(status))return ResponseEntity.badRequest().body(Map.of("error","Invalid incident status"));i.status=status;}
   if(body.containsKey("owner"))i.owner=body.get("owner").trim();
   if(body.containsKey("description"))i.description=body.get("description").trim();
   if(body.containsKey("investigation"))i.investigation=body.get("investigation");
   i.updatedAt=LocalDateTime.now();
   return ResponseEntity.ok(incidents.save(i));
  }).orElse(ResponseEntity.notFound().build());
 }
 @PostMapping("/incidents/{id}/escalate") public ResponseEntity<?> escalate(@PathVariable Long id,@RequestBody(required=false) Map<String,String> body){
  return incidents.findById(id).map(i->{i.escalated=true;i.status="ESCALATED";i.owner="L2 Support";i.updatedAt=LocalDateTime.now();if(body!=null)i.investigation=(i.investigation==null?"":i.investigation+"\n")+body.getOrDefault("note","Escalated by L1.");return ResponseEntity.ok(incidents.save(i));}).orElse(ResponseEntity.notFound().build());
 }
 @PostMapping("/incidents/{id}/resolve") public ResponseEntity<?> resolve(@PathVariable Long id){
  return incidents.findById(id).map(i->{i.status="RESOLVED";i.updatedAt=LocalDateTime.now();return ResponseEntity.ok(incidents.save(i));}).orElse(ResponseEntity.notFound().build());
 }
 @GetMapping("/shifts") public List<SupportShift> getShifts(){return shifts.findTop50ByOrderByStartedAtDesc();}
 @GetMapping("/shifts/{id}") public ResponseEntity<SupportShift> getShift(@PathVariable Long id){
  return shifts.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
 }
 @PostMapping("/shifts") public ResponseEntity<?> createShift(@RequestBody SupportShift s){
  if(s.shiftName==null||s.shiftName.trim().isEmpty())return ResponseEntity.badRequest().body(Map.of("error","Shift name is required"));
  if(s.engineer==null||s.engineer.trim().isEmpty())return ResponseEntity.badRequest().body(Map.of("error","Engineer name is required"));
  if(s.handoverNotes==null||s.handoverNotes.trim().isEmpty())return ResponseEntity.badRequest().body(Map.of("error","Handover notes are required"));
  s.status="ACTIVE";s.startedAt=LocalDateTime.now();return ResponseEntity.ok(shifts.save(s));
 }
 @PutMapping("/shifts/{id}") public ResponseEntity<?> updateShift(@PathVariable Long id,@RequestBody Map<String,String> body){
  return shifts.findById(id).map(s->{
   if(body.containsKey("shiftName")){String name=body.get("shiftName").trim();if(name.isEmpty())return ResponseEntity.badRequest().body(Map.of("error","Shift name is required"));s.shiftName=name;}
   if(body.containsKey("engineer")){String engineer=body.get("engineer").trim();if(engineer.isEmpty())return ResponseEntity.badRequest().body(Map.of("error","Engineer name is required"));s.engineer=engineer;}
   if(body.containsKey("handoverNotes")){String notes=body.get("handoverNotes").trim();if(notes.isEmpty())return ResponseEntity.badRequest().body(Map.of("error","Handover notes are required"));s.handoverNotes=notes;}
   if(body.containsKey("status"))s.status=body.get("status");
   return ResponseEntity.ok(shifts.save(s));
  }).orElse(ResponseEntity.notFound().build());
 }
 @GetMapping("/reports/daily") public Map<String,Object> dailyReport(){
  var all=txns.findAll();long ok=all.stream().filter(x->"SUCCESS".equals(x.status)).count();long fail=all.stream().filter(x->"FAILED".equals(x.status)).count();
  Map<String,Long> byMerchant=all.stream().collect(Collectors.groupingBy(x->x.merchantCode,Collectors.counting()));
  return Map.of("generatedAt",LocalDateTime.now(),"totalTransactions",all.size(),"successful",ok,"failed",fail,"pending",all.size()-ok-fail,
   "successRate",all.isEmpty()?0:Math.round(ok*1000.0/all.size())/10.0,"transactionsByMerchant",byMerchant);
 }
}
