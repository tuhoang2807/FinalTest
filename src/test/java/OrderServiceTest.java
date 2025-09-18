import Repository.BookRepository;
import Repository.OrderRepository;
import Repository.UserRepository;
import model.Book;
import model.Order;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import service.OrderService;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class OrderServiceTest {

    private OrderRepository orderRepository;
    private BookRepository bookRepository;
    private UserRepository userRepository;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderRepository = Mockito.mock(OrderRepository.class);
        bookRepository = Mockito.mock(BookRepository.class);
        userRepository = Mockito.mock(UserRepository.class);
        orderService = new OrderService(orderRepository, bookRepository, userRepository);
    }

    @Test
    void testCreateOrderSuccessWithLoggedInUser() {
        User user = User.builder().id(1L).username("tuhoang").isLoggedIn(true).build();
        Book book = Book.builder().id(1L).title("Java").stockQuantity(10).build();
        Order order = Order.builder().id(100L).book(book).quantity(3).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(1)).thenReturn(book);

        orderService.createOrder(order, 1L);

        assertThat(book.getStockQuantity(), is(7)); // tồn kho giảm
        verify(orderRepository, times(1)).save(order);
        verify(bookRepository, times(1)).update(book);
    }

    @Test
    void testCreateOrderFailsWhenUserNotLoggedIn() {
        User user = User.builder().id(1L).username("tuhoang").isLoggedIn(false).build();
        Book book = Book.builder().id(1L).title("Java").stockQuantity(10).build();
        Order order = Order.builder().id(100L).book(book).quantity(3).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        try {
            orderService.createOrder(order, 1L);
        } catch (Exception e) {
            assertThat(e, instanceOf(IllegalStateException.class));
        }

        verify(orderRepository, never()).save(any());
    }

    @Test
    void testCancelOrderWithLoggedInUser() {
        User user = User.builder().id(1L).isLoggedIn(true).build();
        Book book = Book.builder().id(1L).title("Spring").stockQuantity(5).build();
        Order order = Order.builder().id(200L).book(book).quantity(2).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(orderRepository.findById(200L)).thenReturn(Optional.of(order));
        when(bookRepository.findById(1)).thenReturn(book);

        orderService.cancelOrder(200L, 1L);

        assertThat(book.getStockQuantity(), is(7)); // tồn kho hồi lại
        verify(bookRepository, times(1)).update(book);
        verify(orderRepository, times(1)).deleteById(200L);
    }

    @Test
    void testCancelOrderFailsWhenUserNotLoggedIn() {
        User user = User.builder().id(1L).isLoggedIn(false).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        try {
            orderService.cancelOrder(200L, 1L);
        } catch (Exception e) {
            assertThat(e, instanceOf(IllegalStateException.class));
        }

        verify(orderRepository, never()).deleteById(anyLong());
    }

    @Test
    void testGetOrdersByUserId() {
        Book book = Book.builder().id(1L).title("Java").build();
        Order order1 = Order.builder().id(100L).book(book).quantity(1).build();
        Order order2 = Order.builder().id(101L).book(book).quantity(2).build();

        when(orderRepository.findByUserId(1L)).thenReturn(Arrays.asList(order1, order2));

        List<Order> orders = orderService.getOrdersByUserId(1L);

        assertThat(orders, hasSize(2));
        assertThat(orders, contains(order1, order2));
    }
}
