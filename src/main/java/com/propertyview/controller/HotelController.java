package com.propertyview.controller;

import com.propertyview.dto.CreateHotelRequest;
import com.propertyview.dto.HotelDetailsDto;
import com.propertyview.dto.HotelSummaryDto;
import com.propertyview.service.HotelService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/property-view/hotels")
public class HotelController {

    private final HotelService hotelService;

    public HotelController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    // Получение списка всех отелей
    @GetMapping
    public List<HotelSummaryDto> getAllHotels() {
        return hotelService.getAllHotels();
    }

    // Получение подробной информации об отеле
    @GetMapping("/{id}")
    public HotelDetailsDto getHotelById(@PathVariable Long id) {
        return hotelService.getHotelById(id);
    }

    // Создание нового отеля
    @PostMapping
    public ResponseEntity<HotelDetailsDto> createHotel(
            @Valid @RequestBody CreateHotelRequest request) {

        HotelDetailsDto createdHotel = hotelService.createHotel(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdHotel);
    }

    // Добавление удобств к отелю
    @PostMapping("/{id}/amenities")
    public HotelDetailsDto addAmenities(
            @PathVariable Long id,
            @RequestBody List<String> amenities) {

        return hotelService.addAmenities(id, amenities);
    }
}
