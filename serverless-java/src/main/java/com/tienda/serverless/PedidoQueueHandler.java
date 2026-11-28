package com.tienda.serverless;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class PedidoQueueHandler implements RequestHandler<SQSEvent, Void> {

    private static final ObjectMapper JSON = new ObjectMapper();

    @Override
    public Void handleRequest(SQSEvent event, Context context) {
        if (event == null || event.getRecords() == null) {
            throw new IllegalArgumentException("SQS event has no records");
        }

        for (SQSEvent.SQSMessage record : event.getRecords()) {
            try {
                var pedido = JSON.readTree(record.getBody());
                if (pedido == null || !pedido.isObject()) {
                    throw new IllegalArgumentException("SQS message must contain a JSON object");
                }
                context.getLogger().log("Pedido procesado: " + JSON.writeValueAsString(pedido));
            } catch (JsonProcessingException exception) {
                throw new IllegalArgumentException("SQS message is not valid JSON", exception);
            }
        }
        return null;
    }
}
