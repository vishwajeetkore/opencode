# AWS Lambda

AWS Lambda is a serverless compute service that runs code in response to events without provisioning or managing servers. You pay only for the compute time you consume.

## Core Concepts

| Concept | Description |
|---------|-------------|
| **Function** | The unit of deployment — your code plus configuration (runtime, memory, timeout, role). |
| **Runtime** | Language environment (Node.js, Python, Java, Go, .NET, Ruby, custom runtimes). |
| **Handler** | The entry-point method Lambda invokes (`index.handler`, `app.lambda_handler`, etc.). |
| **Event Source** | What triggers the function (API Gateway, S3, SQS, DynamoDB Streams, EventBridge, etc.). |
| **Invocation Type** | **Synchronous** (request/response) or **Asynchronous** (event queue, retries). |
| **Execution Role** | IAM role granting the function permissions to AWS services. |
| **Layer** | Reusable package of libraries/dependencies shared across functions. |
| **Concurrency** | Number of simultaneous executions; **reserved** and **provisioned** control it. |
| **Cold Start** | Latency when Lambda initializes a new execution environment. |
| **Destination** | Where async results/failures are sent (SQS, SNS, EventBridge, Lambda). |

## Limits (default, per region)

| Resource | Limit |
|----------|-------|
| Memory | 128 MB – 10,240 MB |
| Timeout | up to 15 minutes |
| Deployment package (zipped) | 50 MB direct / 250 MB unzipped |
| Container image | up to 10 GB |
| Ephemeral `/tmp` storage | 512 MB – 10 GB |
| Concurrent executions | 1,000 (soft, can be raised) |
| Environment variables | 4 KB total |
| Layers per function | 5 |

## Invocation Types

- **Synchronous** – caller waits for the response (API Gateway, ALB, direct invoke). Errors returned to caller.
- **Asynchronous** – event queued; Lambda retries twice on failure, then sends to a dead-letter queue/destination.
- **Event source mapping** – Lambda polls a stream/queue (SQS, Kinesis, DynamoDB Streams, Kafka).

## Typical Setup Flow

1. Write the handler code and dependencies.
2. Create an **IAM execution role** with least-privilege policies.
3. Package code as a `.zip` or container image.
4. Create the function with runtime, memory, timeout, and env vars.
5. Add an **event source** (API Gateway, S3 trigger, SQS, etc.).
6. Configure **logging** (CloudWatch Logs) and **alarms**.
7. Tune **memory/timeout** and consider **provisioned concurrency**.

## AWS CLI Examples

### Create a Python function

```bash
# Package the code
zip function.zip lambda_function.py

# Create the execution role (trust policy + basic logging)
aws iam create-role \
  --role-name lambda-basic-exec \
  --assume-role-policy-document '{
    "Version":"2012-10-17",
    "Statement":[{"Effect":"Allow","Principal":{"Service":"lambda.amazonaws.com"},"Action":"sts:AssumeRole"}]
  }'
aws iam attach-role-policy \
  --role-name lambda-basic-exec \
  --policy-arn arn:aws:iam::aws:policy/service-role/AWSLambdaBasicExecutionRole

# Create the function
aws lambda create-function \
  --function-name my-function \
  --runtime python3.12 \
  --handler lambda_function.handler \
  --role arn:aws:iam::123456789012:role/lambda-basic-exec \
  --zip-file fileb://function.zip \
  --memory-size 256 \
  --timeout 30 \
  --environment 'Variables={LOG_LEVEL=INFO}'
```

### Invoke (synchronous)

```bash
aws lambda invoke \
  --function-name my-function \
  --payload '{"name":"world"}' \
  --cli-binary-format raw-in-base64-out \
  response.json

cat response.json
```

### Update code

```bash
zip -r function.zip lambda_function.py
aws lambda update-function-code \
  --function-name my-function \
  --zip-file fileb://function.zip
```

### Add an S3 trigger

```bash
aws lambda add-permission \
  --function-name my-function \
  --statement-id s3invoke \
  --action lambda:InvokeFunction \
  --principal s3.amazonaws.com \
  --source-arn arn:aws:s3:::my-bucket \
  --source-account 123456789012

aws s3api put-bucket-notification-configuration \
  --bucket my-bucket \
  --notification-configuration '{
    "LambdaFunctionConfigurations":[{
      "LambdaFunctionArn":"arn:aws:lambda:us-east-1:123456789012:function:my-function",
      "Events":["s3:ObjectCreated:*"]
    }]
  }'
```

### Minimal Python handler

```python
import json
import os

def handler(event, context):
    print("Received event:", json.dumps(event))
    name = event.get("name", "world")
    return {
        "statusCode": 200,
        "body": json.dumps({"message": f"Hello, {name}!"}),
    }
```

### Concurrency controls

```bash
# Reserve concurrency (caps this function, protects others)
aws lambda put-function-concurrency \
  --function-name my-function \
  --reserved-concurrent-executions 50

# Provisioned concurrency (pre-warmed, reduces cold starts)
aws lambda put-provisioned-concurrency-config \
  --function-name my-function \
  --qualifier PROD \
  --provisioned-concurrent-executions 10
```

## Best Practices

- **Keep functions small and single-purpose.**
- **Set memory from measurements** — more memory also gives more CPU.
- **Reuse connections** outside the handler (SDKs, DB pools) to reduce cold starts.
- **Use environment variables** for config; **Secrets Manager / SSM** for secrets.
- **Right-size timeout** — avoid the 15-minute max as a default.
- **Handle idempotency** for async/stream sources (retries can duplicate).
- **Use Layers** for shared dependencies; keep deployment packages lean.
- **Enable X-Ray / OpenTelemetry** tracing and structured logging.
- **Configure DLQ/destinations** for async failures.
- **Use provisioned concurrency** for latency-sensitive APIs.
- **Apply least-privilege** IAM per function.
- **Prefer container images** when the package exceeds zip limits.

## Cost Model

- Charged per **request** (first 1M/month free) and per **GB-second** of execution.
- **Provisioned concurrency** and **provisioned storage** add cost even when idle.
- ARM (Graviton) is ~20% cheaper and often faster for the same workload.

## Common Troubleshooting

| Symptom | Likely cause |
|---------|--------------|
| **Task timed out** | Timeout too low, slow downstream, or cold start overhead |
| **AccessDenied** | Execution role missing permissions |
| **Out of memory** | Memory too low; increase and re-measure |
| **Cold start latency** | Large package, VPC/NAT, or high init work — use provisioned concurrency |
| **Throttling** | Account/function concurrency limit hit |
| **No logs** | Missing `AWSLambdaBasicExecutionRole` or logs permissions |
| **Package too large** | Use Layers, trim deps, or container images |
| **VPC timeouts** | No NAT Gateway for internet egress |

## Verification

```bash
aws lambda get-function --function-name my-function \
  --query 'Configuration.[FunctionName,Runtime,MemorySize,Timeout,State]' --output table

aws lambda list-functions --query 'Functions[].FunctionName' --output table

aws logs tail /aws/lambda/my-function --follow
```
