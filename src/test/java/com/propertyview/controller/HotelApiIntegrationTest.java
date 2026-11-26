package com.propertyview.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
class HotelApiIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    // Проверяем получение списка отелей
    @Test
    void getAllHotelsReturnsOk() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/property-view/hotels", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    // Проверяем создание нового отеля
    @Test
    void createHotelReturnsCreated() {
        String json = """
                {
                  "name": "Test Hotel",
                  "brand": "Test Brand",
                  "address": {
                    "houseNumber": 10,
                    "street": "Test Street",
                    "city": "Minsk",
                    "country": "Belarus",
                    "postCode": "220000"
                  },
                  "contacts": {
                    "phone": "+375 17 111-11-11",
                    "email": "test@example.com"
                  },
                  "arrivalTime": {
                    "checkIn": "14:00:00",
                    "checkOut": "12:00:00"
                  }
                }
                """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(json, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/property-view/hotels", request, String.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertTrue(response.getBody().contains("Test Hotel"));
    }

    // Проверяем ответ для несуществующего отеля
    @Test
    void getMissingHotelReturnsNotFound() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/property-view/hotels/999999", String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // Проверяем обработку неправильного параметра гистограммы
    @Test
    void invalidHistogramParameterReturnsBadRequest() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/property-view/histogram/invalid", String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // Проверяем поиск отеля по городу
    @Test
    void searchHotelsByCityReturnsOk() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/property-view/search?city=Minsk", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    // Проверяем поиск отеля по бренду
    @Test
    void searchHotelsByBrandReturnsOk() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/property-view/search?brand=Hilton", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    // Проверяем получение гистограммы по брендам
    @Test
    void getHistogramByBrandReturnsOk() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/property-view/histogram/brand", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
}
