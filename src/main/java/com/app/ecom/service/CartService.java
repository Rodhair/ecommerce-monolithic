package com.app.ecom.service;

import com.app.ecom.dto.CartItemRequest;
import com.app.ecom.dto.CartItemResponse;
import com.app.ecom.dto.ItemDto;
import com.app.ecom.model.CartItem;
import com.app.ecom.model.Product;
import com.app.ecom.model.User;
import com.app.ecom.repository.CartItemRepo;
import com.app.ecom.repository.ProductRepo;
import com.app.ecom.repository.UserRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService
{
    private final ProductRepo productRepo;
    private final CartItemRepo cartItemRepo;
    private final UserRepo userRepo;

    public boolean addToCart(String userId, CartItemRequest request)
    {
        //Look for product
        Optional<Product> productOpt = productRepo.findById(request.getProductId());
        if (productOpt.isEmpty()) return false;

        Product product = productOpt.get();
        if(product.getStock() < request.getQuantity()) return false;

        Optional<User> userOpt = userRepo.findById(Long.parseLong(userId));
        if (userOpt.isEmpty()) return false;

        User user = userOpt.get();

        CartItem existingCartItem = cartItemRepo.findByUserAndProduct(user, product);
        if(existingCartItem != null) //if the product already exists in the cart
        {
            //update the qty
            existingCartItem.setQuantity(existingCartItem.getQuantity() + request.getQuantity());
            existingCartItem.setPrice(product.getPrice().multiply(BigDecimal.valueOf(existingCartItem.getQuantity())));
            cartItemRepo.save(existingCartItem);
        }else
        {
            //Create new cart item
            CartItem cartItem = new CartItem();
            cartItem.setUser(user);
            cartItem.setProduct(product);
            cartItem.setQuantity(request.getQuantity());
            cartItem.setPrice(product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
            cartItemRepo.save(cartItem);
        }

        return true;

    }

    public boolean deleteItemFromCart(String userId, Long productId)
    {
        Optional<Product> productOpt = productRepo.findById(productId);
        if (productOpt.isEmpty()) return false;

        Optional<User> userOpt = userRepo.findById(Long.parseLong(userId));
        if (userOpt.isEmpty()) return false;

//        userOpt.flatMap( user ->
//                productOpt.map( product -> {
//                    cartItemRepo.deleteByUserAndProduct(user, product);
//                    return true;
//                })
//        );

        if(productOpt.isPresent() && userOpt.isPresent())
        {
            cartItemRepo.deleteByUserAndProduct(userOpt.get(), productOpt.get());
            return true;
        }
        return false;
    }


    public List<CartItemResponse> fetchAllItems(Long userId)
    {
        Optional<User> userOpt = userRepo.findById(userId);
        return userOpt.map(user -> cartItemRepo.findByUser(user).stream()
                .map(cartItem -> mapToResponse(cartItem, user.getId()))
                .collect(Collectors.toList())).orElse(null);

    }

    public CartItemResponse mapToResponse(CartItem cartItem, Long userId)
    {
        CartItemResponse cartItemResponse = new CartItemResponse();
        ItemDto itemDto = new ItemDto();

        cartItemResponse.setUserId(userId);

        itemDto.setId(cartItem.getProduct().getId());
        itemDto.setName(cartItem.getProduct().getName());
        itemDto.setDescription(cartItem.getProduct().getDescription());
        cartItemResponse.setItem(itemDto);

        cartItemResponse.setQuantity(cartItem.getQuantity());
        cartItemResponse.setPrice(cartItem.getPrice());

        return cartItemResponse;
    }

    public void clearCart(User user)
    {
        cartItemRepo.deleteByUser(user);
    }
}
