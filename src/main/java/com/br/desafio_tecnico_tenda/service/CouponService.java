package com.br.desafio_tecnico_tenda.service;

import com.br.desafio_tecnico_tenda.dto.CreateCouponRequest;
import com.br.desafio_tecnico_tenda.dto.CouponResponse;

import java.util.UUID;

public interface CouponService {

    CouponResponse create(CreateCouponRequest request);

    CouponResponse findById(UUID id);

    void delete(UUID id);
}
