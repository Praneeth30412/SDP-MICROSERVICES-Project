package soa.service;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class GatewayService {

    private final DiscoveryClient discoveryClient;

    private final AtomicInteger current =
            new AtomicInteger(0);

    public GatewayService(
            DiscoveryClient discoveryClient) {

        this.discoveryClient = discoveryClient;
    }

    public ResponseEntity<?> forwardRequest(
            HttpServletRequest request,
            String body) {

        String path = request.getRequestURI();

        String serviceName;

        if (path.startsWith("/auth")) {

            serviceName = "authservice";

        } else if (path.startsWith("/expenses")) {

            serviceName = "expenseservice";

        } else if (path.startsWith("/categories")) {

            serviceName = "categoryservice";

        } else if (path.startsWith("/reports")) {

            serviceName = "reportservice";

        } else if (path.startsWith("/forecast")) {

            serviceName = "financialforecastservice"; 
        }else {

            return ResponseEntity
                    .badRequest()
                    .body("Unknown service");
        }

        List<ServiceInstance> instances =
                discoveryClient.getInstances(serviceName);

        if (instances.isEmpty()) {

            return ResponseEntity
                    .status(503)
                    .body(
                        "Service unavailable: "
                        + serviceName
                    );
        }

        int index =
                Math.abs(
                    current.getAndIncrement()
                ) % instances.size();

        ServiceInstance instance =
                instances.get(index);

        String url =
                instance.getUri().toString()
                + path;

        String queryString =
                request.getQueryString();

        if (queryString != null) {
            url = url + "?" + queryString;
        }

        RestClient restClient =
                RestClient.create();

        HttpMethod method =
                HttpMethod.valueOf(
                    request.getMethod()
                );

        RestClient.RequestBodySpec requestSpec =
                restClient
                    .method(method)
                    .uri(url);

        // Forward Authorization header
        String authorization =
                request.getHeader("Authorization");

        if (authorization != null) {

            requestSpec.header(
                    "Authorization",
                    authorization
            );
        }

        // Forward Content-Type
        String contentType =
                request.getHeader("Content-Type");

        if (contentType != null) {

            requestSpec.header(
                    "Content-Type",
                    contentType
            );
        }

        // Add request body for POST/PUT
        if (method == HttpMethod.POST ||
                method == HttpMethod.PUT ||
                method == HttpMethod.PATCH) {

            requestSpec.body(
                    body == null ? "" : body
            );
        }

        return requestSpec
                .retrieve()

                // Do NOT throw exception for 4xx/5xx
                .onStatus(
                    HttpStatusCode::isError,
                    (request1, response1) -> {
                        // Let us return the actual status below
                    }
                )

                .toEntity(String.class);
    }
}