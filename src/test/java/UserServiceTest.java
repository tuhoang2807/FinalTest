import Repository.UserRepository;
import model.User;
import enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import service.UserService;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class UserServiceTest {

    private UserRepository userRepository;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = Mockito.mock(UserRepository.class);
        userService = new UserService(userRepository);
    }

    @Test
    void testRegister() {
        User user = User.builder()
                .id(1L)
                .username("tuhoang")
                .password("123")
                .email("tuhoang@example.com")
                .role(Role.USER)
                .build();

        userService.register(user);

        verify(userRepository, times(1)).save(user);
    }

    @Test
    void testGetUserById() {
        User user = User.builder().id(1L).username("tuhoang").build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        Optional<User> result = userService.getUserById(1L);

        assertThat(result.isPresent(), is(true));
        assertThat(result.get().getUsername(), is("tuhoang"));
    }

    @Test
    void testLoginSuccess() {
        User user = User.builder()
                .id(1L)
                .username("tuhoang")
                .password("1234")
                .role(Role.USER)
                .build();

        when(userRepository.findByUsername("tuhoang")).thenReturn(Optional.of(user));

        boolean loggedIn = userService.login("tuhoang", "1234");

        assertThat(loggedIn, is(true));
        assertThat(user.isLoggedIn(), is(true));
        verify(userRepository, times(1)).update(user);
    }

    @Test
    void testLoginFailWrongPassword() {
        User user = User.builder()
                .id(1L)
                .username("tuhoang")
                .password("1234")
                .build();

        when(userRepository.findByUsername("tuhoang")).thenReturn(Optional.of(user));

        boolean loggedIn = userService.login("tuhoang", "wrongpass");

        assertThat(loggedIn, is(false));
        assertThat(user.isLoggedIn(), is(false));
        verify(userRepository, never()).update(user);
    }

    @Test
    void testLogout() {
        User user = User.builder()
                .id(1L)
                .username("tuhoang")
                .password("1234")
                .isLoggedIn(true)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.logout(1L);

        assertThat(user.isLoggedIn(), is(false));
        verify(userRepository, times(1)).update(user);
    }

    @Test
    void testDeleteUser() {
        userService.deleteUser(1L);
        verify(userRepository, times(1)).deleteById(1L);
    }
}
