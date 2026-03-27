package com.hotelsbook.dtos;

public class HotelReviewDTO {

    private Long hotelId;
    private Double averageCalification;

    public HotelReviewDTO(Long hotelId, Double averageCalification) {
        super();
        this.hotelId = hotelId;
        this.averageCalification = averageCalification;
    }

    public Long getHotelId() {
        return hotelId;
    }

    public void setHotelId(Long hotelId) {
        this.hotelId = hotelId;
    }

    public Double getAverageCalification() {
        return averageCalification;
    }

    public void setAverageCalification(Double averageCalification) {
        this.averageCalification = averageCalification;
    }

}
