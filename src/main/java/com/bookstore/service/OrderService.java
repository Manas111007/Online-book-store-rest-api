package com.bookstore.service;
import com.bookstore.dto.OrderDTO;
import com.bookstore.dto.OrderItemDTO;
import com.bookstore.entity.*;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.CartItemRepository;
import com.bookstore.repository.OrderRepository;
import com.bookstore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    @Transactional public OrderDTO placeOrder(String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        List<CartItem> cartItems = cartItemRepository.findByUser(user);
        if (cartItems.isEmpty()) { throw new IllegalArgumentException("Cart is empty."); }
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        Order order = Order.builder().user(user).status("CONFIRMED").totalAmount(BigDecimal.ZERO).build();
        for (CartItem item : cartItems) {
            Book book = item.getBook();
            if (book.getStock() < item.getQuantity()) { throw new IllegalArgumentException("Insufficient stock for book: " + book.getTitle()); }
            book.setStock(book.getStock() - item.getQuantity());
            bookRepository.save(book);
            BigDecimal lineTotal = book.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            totalAmount = totalAmount.add(lineTotal);
            orderItems.add(OrderItem.builder().order(order).book(book).quantity(item.getQuantity()).price(book.getPrice()).build());
        }
        order.setTotalAmount(totalAmount); order.setItems(orderItems);
        Order savedOrder = orderRepository.save(order);
        cartItemRepository.deleteByUser(user);
        return mapToDTO(savedOrder);
    }
    public List<OrderDTO> getMyOrders(String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return orderRepository.findByUserOrderByCreatedAtDesc(user).stream().map(this::mapToDTO).collect(Collectors.toList());
    }
    public OrderDTO getOrderById(Long id, String userEmail) {
        Order order = orderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!user.getRole().equals(Role.ADMIN) && !order.getUser().getId().equals(user.getId())) { throw new IllegalArgumentException("Unauthorized"); }
        return mapToDTO(order);
    }
    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc().stream().map(this::mapToDTO).collect(Collectors.toList());
    }
    public OrderDTO updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        order.setStatus(status.toUpperCase());
        return mapToDTO(orderRepository.save(order));
    }
    private OrderDTO mapToDTO(Order order) {
        List<OrderItemDTO> itemDTOs = order.getItems().stream().map(item -> OrderItemDTO.builder().bookId(item.getBook().getId()).bookTitle(item.getBook().getTitle()).quantity(item.getQuantity()).price(item.getPrice()).subTotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))).build()).collect(Collectors.toList());
        return OrderDTO.builder().id(order.getId()).userId(order.getUser().getId()).userEmail(order.getUser().getEmail()).totalAmount(order.getTotalAmount()).status(order.getStatus()).createdAt(order.getCreatedAt()).items(itemDTOs).build();
    }
}