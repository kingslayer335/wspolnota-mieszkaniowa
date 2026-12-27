package org.example.commonwealth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

// zdjęcia z Unsplash pobierane tylko raz, przy dodawaniu danych startowych
@Component
public class StockPhotos {

    // tylko budynki z zewnątrz, wnętrz mieszkań nie znamy
    static final String BURSZTYNOWA = "1545324418-cc1a3fa10c00";
    static final String TARASOWA = "1460317442991-0ec209397118";
    static final String WIDOKOWA = "1515263487990-61b07816b324";

    @Value("${app.demo.photo-url}")
    private String photoUrl;

    public Map<String, byte[]> download(Collection<String> ids) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(5000);
        requestFactory.setReadTimeout(20000);
        RestClient client = RestClient.builder().requestFactory(requestFactory).build();

        Map<String, byte[]> photos = new HashMap<>();
        for (String id : ids) {
            photos.put(id, client.get().uri(photoUrl, id).retrieve().body(byte[].class));
        }
        return photos;
    }
}
