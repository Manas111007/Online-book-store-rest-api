package com.bookstore.controller;
import com.bookstore.dto.OrderDTO;
import com.bookstore.dto.UpdateStatusRequest;
import com.bookstore.service.OrderService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequiredArgsConstructor @Tag(name = "Orders")
public class OrderController {
    private final OrderService orderService;
    @PostMapping("/api/orders") public ResponseEntity<OrderDTO> placeOrder(Authentication authentication) { return new ResponseEntity<>(orderService.placeOrder(authentication.getName()), HttpStatus.CREATED); }
    @GetMapping("/api/orders") public ResponseEntity<List<OrderDTO>> getMyOrders(Authentication authentication) { return ResponseEntity.ok(orderService.getMyOrders(authentication.getName())); }
    @GetMapping("/api/orders/{id}") public ResponseEntity<OrderDTO> getOrderById(@PathVariable Long id, Authentication authentication) { return ResponseEntity.ok(orderService.getOrderById(id, authentication.getName())); }
    @PutMapping("/api/orders/{id}/status") public ResponseEntity<OrderDTO> updateOrderStatus(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest request) { return ResponseEntity.ok(orderService.updateOrderStatus(id, request.getStatus())); }
    @GetMapping("/api/admin/orders") public ResponseEntity<List<OrderDTO>> getAllOrders() { return ResponseEntity.ok(orderService.getAllOrders()); }
}