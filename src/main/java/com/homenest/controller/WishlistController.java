package com.homenest.controller;

import com.homenest.entity.Wishlist;
import com.homenest.service.WishlistService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tenant/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @PostMapping("/{propertyId}")
    public ResponseEntity<Wishlist> addToWishlist(
            @PathVariable Long propertyId,
            Authentication authentication) {

        return ResponseEntity.ok(
                wishlistService.addToWishlist(
                        propertyId,
                        authentication.getName()
                )
        );
    }

    @GetMapping
    public ResponseEntity<List<Wishlist>> getWishlist(
            Authentication authentication) {

        return ResponseEntity.ok(
                wishlistService.getWishlist(
                        authentication.getName()
                )
        );
    }

    @DeleteMapping("/{propertyId}")
    public ResponseEntity<String> removeFromWishlist(
            @PathVariable Long propertyId,
            Authentication authentication) {

        wishlistService.removeFromWishlist(
                propertyId,
                authentication.getName()
        );

        return ResponseEntity.ok(
                "Property removed from wishlist"
        );
    }
}