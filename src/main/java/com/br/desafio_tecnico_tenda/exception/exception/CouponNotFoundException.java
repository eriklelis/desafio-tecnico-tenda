package com.br.desafio_tecnico_tenda.exception.exception;

import java.util.UUID;

public class CouponNotFoundException extends BusinessException {

    public CouponNotFoundException(UUID id) {
        super("Coupon not found with id: " + id);
    }
}
