package com.example.financesimulator.repositories;

import com.example.financesimulator.entities.Business;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BusinessRepository extends JpaRepository<Business, Long> {

    @Override
    Optional<Business> findById(Long id);

    Optional<Business> findByNumber(int number);

}
