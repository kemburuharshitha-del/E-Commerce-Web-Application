// ============================================================
// LoginRequest.java
// ============================================================
package com.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    @NotBlank private String username;
    @NotBlank private String password;
}


// ============================================================
// RegisterRequest.java
// ============================================================
package com.ecommerce.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    @NotBlank @Size(min = 3, max = 50) private String username;
    @NotBlank @Email private String email;
    @NotBlank @Size(min = 6, max = 100) private String password;
    private String fullName;
}


// ============================================================
// CartRequest.java
// ============================================================
package com.ecommerce.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartRequest {
    private Long productId;
    private Integer quantity;
}


// ============================================================
// CheckoutRequest.java
// ============================================================
package com.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutRequest {
    @NotBlank private String shippingAddress;
    @NotBlank private String paymentMethod;
}
