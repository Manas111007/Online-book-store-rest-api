package com.bookstore.controller;
import com.bookstore.dto.CartItemDTO;
import com.bookstore.dto.CartResponseDTO;
import com.bookstore.service.CartService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/cart") @RequiredArgsConstructor @Tag(name = "Cart")
public class CartController {
    private final CartService cartService;
    @GetMapping public ResponseEntity<CartResponseDTO> getCart(Authentication authentication) { return ResponseEntity.ok(cartService.getCart(authentication.getName())); }
    @PostMapping("/add") public ResponseEntity<CartItemDTO> addToCart(Authentication authentication, @Valid @RequestBody CartItemDTO request) { return new ResponseEntity<>(cartService.addToCart(authentication.getName(), request.getBookId(), request.getQuantity()), HttpStatus.CREATED); }
    @PutMapping("/update/{id}") public ResponseEntity<CartItemDTO> updateCartItem(Authentication authentication, @PathVariable Long id, @RequestBody CartItemDTO request) { return ResponseEntity.ok(cartService.updateCartItem(authentication.getName(), id, request.getQuantity())); }
    @DeleteMapping("/remove/{id}") public ResponseEntity<String> removeCartItem(Authentication authentication, @PathVariable Long id) { cartService.removeCartItem(authentication.getName(), id); return ResponseEntity.ok("Item removed"); }
    @DeleteMapping("/clear") public ResponseEntity<String> clearCart(Authentication authentication) { cartService.clearCart(authentication.getName()); return ResponseEntity.ok("Cart cleared"); }
}