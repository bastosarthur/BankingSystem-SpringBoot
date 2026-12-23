package org.example.clients;

import org.example.dto.webhooks.PaymentWebHookUpdate;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange("api/webhooks/payments")
public interface PayRequestWebHookClient {

    @PostExchange
    void notifyPaymentUpdate(@RequestBody PaymentWebHookUpdate request);
}
