package com.hotelsbook.services;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.hotelsbook.dtos.HotelAvailableDTO;
import com.hotelsbook.dtos.HotelReviewDTO;
import com.hotelsbook.dtos.HotelServicesDTO;
import com.hotelsbook.dtos.ServiceDTO;
import com.hotelsbook.entities.HotelAvailable;
import com.hotelsbook.models.ServiceResponse;
import com.hotelsbook.repositories.HotelServiceRepository;
import com.hotelsbook.repositories.HotelRepository;

@Service
public class HotelService {

    @Autowired
    private HotelServiceRepository repository;

    @Autowired
    private HotelServiceClient hotelServiceClient;

    @Autowired
    private HotelReviewClient hotelReviewClient;

    @Autowired
    private HotelRepository hotelRepository;

    private static final Logger logger = LoggerFactory.getLogger(HotelService.class);

    public List<HotelServicesDTO> getServicesByHotels(String hotelIds) {
        logger.info(hotelIds);

        List<Object[]> results = repository.getServicesByHotels(hotelIds);

        Map<Long, HotelServicesDTO> hotelServicesMap = new LinkedHashMap<>();

        for (Object[] row : results) {
            Long hotelId = ((Number) row[0]).longValue();
            String hotelName = (String) row[1];
            String serviceName = (String) row[2];
            Long serviceId = ((Number) row[3]).longValue();

            HotelServicesDTO hotelServices = hotelServicesMap.getOrDefault(hotelId,
                    new HotelServicesDTO(hotelId, hotelName, new ArrayList<>()));

            hotelServices.getServices().add(new ServiceResponse(serviceId, serviceName));
            hotelServicesMap.put(hotelId, hotelServices);
        }

        return new ArrayList<>(hotelServicesMap.values());
    }

    @Value("${server.url}")
    private String serverUrl;

    public List<HotelAvailableDTO> getAvailableHotelsWithServicesAndReviews(Date startDate, Date endDate,
            Integer cityId) {
        // Paso 1: Obtener hoteles disponibles
        List<HotelAvailable> availableHotels = hotelRepository.findAvailableHotelsByCity(startDate, endDate, cityId);

        if (availableHotels.isEmpty()) {
            List<HotelAvailableDTO> dto = new ArrayList<>();
            return new ArrayList<>(dto);
        } else {
            // Paso 2: Obtener los IDs de los hoteles
            List<Long> hotelIds = availableHotels.stream().map(HotelAvailable::getId).distinct().collect(Collectors.toList());

            // Paso 3: Consumir el microservicio de servicios de hotel
            List<HotelServicesDTO> hotelServices = new ArrayList<>();
            try {
                hotelServices = hotelServiceClient.getHotelServices(hotelIds);
            } catch (Exception e) {
                logger.error("No se pudo conectar con el microservicio de servicios", e);
            }

            // Paso 4: Consumir el microservicio de reviews de hotel
            List<HotelReviewDTO> hotelReviews = new ArrayList<>();
            try {
                hotelReviews = hotelReviewClient.getHotelReviews(hotelIds);
            } catch (Exception e) {
                logger.error("No se pudo conectar con el microservicio de reviews", e);
            }

            // Paso 5: Combinar los resultados de servicios y reviews
            Map<Long, List<ServiceDTO>> servicesByHotelId = hotelServices.stream()
                    .collect(Collectors.toMap(HotelServicesDTO::getHotelId,
                            hotel -> hotel.getServices().stream()
                                    .map(sr -> new ServiceDTO(sr.getServiceId(), sr.getServiceName()))
                                    .collect(Collectors.toList()), (v1, v2) -> v1));

            Map<Long, Double> reviewsByHotelId = hotelReviews.stream()
                    .collect(Collectors.toMap(HotelReviewDTO::getHotelId, HotelReviewDTO::getAverageCalification, (v1, v2) -> v1));

            // Paso 6: Agrupar y mapear los resultados
            return availableHotels.stream().map(hotel -> {
                String imageUrl = serverUrl + "/images/" + hotel.getPicture();
                hotel.setPicture(imageUrl);
                HotelAvailableDTO dto = new HotelAvailableDTO(hotel);
                dto.setServices(servicesByHotelId.getOrDefault(hotel.getId(), Collections.emptyList()));
                dto.setAverageCalification(reviewsByHotelId.getOrDefault(hotel.getId(), null));
                return dto;
            }).collect(Collectors.toList());
        }
    }

}
