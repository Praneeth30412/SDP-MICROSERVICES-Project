package soa.client;

import java.util.List;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CategoryClient {

    private final DiscoveryClient discoveryClient;

    public CategoryClient(DiscoveryClient discoveryClient) {
        this.discoveryClient = discoveryClient;
    }

    public boolean categoryExists(
            Long categoryId,
            String authorizationHeader) {

        List<ServiceInstance> instances =
                discoveryClient.getInstances("categoryservice");

        if (instances.isEmpty()) {
            throw new RuntimeException(
                    "Category Service is not available"
            );
        }

        ServiceInstance instance =
                instances.get(0);

        String url =
                instance.getUri().toString()
                + "/categories/" + categoryId;

        try {

            RestClient.create()
                    .get()
                    .uri(url)
                    .header(
                            "Authorization",
                            authorizationHeader
                    )
                    .retrieve()
                    .toBodilessEntity();

            return true;

        } catch (Exception e) {

            return false;
        }
    }
}