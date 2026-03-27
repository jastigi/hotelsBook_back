package com.hotelsbook.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hotelsbook.entities.HotelServiceEntity;

public interface HotelServiceRepository extends JpaRepository<HotelServiceEntity, Long> {

    @Query(value = "CALL GetServicesByHotels(:hotelIds)", nativeQuery = true)
    List<Object[]> getServicesByHotels(@Param("hotelIds") String hotelIds);

}
