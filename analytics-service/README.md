# analytics-service
- Computes time spent per workflow step
- Estimates expected handling time for new cases
- Provides dashboard data (lead times, bottlenecks, workload)
- Reads history from case-service – never writes to it
- Exposes REST API v1 on port 8082