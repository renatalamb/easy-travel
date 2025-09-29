package com.renata.traveleasy.repository;

import com.renata.traveleasy.entity.CarBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarBookingRepository extends JpaRepository<CarBooking, Long> {
    List<CarBooking> findByUserId(Long userId);
}