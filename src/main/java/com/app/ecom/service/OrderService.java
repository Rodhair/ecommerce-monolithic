package com.app.ecom.service;

import com.app.ecom.dto.CartItemResponse;
import com.app.ecom.dto.OrderItemsDTO;
import com.app.ecom.dto.OrderResponse;
import com.app.ecom.model.*;
import com.app.ecom.repository.OrderRepo;
import com.app.ecom.repository.ProductRepo;
import com.app.ecom.repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService
{
    private final CartService cartService;
    private final UserRepo userRepo;
    private final ProductRepo productRepo;
    private final OrderRepo orderRepo;

    public Optional<OrderResponse> createOrder(String userId)
    {
        //Validate for cart items, it should not be empty
        List<CartItemResponse> cartItems = cartService.fetchAllItems(Long.parseLong(userId));
        if (cartItems.isEmpty())
        {
            return Optional.empty();
        }
        //Validate for userId
        Optional<User> userOpt = userRepo.findById(Long.parseLong(userId));
        if(userOpt.isEmpty())
        {
            return Optional.empty();
        }
        User user = userOpt.get();

        //Calculate total price
        BigDecimal totalPrice = cartItems.stream()
                .map(CartItemResponse::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                //Stats at Zero and then begins reducing the elements of the stream by adding them to the Zero

        //Create order
        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setTotalAmount(totalPrice);



        List<OrderItem> orderItems = cartItems.stream()
                .map(item -> {
                    Optional<Product> productOpt = productRepo.findById(item.getItem().getId());
                    Product product = productOpt.orElse(null);

                    return new OrderItem(
                            null,
                            product,
                            item.getQuantity(),
                            item.getPrice(),
                            order
                    );
                        }
                )
        .toList();
        order.setItems(orderItems);
        Order saveOrder = orderRepo.save(order);

        //Clear the cart
        cartService.clearCart(userOpt.get());

        return Optional.of(mapToOrderResponse(saveOrder));

    }

    private OrderResponse mapToOrderResponse(Order order)
    {
        return new OrderResponse(
                order.getId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getItems().stream().map(orderItem -> new OrderItemsDTO(
                        orderItem.getId(),
                        orderItem.getProduct().getId(),
                        orderItem.getQuantity(),
                        orderItem.getPrice()
                )).toList(),
                order.getCreatedAt()
        );
    }
}
