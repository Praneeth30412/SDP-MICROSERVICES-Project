package soa.client;

import java.util.Arrays;
import java.util.List;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import soa.model.Expense;

@Component
public class ExpenseClient {

    private final DiscoveryClient discoveryClient;

    public ExpenseClient(DiscoveryClient discoveryClient) {
        this.discoveryClient = discoveryClient;
    }

    public List<Expense> getExpensesByUser(
            Long userId,
            String authorizationHeader) {

        List<ServiceInstance> instances =
                discoveryClient.getInstances("expenseservice");

        if (instances.isEmpty()) {
            throw new RuntimeException(
                    "Expense Service is not available"
            );
        }

        ServiceInstance instance = instances.get(0);

        String url = instance.getUri().toString()
                + "/expenses/user/" + userId;

        Expense[] expenses = RestClient.create()
                .get()
                .uri(url)
                .header("Authorization", authorizationHeader)
                .retrieve()
                .body(Expense[].class);

        if (expenses == null) {
            return List.of();
        }

        return Arrays.asList(expenses);
    }
}