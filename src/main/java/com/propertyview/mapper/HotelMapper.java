package com.propertyview.mapper;

import com.propertyview.dto.*;
import com.propertyview.entity.*;
import org.springframework.stereotype.Component;

@Component
public class HotelMapper {

    // Преобразование отеля в краткую информацию
    public HotelSummaryDto toSummaryDto(Hotel hotel) {
        HotelSummaryDto dto = new HotelSummaryDto();

        dto.setId(hotel.getId());
        dto.setName(hotel.getName());
        dto.setDescription(hotel.getDescription());

        if (hotel.getAddress() != null) {
            Address address = hotel.getAddress();

            String fullAddress = String.join(", ",
                    address.getHouseNumber() == null ? "" : address.getHouseNumber().toString(),
                    address.getStreet() == null ? "" : address.getStreet(),
                    address.getCity() == null ? "" : address.getCity(),
                    address.getCountry() == null ? "" : address.getCountry(),
                    address.getPostCode() == null ? "" : address.getPostCode()
            );

            dto.setAddress(fullAddress.replaceAll("(^,\\s*|,\\s*,|,\\s*$)", ""));
        }

        if (hotel.getContacts() != null) {
            dto.setPhone(hotel.getContacts().getPhone());
        }

        return dto;
    }

    // Преобразование отеля в подробную информацию
    public HotelDetailsDto toDetailsDto(Hotel hotel) {
        HotelDetailsDto dto = new HotelDetailsDto();

        dto.setId(hotel.getId());
        dto.setName(hotel.getName());
        dto.setDescription(hotel.getDescription());
        dto.setBrand(hotel.getBrand());

        if (hotel.getAddress() != null) {
            AddressDto addressDto = new AddressDto();
            addressDto.setHouseNumber(hotel.getAddress().getHouseNumber());
            addressDto.setStreet(hotel.getAddress().getStreet());
            addressDto.setCity(hotel.getAddress().getCity());
            addressDto.setCountry(hotel.getAddress().getCountry());
            addressDto.setPostCode(hotel.getAddress().getPostCode());
            dto.setAddress(addressDto);
        }

        if (hotel.getContacts() != null) {
            ContactsDto contactsDto = new ContactsDto();
            contactsDto.setPhone(hotel.getContacts().getPhone());
            contactsDto.setEmail(hotel.getContacts().getEmail());
            dto.setContacts(contactsDto);
        }

        if (hotel.getArrivalTime() != null) {
            ArrivalTimeDto arrivalTimeDto = new ArrivalTimeDto();
            arrivalTimeDto.setCheckIn(hotel.getArrivalTime().getCheckIn());
            arrivalTimeDto.setCheckOut(hotel.getArrivalTime().getCheckOut());
            dto.setArrivalTime(arrivalTimeDto);
        }

        dto.setAmenities(new java.util.ArrayList<>(hotel.getAmenities()));

        return dto;
    }

    // Преобразование запроса создания в сущность
    public Hotel toEntity(CreateHotelRequest request) {
        Hotel hotel = new Hotel();

        hotel.setName(request.getName());
        hotel.setDescription(request.getDescription());
        hotel.setBrand(request.getBrand());

        Address address = new Address();
        address.setHouseNumber(request.getAddress().getHouseNumber());
        address.setStreet(request.getAddress().getStreet());
        address.setCity(request.getAddress().getCity());
        address.setCountry(request.getAddress().getCountry());
        address.setPostCode(request.getAddress().getPostCode());
        hotel.setAddress(address);

        Contacts contacts = new Contacts();
        contacts.setPhone(request.getContacts().getPhone());
        contacts.setEmail(request.getContacts().getEmail());
        hotel.setContacts(contacts);

        ArrivalTime arrivalTime = new ArrivalTime();
        arrivalTime.setCheckIn(request.getArrivalTime().getCheckIn());
        arrivalTime.setCheckOut(request.getArrivalTime().getCheckOut());
        hotel.setArrivalTime(arrivalTime);

        return hotel;
    }
}
