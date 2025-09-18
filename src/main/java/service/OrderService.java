package service;

import Repository.BookRepository;
import Repository.OrderRepository;
import Repository.UserRepository;
import model.Book;
import model.Order;
import model.User;

import java.util.List;
import java.util.Optional;

public class OrderService {
    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository,
                        BookRepository bookRepository,
                        UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    public void createOrder(Order order, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!user.isLoggedIn()) {
            throw new IllegalStateException("User must login before ordering");
        }

        Book book = bookRepository.findById(order.getBook().getId().intValue());
        if (book == null) {
            throw new IllegalArgumentException("Book not found");
        }
        if (order.getQuantity() > book.getStockQuantity()) {
            throw new IllegalArgumentException("Not enough stock");
        }

        // giảm stock
        book.setStockQuantity(book.getStockQuantity() - order.getQuantity());
        bookRepository.update(book);

        orderRepository.save(order);
    }

    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    public void cancelOrder(Long orderId, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!user.isLoggedIn()) {
            throw new IllegalStateException("User must login before cancelling order");
        }

        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            Book book = bookRepository.findById(order.getBook().getId().intValue());
            if (book != null) {
                book.setStockQuantity(book.getStockQuantity() + order.getQuantity());
                bookRepository.update(book);
            }
            orderRepository.deleteById(orderId);
        }
    }
}
