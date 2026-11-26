package com.propertyview.repository;

import com.propertyview.entity.Hotel;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HotelSpecification {

    public static Specification<Hotel> search(
            String name,
            String brand,
            String city,
            String country,
            String amenities) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (name != null && !name.isBlank()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")),
                        "%" + name.toLowerCase(Locale.ROOT) + "%"
                ));
            }

            if (brand != null && !brand.isBlank()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("brand")),
                        "%" + brand.toLowerCase(Locale.ROOT) + "%"
                ));
            }

            if (city != null && !city.isBlank()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("address").get("city")),
                        "%" + city.toLowerCase(Locale.ROOT) + "%"
                ));
            }

            if (country != null && !country.isBlank()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("address").get("country")),
                        "%" + country.toLowerCase(Locale.ROOT) + "%"
                ));
            }

            if (amenities != null && !amenities.isBlank()) {
                Join<Hotel, String> amenitiesJoin =
                        root.join("amenities", JoinType.INNER);

                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.lower(amenitiesJoin),
                        amenities.trim().toLowerCase(Locale.ROOT)
                ));

                query.distinct(true);
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
