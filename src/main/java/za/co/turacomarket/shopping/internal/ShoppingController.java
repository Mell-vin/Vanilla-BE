package za.co.turacomarket.shopping.internal;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Every call answers with the whole cart and wishlist, so the website stays in step. */
@RestController
@RequestMapping("/api/v1")
class ShoppingController {

    record Quantity(@Valid @jakarta.validation.constraints.NotNull ItemChoice item,
            @Min(1) @Max(CartItem.MAX_QUANTITY) int quantity) {
    }

    private final ShoppingService shopping;

    ShoppingController(ShoppingService shopping) {
        this.shopping = shopping;
    }

    @GetMapping("/shopping")
    @Operation(summary = "The signed-in buyer's cart and wishlist")
    ShoppingView view(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token) {
        return shopping.view(token);
    }

    @PostMapping("/cart/items")
    @Operation(summary = "Add to the cart")
    ShoppingView add(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token,
            @Valid @RequestBody Quantity request) {
        return shopping.addToCart(token, request.item(), request.quantity());
    }

    @PutMapping("/cart/items")
    @Operation(summary = "Change a quantity")
    ShoppingView change(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token,
            @Valid @RequestBody Quantity request) {
        return shopping.changeQuantity(token, request.item(), request.quantity());
    }

    @DeleteMapping("/cart/items")
    ShoppingView remove(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token,
            @RequestParam String store, @RequestParam String product,
            @RequestParam(defaultValue = "") String option) {
        return shopping.removeFromCart(token, new ItemChoice(store, product, option));
    }

    @PostMapping("/wishlist/items")
    ShoppingView save(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token,
            @Valid @RequestBody ItemChoice item) {
        return shopping.save(token, item);
    }

    @DeleteMapping("/wishlist/items")
    ShoppingView unsave(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token,
            @RequestParam String store, @RequestParam String product,
            @RequestParam(defaultValue = "") String option) {
        return shopping.unsave(token, new ItemChoice(store, product, option));
    }

    @PostMapping("/wishlist/items/move-to-cart")
    ShoppingView move(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token,
            @Valid @RequestBody ItemChoice item) {
        return shopping.moveToCart(token, item);
    }
}
