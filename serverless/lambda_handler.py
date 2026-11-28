import json
import os
import boto3

sqs = boto3.client("sqs")


def api_handler(event, context):
    queue_url = os.environ["QUEUE_URL"]
    body = json.loads(event.get("body") or "{}")
    message = {
        "pedidoId": body.get("pedidoId"),
        "usuarioId": body.get("usuarioId"),
        "total": body.get("total"),
        "estado": body.get("estado", "PENDIENTE"),
    }
    sqs.send_message(QueueUrl=queue_url, MessageBody=json.dumps(message))
    return {
        "statusCode": 202,
        "headers": {"Content-Type": "application/json"},
        "body": json.dumps({"accepted": True, "message": message}),
    }


def queue_processor(event, context):
    processed = []
    for record in event.get("Records", []):
        message = json.loads(record["body"])
        processed.append(message)
        print("Pedido procesado asynchronamente:", json.dumps(message))
    return {"processed": len(processed)}
