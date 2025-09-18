import Repository.BookRepository;
import Repository.CartRepository;
import Repository.UserRepository;
import model.Book;
import model.Cart;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import service.CartService;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class CartServiceTest {

    private CartRepository cartRepository;
    private BookRepository bookRepository;
    private UserRepository userRepository;
    private CartService cartService;

    @BeforeEach
    void setUp() {
        cartRepository = Mockito.mock(CartRepository.class);
        bookRepository = Mockito.mock(BookRepository.class);
        userRepository = Mockito.mock(UserRepository.class);
        cartService = new CartService(cartRepository, bookRepository, userRepository);
    }

    @Test
    void testCreateCartWithLoggedInUser() {
        User user = User.builder().id(1L).username("tuhoang").isLoggedIn(true).build();
        Cart cart = Cart.builder().id(1L).user(user).items(new java.util.ArrayList<>()).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        cartService.createCart(cart);

        verify(cartRepository, times(1)).save(cart);
    }

    @Test
    void testCreateCartWhenUserNotLoggedIn() {
        User user = User.builder().id(1L).username("tuhoang").isLoggedIn(false).build();
        Cart cart = Cart.builder().id(1L).user(user).items(new java.util.ArrayList<>()).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        try {
            cartService.createCart(cart);
        } catch (Exception e) {
            assertThat(e, instanceOf(IllegalStateException.class));
        }

        verify(cartRepository, never()).save(any());
    }

    @Test
    void testAddBookToCartWhenLoggedIn() {
        User user = User.builder().id(1L).isLoggedIn(true).build();
        Cart cart = Cart.builder().id(1L).user(user).items(new java.util.ArrayList<>()).build();
        Book book = Book.builder().id(10L).title("Java").stockQuantity(5).build();

        when(cartRepository.findById(1L)).thenReturn(Optional.of(cart));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(10)).thenReturn(book);

        cartService.addBookToCart(1L, 10L, 3);

        assertThat(cart.getItems(), hasSize(1));
        assertThat(cart.getItems().get(0).getQuantity(), is(3));
        verify(cartRepository, times(1)).update(cart);
    }

    @Test
    void testAddBookToCartWhenUserNotLoggedIn() {
        User user = User.builder().id(1L).isLoggedIn(false).build();
        Cart cart = Cart.builder().id(1L).user(user).items(new java.util.ArrayList<>()).build();
        Book book = Book.builder().id(10L).title("Spring").stockQuantity(5).build();

        when(cartRepository.findById(1L)).thenReturn(Optional.of(cart));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(10)).thenReturn(book);

        try {
            cartService.addBookToCart(1L, 10L, 2);
        } catch (Exception e) {
            assertThat(e, instanceOf(IllegalStateException.class));
        }

        verify(cartRepository, never()).update(any());
    }
}
