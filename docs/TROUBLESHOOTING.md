# Troubleshooting runbook
## API unavailable
- `curl -i http://localhost:8080/api/health`
- `ps -ef | grep java`
- `ss -lntp | grep 8080`
- Check service logs and recent deployment changes.
## Payment timeout
- Search transaction reference in Transactions and Logs.
- Compare request time, response time, merchant, response code and recent error patterns.
- Check API health and database connectivity.
- Escalate with evidence if downstream dependency is implicated.
## Database connectivity
- Verify host, port, service name, username and secret source.
- Check network reachability and connection pool errors.
- Never paste credentials into tickets or logs.
## Linux log inspection
- `tail -n 100 application.log`
- `grep -i ERROR application.log`
- `grep 'TXN-90002' application.log`
- `awk '{print $1}' application.log | sort | uniq -c`
