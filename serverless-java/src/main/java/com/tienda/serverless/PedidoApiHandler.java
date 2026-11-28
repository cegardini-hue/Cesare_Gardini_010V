package com.tienda.serverless;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.util.Map;

public class PedidoApiHandler implements
        RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final SqsClient SQS = SqsClient.create();

    @Override
    public APIGatewayProxyResponseEvent handleRequest(
            APIGatewayProxyRequestEvent request,
            Context context) {
        if (request == null || request.getBody() == null || request.getBody().isBlank()) {
            return response(400, Map.of("error", "Request body must contain a JSON object"));
        }

        JsonNode pedido;
        try {
            pedido = JSON.readTree(request.getBody());
        } catch (JsonProcessingException exception) {
            return response(400, Map.of("error", "Request body is not valid JSON"));
        }
        if (pedido == null || !pedido.isObject()) {
            return response(400, Map.of("error", "Request body must be a JSON object"));
        }

        String queueUrl = System.getenv("QUEUE_URL");
        if (queueUrl == null || queueUrl.isBlank()) {
            context.getLogger().log("QUEUE_URL is not configured");
            return response(500, Map.of("error", "Queue is not configured"));
        }

        try {
            var result = SQS.sendMessage(SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(JSON.writeValueAsString(pedido))
                    .build());
            return response(202, Map.of(
                    "accepted", true,
                    "messageId", result.messageId()));
        } catch (SdkException | JsonProcessingException exception) {
            context.getLogger().log("Unable to enqueue order: " + exception.getMessage());
            return response(500, Map.of("error", "Unable to enqueue order"));
        }
    }

    private APIGatewayProxyResponseEvent response(int statusCode, Object body) {
        try {
            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(statusCode)
                    .withHeaders(Map.of("Content-Type", "application/json"))
                    .withBody(JSON.writeValueAsString(body));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize API response", exception);
        }
    }
}
