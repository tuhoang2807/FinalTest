package model;

import lombok.*;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cart {
    Long id;
    User user;
    @Builder.Default
    List<CartItem> items = new ArrayList<>();
}
