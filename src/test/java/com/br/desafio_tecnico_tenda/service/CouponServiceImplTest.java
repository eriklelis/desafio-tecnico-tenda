package com.br.desafio_tecnico_tenda.service;

import com.br.desafio_tecnico_tenda.dto.CreateCouponRequest;
import com.br.desafio_tecnico_tenda.dto.CouponResponse;
import com.br.desafio_tecnico_tenda.exception.exception.BusinessException;
import com.br.desafio_tecnico_tenda.exception.exception.CouponNotFoundException;
import com.br.desafio_tecnico_tenda.model.Coupon;
import com.br.desafio_tecnico_tenda.model.CouponStatus;
import com.br.desafio_tecnico_tenda.repository.CouponRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CouponServiceImplTest {

    @Mock
    private CouponRepository couponRepository;

    @InjectMocks
    private CouponServiceImpl couponService;

    private CreateCouponRequest createCouponRequest;
    private Coupon coupon;
    private UUID couponId;

    @BeforeEach
    void setUp() {
        couponId = UUID.randomUUID();
        
        createCouponRequest = CreateCouponRequest.builder()
                .code("ABC123")
                .description("Test coupon")
                .discountValue(new BigDecimal("10.00"))
                .expirationDate(LocalDateTime.now().plusDays(30))
                .published(false)
                .build();

        coupon = new Coupon();
        coupon.setId(couponId);
        coupon.setCode("ABC123");
        coupon.setDescription("Test coupon");
        coupon.setDiscountValue(new BigDecimal("10.00"));
        coupon.setExpirationDate(LocalDateTime.now().plusDays(30));
        coupon.setStatus(CouponStatus.ACTIVE);
        coupon.setPublished(false);
        coupon.setRedeemed(false);
        coupon.setDeleted(false);
        coupon.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void shouldCreateCouponSuccessfully() {
        when(couponRepository.existsByCodeAndDeletedFalse(anyString())).thenReturn(false);
        when(couponRepository.save(any(Coupon.class))).thenReturn(coupon);

        CouponResponse response = couponService.create(createCouponRequest);

        assertNotNull(response);
        assertEquals(coupon.getId(), response.getId());
        assertEquals("ABC123", response.getCode());
        assertEquals("Test coupon", response.getDescription());
        assertEquals(new BigDecimal("10.00"), response.getDiscountValue());
        assertFalse(response.isPublished());
        
        verify(couponRepository).existsByCodeAndDeletedFalse("ABC123");
        verify(couponRepository).save(any(Coupon.class));
    }

    @Test
    void shouldSanitizeCodeWithSpecialCharacters() {
        createCouponRequest.setCode("A@B#C$1!2@3");
        when(couponRepository.existsByCodeAndDeletedFalse(anyString())).thenReturn(false);
        when(couponRepository.save(any(Coupon.class))).thenAnswer(invocation -> {
            Coupon saved = invocation.getArgument(0);
            saved.setId(couponId);
            saved.setCreatedAt(LocalDateTime.now());
            return saved;
        });

        CouponResponse response = couponService.create(createCouponRequest);

        assertNotNull(response);
        verify(couponRepository).existsByCodeAndDeletedFalse("ABC123");
        verify(couponRepository).save(argThat(c -> c.getCode().equals("ABC123")));
    }

    @Test
    void shouldTruncateCodeToSixCharacters() {
        createCouponRequest.setCode("ABCDEFGHIJ");
        when(couponRepository.existsByCodeAndDeletedFalse(anyString())).thenReturn(false);
        when(couponRepository.save(any(Coupon.class))).thenAnswer(invocation -> {
            Coupon saved = invocation.getArgument(0);
            saved.setId(couponId);
            saved.setCreatedAt(LocalDateTime.now());
            return saved;
        });

        CouponResponse response = couponService.create(createCouponRequest);

        assertNotNull(response);
        verify(couponRepository).existsByCodeAndDeletedFalse("ABCDEF");
        verify(couponRepository).save(argThat(c -> c.getCode().equals("ABCDEF")));
    }

    @Test
    void shouldThrowExceptionWhenCodeAlreadyExists() {
        when(couponRepository.existsByCodeAndDeletedFalse("ABC123")).thenReturn(true);

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> couponService.create(createCouponRequest));

        assertEquals("Coupon code already exists: ABC123", exception.getMessage());
        verify(couponRepository, never()).save(any(Coupon.class));
    }

    @Test
    void shouldThrowExceptionWhenDiscountValueIsLessThanMinimum() {
        createCouponRequest.setDiscountValue(new BigDecimal("0.4"));

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> couponService.create(createCouponRequest));

        assertEquals("Discount value must be at least 0.5", exception.getMessage());
        verify(couponRepository, never()).save(any(Coupon.class));
    }

    @Test
    void shouldThrowExceptionWhenExpirationDateIsInThePast() {
        createCouponRequest.setExpirationDate(LocalDateTime.now().minusDays(1));

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> couponService.create(createCouponRequest));

        assertEquals("Expiration date cannot be in the past", exception.getMessage());
        verify(couponRepository, never()).save(any(Coupon.class));
    }

    @Test
    void shouldCreateCouponAsPublished() {
        createCouponRequest.setPublished(true);
        when(couponRepository.existsByCodeAndDeletedFalse(anyString())).thenReturn(false);
        when(couponRepository.save(any(Coupon.class))).thenAnswer(invocation -> {
            Coupon saved = invocation.getArgument(0);
            saved.setId(couponId);
            saved.setCreatedAt(LocalDateTime.now());
            return saved;
        });

        CouponResponse response = couponService.create(createCouponRequest);

        assertTrue(response.isPublished());
        verify(couponRepository).save(argThat(c -> c.isPublished()));
    }

    @Test
    void shouldDeleteCouponSuccessfully() {
        when(couponRepository.findByIdAndDeletedFalse(couponId)).thenReturn(Optional.of(coupon));
        when(couponRepository.save(any(Coupon.class))).thenReturn(coupon);

        assertDoesNotThrow(() -> couponService.delete(couponId));

        verify(couponRepository).findByIdAndDeletedFalse(couponId);
        verify(couponRepository).save(argThat(c -> 
            c.isDeleted() && c.getDeletedAt() != null
        ));
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentCoupon() {
        when(couponRepository.findByIdAndDeletedFalse(couponId)).thenReturn(Optional.empty());

        CouponNotFoundException exception = assertThrows(CouponNotFoundException.class, 
            () -> couponService.delete(couponId));

        assertEquals("Coupon not found with id: " + couponId, exception.getMessage());
        verify(couponRepository, never()).save(any(Coupon.class));
    }

    @Test
    void shouldThrowExceptionWhenDeletingAlreadyDeletedCoupon() {
        coupon.setDeleted(true);
        coupon.setDeletedAt(LocalDateTime.now());
        when(couponRepository.findByIdAndDeletedFalse(couponId)).thenReturn(Optional.empty());

        CouponNotFoundException exception = assertThrows(CouponNotFoundException.class, 
            () -> couponService.delete(couponId));

        assertEquals("Coupon not found with id: " + couponId, exception.getMessage());
        verify(couponRepository, never()).save(any(Coupon.class));
    }

    @Test
    void shouldThrowBusinessExceptionWhenTryingToDeleteAlreadyDeletedCoupon() {
        coupon.setDeleted(true);
        coupon.setDeletedAt(LocalDateTime.now());
        when(couponRepository.findByIdAndDeletedFalse(couponId)).thenReturn(Optional.of(coupon));

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> couponService.delete(couponId));

        assertTrue(exception.getMessage().contains("has already been deleted"));
        verify(couponRepository, never()).save(any(Coupon.class));
    }

    @Test
    void shouldThrowExceptionWhenCodeIsNull() {
        createCouponRequest.setCode(null);

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> couponService.create(createCouponRequest));

        assertTrue(exception.getMessage().contains("Code cannot be null"));
        verify(couponRepository, never()).save(any(Coupon.class));
    }

    @Test
    void shouldThrowExceptionWhenCodeHasLessThanSixAlphanumericCharacters() {
        createCouponRequest.setCode("ABC");

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> couponService.create(createCouponRequest));

        assertTrue(exception.getMessage().contains("Code must have at least 6 alphanumeric characters"));
        verify(couponRepository, never()).save(any(Coupon.class));
    }

    @Test
    void shouldAcceptMinimumDiscountValue() {
        createCouponRequest.setDiscountValue(new BigDecimal("0.5"));
        when(couponRepository.existsByCodeAndDeletedFalse(anyString())).thenReturn(false);
        when(couponRepository.save(any(Coupon.class))).thenAnswer(invocation -> {
            Coupon saved = invocation.getArgument(0);
            saved.setId(couponId);
            saved.setCreatedAt(LocalDateTime.now());
            return saved;
        });

        assertDoesNotThrow(() -> couponService.create(createCouponRequest));
        verify(couponRepository).save(any(Coupon.class));
    }

    @Test
    void shouldAcceptTodayAsExpirationDate() {
        createCouponRequest.setExpirationDate(LocalDateTime.now().plusHours(5));
        when(couponRepository.existsByCodeAndDeletedFalse(anyString())).thenReturn(false);
        when(couponRepository.save(any(Coupon.class))).thenAnswer(invocation -> {
            Coupon saved = invocation.getArgument(0);
            saved.setId(couponId);
            saved.setCreatedAt(LocalDateTime.now());
            return saved;
        });

        assertDoesNotThrow(() -> couponService.create(createCouponRequest));
        verify(couponRepository).save(any(Coupon.class));
    }

    @Test
    void shouldFindCouponById() {
        when(couponRepository.findByIdAndDeletedFalse(couponId)).thenReturn(Optional.of(coupon));

        CouponResponse response = couponService.findById(couponId);

        assertNotNull(response);
        assertEquals(coupon.getId(), response.getId());
        assertEquals("ABC123", response.getCode());
        assertEquals(CouponStatus.ACTIVE, response.getStatus());
        assertFalse(response.isRedeemed());
        verify(couponRepository).findByIdAndDeletedFalse(couponId);
    }

    @Test
    void shouldThrowExceptionWhenFindingNonExistentCoupon() {
        when(couponRepository.findByIdAndDeletedFalse(couponId)).thenReturn(Optional.empty());

        CouponNotFoundException exception = assertThrows(CouponNotFoundException.class, 
            () -> couponService.findById(couponId));

        assertEquals("Coupon not found with id: " + couponId, exception.getMessage());
    }
}
