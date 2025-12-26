package org.example;

import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
public class Main {

    private static CompletableFuture<HttpResponse<String>> makeAPICall(int id, EndPoints endPoint) {
        return CompletableFuture.supplyAsync(()->{
                    APIClient apiClient = new APIClient(APIMethod.GET, endPoint, String.valueOf(id), null);
                    try {
                        return apiClient.makeRequest();
                    } catch (WrongURLException e) {
                        throw new RuntimeException(e);
                    }
                },MyExecutorService.executorService)
                .thenCompose(f->f);
    }

    private static CompletableFuture<HttpResponse<String>> getUserNmaeById(int id) {
        return makeAPICall(id,EndPoints.GET_USERNAME);
    }

    private static CompletableFuture<HttpResponse<String>> getUserEmailById(int id) {
        return makeAPICall(id,EndPoints.GET_USEREMAIL);
    }

    private static CompletableFuture<HttpResponse<String>> getUserDetailsWithEmailAndName(String email, String name) {
        APIClient apiClient = new APIClient(APIMethod.GET, EndPoints.GET_USERDETAILS, null,
                Map.of("email", email, "name", name));
        try {
            return apiClient.makeRequest();
        } catch (WrongURLException e) {
            throw new RuntimeException(e);
        }
    }

    private static CompletableFuture<HttpResponse<String>> getAllData(int id) {
        System.out.println("Start "+Thread.currentThread().getName() + " making call for process "+id);
        CompletableFuture<HttpResponse<String>> nameFuture = getUserNmaeById(id);
        CompletableFuture<HttpResponse<String>> emailFuture = getUserEmailById(id);
        return CompletableFuture.allOf(nameFuture,emailFuture)
                .thenCompose(v-> getUserDetailsWithEmailAndName(nameFuture.join().body(), emailFuture.join().body()));
    }

    public static void main(String[] args) {
        List<Integer> arr = new ArrayList<>();
        for (int i = 1; i <= 200; i++) {
            arr.add(i);
        }
        Instant startTime = Instant.now();
        List<CompletableFuture<HttpResponse<String>>> responses = arr.stream().map(id->{
            CompletableFuture<HttpResponse<String>> response = CompletableFuture.supplyAsync(()->getAllData(id),MyExecutorService.executorService)
                    .thenCompose(f->f);
            return response;
        }).toList();

        List<String> finalResults = CompletableFuture.allOf(responses.toArray(new CompletableFuture[0]))
                .thenApplyAsync(v -> responses.stream()
                        .map(futures-> futures.join())
                        .map(response -> response.body())
                        .toList(),MyExecutorService.executorService
                ).join();

        MyExecutorService.executorService.shutdown();
        finalResults.forEach(System.out::println);

        System.out.println("Time taken : " + (Instant.now().toEpochMilli() - startTime.toEpochMilli()) + " ms");

    }
}