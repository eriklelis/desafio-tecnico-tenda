package com.br.desafio_tecnico_tenda.model;

import com.br.desafio_tecnico_tenda.exception.exception.BusinessException;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.regex.Pattern;

@Entity
@Table(name = "coupons")
@Getter
@Setter
@NoArgsConstructor
public class Coupon {

    private static final BigDecimal MIN_DISCOUNT_VALUE = new BigDecimal("0.5");
    private static final int CODE_LENGTH = 6;
    private static final Pattern SPECIAL_CHARS_PATTERN = Pattern.compile("[^a-zA-Z0-9]");

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 6)
    private String code;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal discountValue;

    @Column(nullable = false)
    private LocalDateTime expirationDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CouponStatus status = CouponStatus.ACTIVE;

    @Column(nullable = false)
    private boolean published = false;

    @Column(nullable = false)
    private boolean redeemed = false;

    @Column(nullable = false)
    private boolean deleted = false;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime deletedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public static Coupon create(String code, String description, BigDecimal discountValue,
                                LocalDateTime expirationDate, Boolean published) {
        String sanitizedCode = sanitizeCode(code);
        validateDiscountValue(discountValue);
        validateExpirationDate(expirationDate);

        Coupon coupon = new Coupon();
        coupon.setCode(sanitizedCode);
        coupon.setDescription(description);
        coupon.setDiscountValue(discountValue);
        coupon.setExpirationDate(expirationDate);
        coupon.setStatus(CouponStatus.ACTIVE);
        coupon.setPublished(published != null && published);
        coupon.setRedeemed(false);
        coupon.setDeleted(false);

        return coupon;
    }

    public void delete() {
        if (this.deleted) {
            throw new BusinessException("Coupon with id " + this.id + " has already been deleted");
        }
        this.deleted = true;
        this.deletedAt = LocalDateTime.now();
        this.status = CouponStatus.INACTIVE;
    }

    public static void validateDiscountValue(BigDecimal discountValue) {
        if (discountValue == null) {
            throw new BusinessException("Discount value cannot be null");
        }
        if (discountValue.compareTo(MIN_DISCOUNT_VALUE) < 0) {
            throw new BusinessException("Discount value must be at least " + MIN_DISCOUNT_VALUE);
        }
    }

    public static void validateExpirationDate(LocalDateTime expirationDate) {
        if (expirationDate == null) {
            throw new BusinessException("Expiration date cannot be null");
        }
        if (expirationDate.isBefore(LocalDateTime.now())) {
            throw new BusinessException("Expiration date cannot be in the past");
        }
    }

    public static String sanitizeCode(String code) {
        if (code == null || code.isBlank()) {
            throw new BusinessException("Code cannot be null or blank");
        }

        String sanitized = SPECIAL_CHARS_PATTERN.matcher(code).replaceAll("");

        if (sanitized.length() < CODE_LENGTH) {
            throw new BusinessException("Code must have at least " + CODE_LENGTH + " alphanumeric characters after sanitization");
        }

        if (sanitized.length() > CODE_LENGTH) {
            sanitized = sanitized.substring(0, CODE_LENGTH);
        }

        return sanitized.toUpperCase();
    }
}
