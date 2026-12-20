package com.shop.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 주문 생성 요청.
 */
public record CreateCartOrderRequest(
        @NotEmpty(message = "주문 장바구니 항목을 선택해주세요.")
        @Valid
        List<Long> carteItemIds,

        @NotBlank(message = "우편번호는 필수입니다.")
        String zipCode,

        @NotBlank(message = "주소는 필수입니다.")
        String address,

        @NotBlank(message = "주문자 이름은 필수입니다.")
        String receiverName,

        @NotBlank(message = "주문자 번호는 필수입니다.")
        String receiverPhone,

        String memo
) {
//    public record OrderItemRequest(
//            @NotNull(message = "상품 ID는 필수입니다")
//            Long productId,
//
//            @NotNull(message = "SKU ID는 필수입니다")  // ★ 추가
//            Long skuId,
//
//            @NotNull
//            @Min(value = 1, message = "수량은 1 이상이어야 합니다")
//            Integer quantity
//    ) {}
}
