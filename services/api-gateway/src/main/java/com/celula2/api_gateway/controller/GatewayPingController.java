package com.celula2.api_gateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GatewayPingController {

    @GetMapping("/gateway/ping")
    public String ping() {
        return "gateway ok";
    }
}