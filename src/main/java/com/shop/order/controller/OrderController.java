package com.shop.order.controller;

import com.shop.global.response.CommonResponse;
import com.shop.order.domain.Order;
import com.shop.order.dto.CreateCartOrderRequest;
import com.shop.order.dto.CreateOrderRequest;
import com.shop.order.dto.OrderDetailResponse;
import com.shop.order.dto.OrderResponse;
import com.shop.order.service.OrderService;
import com.shop.global.security.jwt.AuthPrincipal;
import io.micrometer.core.annotation.Counted;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "주문", description = "회원 주문 API")
@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "회원 주문 생성", description = "로그인한 회원의 주문을 생성한다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "주문 생성 성공"),
            @ApiResponse(responseCode = "400", description = "재고 부족 / 입력값 오류"),
            @ApiResponse(responseCode = "404", description = "상품 또는 SKU 없음")
    })
    @Counted(
            value = "order.member.create",
            description = "회원 주문 생성 요청 수"
    )
    @PostMapping("/me")
    public ResponseEntity<CommonResponse<OrderDetailResponse>> createMemberOrder(
            @AuthenticationPrincipal AuthPrincipal principal,
            @Valid @RequestBody CreateOrderRequest request
    ) {
        return ResponseEntity.status(201)
                .body(CommonResponse.createSuccess(
                        orderService.createOrder(principal.memberId(), request)
                ));
    }

    @Operation(summary = "회원 장바구니 주문 생성", description = "회원의 장바구니에 있는 주문을 생성한다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "주문 생성 성공"),
            @ApiResponse(responseCode = "400", description = "재고 부족 / 입력값 오류"),
            @ApiResponse(responseCode = "404", description = "상품 또는 SKU 없음")
    })
    @PostMapping("/me/from-cart")
    public ResponseEntity<CommonResponse<OrderDetailResponse>> createMemberCartOrder(
            @AuthenticationPrincipal AuthPrincipal principal,
            @Valid @RequestBody CreateCartOrderRequest request
    ) {
        return ResponseEntity.status(201)
                .body(CommonResponse.createSuccess(
                        orderService.createCartOrder(principal.memberId(), request)
                ));
    }

    @Operation(summary = "내 주문 목록", description = "로그인한 회원의 주문 목록을 조회한다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @Counted(
            value = "order.member.search",
            description = "회원 주문 목록 조회 요청 수"
    )
    @GetMapping("/me")
    public ResponseEntity<CommonResponse<Page<OrderResponse>>> getMyOrders(
            @AuthenticationPrincipal AuthPrincipal principal,
            Pageable pageable
    ) {
        Page<OrderResponse> response = orderService.findOrders(principal.memberId(), pageable);
        return ResponseEntity.ok(
                CommonResponse.createSuccess(response)
        );
    }

    @Operation(summary = "내 주문 상세", description = "로그인한 회원의 주문 상세를 조회한다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공"),
            @ApiResponse(responseCode = "404", description = "주문 없음")
    })
    @Counted(
            value = "order.member.detail",
            description = "회원 주문 상세 조회 요청 수"
    )
    @GetMapping("/me/{orderId}")
    public ResponseEntity<CommonResponse<OrderDetailResponse>> getMyOrderDetail(
            @AuthenticationPrincipal AuthPrincipal principal,
            @PathVariable Long orderId
    ) {
        OrderDetailResponse response = orderService.findOrder(principal.memberId(), orderId);

        return ResponseEntity.ok(
                CommonResponse.createSuccess(response)
        );
    }

    @Operation(summary = "내 주문 취소", description = "PENDING 상태의 주문만 취소 가능.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "취소 성공"),
            @ApiResponse(responseCode = "400", description = "취소 불가 상태"),
            @ApiResponse(responseCode = "404", description = "주문 없음")
    })
    @Counted(
            value = "order.member.cancel",
            description = "회원 주문 취소 요청 수"
    )
    @PostMapping("/me/{orderId}/cancel")
    public ResponseEntity<CommonResponse<OrderDetailResponse>> cancelMyOrder(
            @AuthenticationPrincipal AuthPrincipal principal,
            @PathVariable Long orderId
    ) {
        Order order = orderService.cancelOrder(principal.memberId(), orderId);

        return ResponseEntity.ok(
                CommonResponse.createSuccess(OrderDetailResponse.from(order))
        );
    }

}
