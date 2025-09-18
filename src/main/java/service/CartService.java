package service;

import Repository.BookRepository;
import Repository.CartRepository;
import Repository.UserRepository;
import model.Book;
import model.Cart;
import model.CartItem;
import model.User;

import java.util.Optional;

public class CartService {
    private final CartRepository cartRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public CartService(CartRepository cartRepository, BookRepository bookRepository, UserRepository userRepository) {
        this.cartRepository = cartRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    public void createCart(Cart cart) {
        Long userId = cart.getUser().getId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!user.isLoggedIn()) {
            throw new IllegalStateException("User must login before creating a cart");
        }

        cartRepository.save(cart);
    }

    public Optional<Cart> getCartByUserId(Long userId) {
        return cartRepository.findByUserId(userId);
    }

    public void addBookToCart(Long cartId, Long bookId, int quantity) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found"));

        // check user login
        User user = userRepository.findById(cart.getUser().getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!user.isLoggedIn()) {
            throw new IllegalStateException("User must login before adding to cart");
        }

        Book book = bookRepository.findById(bookId.intValue());
        if (book == null) {
            throw new IllegalArgumentException("Book not found");
        }

        int allowedQuantity = Math.min(quantity, book.getStockQuantity());

        CartItem existingItem = cart.getItems().stream()
                .filter(i -> i.getBook().getId().equals(bookId))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + allowedQuantity);
        } else {
            CartItem newItem = CartItem.builder()
                    .id(System.currentTimeMillis())
                    .book(book)
                    .quantity(allowedQuantity)
                    .build();
            cart.getItems().add(newItem);
        }

        cartRepository.update(cart);
    }

    public void removeBookFromCart(Long cartId, Long bookId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found"));

        cart.getItems().removeIf(item -> item.getBook().getId().equals(bookId));

        cartRepository.update(cart);
    }

    public void clearCart(Long cartId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found"));

        cart.getItems().clear();
        cartRepository.update(cart);
    }
}
