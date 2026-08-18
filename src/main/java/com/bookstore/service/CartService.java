package com.bookstore.service;
import com.bookstore.dto.CartItemDTO;
import com.bookstore.dto.CartResponseDTO;
import com.bookstore.entity.Book;
import com.bookstore.entity.CartItem;
import com.bookstore.entity.User;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.CartItemRepository;
import com.bookstore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor
public class CartService {
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private User getAuthenticatedUser(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
    public CartResponseDTO getCart(String userEmail) {
        User user = getAuthenticatedUser(userEmail);
        List<CartItem> items = cartItemRepository.findByUser(user);
        List<CartItemDTO> itemDTOs = items.stream().map(item -> CartItemDTO.builder().id(item.getId()).bookId(item.getBook().getId()).bookTitle(item.getBook().getTitle()).author(item.getBook().getAuthor()).price(item.getBook().getPrice()).quantity(item.getQuantity()).subTotal(item.getBook().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))).build()).collect(Collectors.toList());
        BigDecimal grandTotal = itemDTOs.stream().map(CartItemDTO::getSubTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return CartResponseDTO.builder().items(itemDTOs).grandTotal(grandTotal).build();
    }
    public CartItemDTO addToCart(String userEmail, Long bookId, Integer quantity) {
        User user = getAuthenticatedUser(userEmail);
        Book book = bookRepository.findById(bookId).orElseThrow(() -> new ResourceNotFoundException("Book not found"));
        if (book.getStock() < quantity) { throw new IllegalArgumentException("Insufficient stock"); }
        Optional<CartItem> existingItem = cartItemRepository.findByUserAndBook(user, book);
        CartItem cartItem;
        if (existingItem.isPresent()) {
            cartItem = existingItem.get();
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
        } else {
            cartItem = CartItem.builder().user(user).book(book).quantity(quantity).build();
        }
        CartItem saved = cartItemRepository.save(cartItem);
        return CartItemDTO.builder().id(saved.getId()).bookId(book.getId()).bookTitle(book.getTitle()).author(book.getAuthor()).price(book.getPrice()).quantity(saved.getQuantity()).subTotal(book.getPrice().multiply(BigDecimal.valueOf(saved.getQuantity()))).build();
    }
    public CartItemDTO updateCartItem(String userEmail, Long cartItemId, Integer quantity) {
        User user = getAuthenticatedUser(userEmail);
        CartItem item = cartItemRepository.findById(cartItemId).orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        if (!item.getUser().getId().equals(user.getId())) { throw new IllegalArgumentException("Unauthorized"); }
        if (item.getBook().getStock() < quantity) { throw new IllegalArgumentException("Insufficient stock"); }
        item.setQuantity(quantity);
        CartItem updated = cartItemRepository.save(item);
        return CartItemDTO.builder().id(updated.getId()).bookId(updated.getBook().getId()).bookTitle(updated.getBook().getTitle()).author(updated.getBook().getAuthor()).price(updated.getBook().getPrice()).quantity(updated.getQuantity()).subTotal(updated.getBook().getPrice().multiply(BigDecimal.valueOf(updated.getQuantity()))).build();
    }
    public void removeCartItem(String userEmail, Long cartItemId) {
        User user = getAuthenticatedUser(userEmail);
        CartItem item = cartItemRepository.findById(cartItemId).orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        if (!item.getUser().getId().equals(user.getId())) { throw new IllegalArgumentException("Unauthorized"); }
        cartItemRepository.delete(item);
    }
    @Transactional public void clearCart(String userEmail) {
        User user = getAuthenticatedUser(userEmail);
        cartItemRepository.deleteByUser(user);
    }
}