package com.propertyview.service;

import com.propertyview.dto.CreateHotelRequest;
import com.propertyview.dto.HotelDetailsDto;
import com.propertyview.dto.HotelSummaryDto;
import com.propertyview.entity.Hotel;
import com.propertyview.exception.ResourceNotFoundException;
import com.propertyview.mapper.HotelMapper;
import com.propertyview.repository.HotelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.propertyview.repository.HotelSpecification;
import org.springframework.data.jpa.domain.Specification;
import java.util.Map;
import java.util.TreeMap;
import java.util.Locale;

import java.util.List;

@Service
public class HotelService {

    private final HotelRepository hotelRepository;
    private final HotelMapper hotelMapper;

    public HotelService(HotelRepository hotelRepository, HotelMapper hotelMapper) {
        this.hotelRepository = hotelRepository;
        this.hotelMapper = hotelMapper;
    }

    // Получение списка всех отелей
    @Transactional(readOnly = true)
    public List<HotelSummaryDto> getAllHotels() {
        return hotelRepository.findAll()
                .stream()
                .map(hotelMapper::toSummaryDto)
                .toList();
    }

    // Получение подробной информации об отеле
    @Transactional(readOnly = true)
    public HotelDetailsDto getHotelById(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Hotel not found with id: " + id));

        return hotelMapper.toDetailsDto(hotel);
    }

    // Создание нового отеля
    @Transactional
    public HotelDetailsDto createHotel(CreateHotelRequest request) {
        Hotel hotel = hotelMapper.toEntity(request);

        Hotel savedHotel = hotelRepository.save(hotel);

        return hotelMapper.toDetailsDto(savedHotel);
    }

    // Добавление удобств к отелю
    @Transactional
    public HotelDetailsDto addAmenities(Long id, List<String> amenities) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Hotel not found with id: " + id));

        for (String amenity : amenities) {
            if (amenity != null && !amenity.isBlank()
                    && !hotel.getAmenities().contains(amenity.trim())) {
                hotel.getAmenities().add(amenity.trim());
            }
        }

        Hotel savedHotel = hotelRepository.save(hotel);

        return hotelMapper.toDetailsDto(savedHotel);
    }

    // Поиск отелей по заданным параметрам
    @Transactional(readOnly = true)
    public List<HotelSummaryDto> searchHotels(
            String name,
            String brand,
            String city,
            String country,
            String amenities) {

        Specification<Hotel> specification =
                HotelSpecification.search(name, brand, city, country, amenities);

        return hotelRepository.findAll(specification)
                .stream()
                .map(hotelMapper::toSummaryDto)
                .toList();
    }


    // Получение статистики отелей по выбранному параметру
    @Transactional(readOnly = true)
    public Map<String, Long> getHistogram(String param) {

        String parameter = param.toLowerCase(Locale.ROOT);

        if (!List.of("brand", "city", "country", "amenities").contains(parameter)) {
            throw new IllegalArgumentException(
                    "Unsupported histogram parameter: " + param
            );
        }

        Map<String, Long> histogram = new TreeMap<>();

        List<Hotel> hotels = hotelRepository.findAll();

        for (Hotel hotel : hotels) {

            switch (parameter) {

                case "brand":
                    addToHistogram(histogram, hotel.getBrand());
                    break;

                case "city":
                    if (hotel.getAddress() != null) {
                        addToHistogram(histogram, hotel.getAddress().getCity());
                    }
                    break;

                case "country":
                    if (hotel.getAddress() != null) {
                        addToHistogram(histogram, hotel.getAddress().getCountry());
                    }
                    break;

                case "amenities":
                    hotel.getAmenities().stream()
                            .distinct()
                            .forEach(amenity ->
                                    addToHistogram(histogram, amenity));
                    break;
            }
        }

        return histogram;
    }

    // Увеличение счётчика для выбранного значения
    private void addToHistogram(Map<String, Long> histogram, String value) {
        if (value != null && !value.isBlank()) {
            histogram.merge(value, 1L, Long::sum);
        }
    }

}
