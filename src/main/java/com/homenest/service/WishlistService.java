package com.homenest.service;

import com.homenest.entity.Property;
import com.homenest.entity.User;
import com.homenest.entity.Wishlist;
import com.homenest.repository.PropertyRepository;
import com.homenest.repository.UserRepository;
import com.homenest.repository.WishlistRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;

    public WishlistService(
            WishlistRepository wishlistRepository,
            PropertyRepository propertyRepository,
            UserRepository userRepository) {
        this.wishlistRepository = wishlistRepository;
        this.propertyRepository = propertyRepository;
        this.userRepository = userRepository;
    }

    public Wishlist addToWishlist(Long propertyId, String email) {

        User tenant = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (!"TENANT".equals(tenant.getRole())) {
            throw new RuntimeException(
                    "Only tenants can use wishlist");
        }

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() ->
                        new RuntimeException("Property not found"));

        if (wishlistRepository
                .existsByTenant_EmailAndProperty_PropertyId(
                        email, propertyId)) {
            throw new RuntimeException(
                    "Property already in wishlist");
        }

        Wishlist wishlist = new Wishlist();
        wishlist.setTenant(tenant);
        wishlist.setProperty(property);

        return wishlistRepository.save(wishlist);
    }

    public List<Wishlist> getWishlist(String email) {
        return wishlistRepository.findByTenant_Email(email);
    }

    public void removeFromWishlist(Long propertyId, String email) {

        Wishlist wishlist = wishlistRepository
                .findByTenant_EmailAndProperty_PropertyId(
                        email, propertyId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Wishlist item not found"));

        wishlistRepository.delete(wishlist);
    }
}