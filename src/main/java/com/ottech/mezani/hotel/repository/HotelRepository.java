package com.ottech.mezani.hotel.repository;

import com.ottech.mezani.hotel.model.Hotel;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface HotelRepository extends JpaRepository<Hotel, UUID> {
  Optional<Hotel> findBySlugAndActiveTrue(String slug);
  boolean existsBySlug(String slug);
}
