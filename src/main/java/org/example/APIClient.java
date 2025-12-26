package org.example;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class APIClient {

    private final String baseURL = "http://localhost:8080/";
    private final APIMethod method;
    private final EndPoints endPoint;
    private final String requestParams;
    private final Map<String,String > queryParams;
    private static final HttpClient CLIENT = HttpClient.newBuilder().executor(MyExecutorService.executorService).build();


    APIClient (APIMethod method, EndPoints endPoint, String requestParams, Map<String,String> queryParams){
        this.method = method;
        this.endPoint = endPoint;
        this.requestParams = requestParams;
        this.queryParams = queryParams;
    }

    private HttpRequest.Builder getRequestBuilder() throws WrongURLException{
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder();
        StringBuilder url = new StringBuilder(baseURL + endPoint.getPath());
        if(requestParams != null){
            url.append("/" + requestParams);
        }
        if(queryParams != null && !queryParams.isEmpty()){
            url.append('?');
            queryParams.forEach((k, v) -> {
                url.append(URLEncoder.encode(k, StandardCharsets.UTF_8))
                        .append("=")
                        .append(URLEncoder.encode(v, StandardCharsets.UTF_8))
                        .append("&");
            });
            url.deleteCharAt(url.length() - 1);

        }
        try{
            requestBuilder = requestBuilder.uri(new URI(url.toString()));
        }
        catch (URISyntaxException e){
            System.out.println("Invalid URL ->" + url.toString());
            throw new WrongURLException("Please make correct URL -> "+url.toString());
        }
        switch (method){
            case GET:
                return requestBuilder.GET();
            case POST:
                return requestBuilder.POST(HttpRequest.BodyPublishers.ofString(null));
            case PUT:
                return requestBuilder.POST(HttpRequest.BodyPublishers.ofString(null));
            case DELETE:
                return requestBuilder.DELETE();
            default:
                return requestBuilder.GET();
        }
    }

    public CompletableFuture<HttpResponse<String>> makeRequest() throws WrongURLException{
        HttpRequest.Builder requestBuilder = null;
        try {
            requestBuilder = this.getRequestBuilder();
        } catch (WrongURLException e) {
            throw new WrongURLException("Error in building request. Please provide valid URL.");
        }
        HttpRequest request = requestBuilder.build();
        try{
            CompletableFuture<HttpResponse<String>> responseCompFuture = CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString());
            return responseCompFuture;
        }
        catch (Exception e){
            System.out.println("Error while making request: " + e.getMessage());
            return null;
        }
    }

}
