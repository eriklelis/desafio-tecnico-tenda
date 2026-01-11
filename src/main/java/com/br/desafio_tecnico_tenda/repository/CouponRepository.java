package com.br.desafio_tecnico_tenda.repository;

import com.br.desafio_tecnico_tenda.model.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, UUID> {

    Optional<Coupon> findByIdAndDeletedFalse(UUID id);

    boolean existsByCodeAndDeletedFalse(String code);
}
