package com.hotelsbook.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.hotelsbook.dtos.HotelReviewDTO;
import com.hotelsbook.repositories.ReviewRepository;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    public List<HotelReviewDTO> getAverageCalifications(String hotelIds) {

        List<Object[]> results = reviewRepository.findAverageCalificationsByHotel(hotelIds);

        return results.stream().map(result -> new HotelReviewDTO(
                ((Number) result[1]).longValue(), // hotelId
                ((Number) result[2]).doubleValue() // averageCalification
        )).collect(Collectors.toList());
    }

}
