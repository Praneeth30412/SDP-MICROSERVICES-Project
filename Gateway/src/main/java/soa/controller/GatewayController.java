package soa.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import soa.service.GatewayService;

@RestController
public class GatewayController {

    private final GatewayService gatewayService;

    public GatewayController(GatewayService gatewayService) {
        this.gatewayService = gatewayService;
    }

    @RequestMapping(
            value = {
                    "/auth/**",
                    "/expenses/**",
                    "/categories/**",
                    "/reports/**"
            },
            method = {
                    RequestMethod.GET,
                    RequestMethod.POST,
                    RequestMethod.PUT,
                    RequestMethod.DELETE
            }
    )
    public ResponseEntity<?> forwardRequest(
            HttpServletRequest request,
            @RequestBody(required = false) String body) {

        return gatewayService.forwardRequest(
                request,
                body
        );
    }
}