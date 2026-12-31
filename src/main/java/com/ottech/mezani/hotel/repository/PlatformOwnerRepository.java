package com.ottech.mezani.hotel.repository;

import com.ottech.mezani.hotel.model.PlatformOwner;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlatformOwnerRepository extends JpaRepository<PlatformOwner, UUID> {
  Optional<PlatformOwner> findByEmail(String email);
}
