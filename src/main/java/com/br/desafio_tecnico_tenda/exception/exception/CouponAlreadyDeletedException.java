package com.br.desafio_tecnico_tenda.exception.exception;

import java.util.UUID;

public class CouponAlreadyDeletedException extends BusinessException {

    public CouponAlreadyDeletedException(UUID id) {
        super("Coupon with id " + id + " has already been deleted");
    }
}
