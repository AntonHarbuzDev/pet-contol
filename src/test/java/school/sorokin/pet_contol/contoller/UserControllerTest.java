package school.sorokin.pet_contol.contoller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import school.sorokin.pet_contol.model.ErrorResponse;
import school.sorokin.pet_contol.model.User;
import school.sorokin.pet_contol.model.UserDto;
import school.sorokin.pet_contol.model.UserMapper;
import school.sorokin.pet_contol.service.UserService;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserMapper userMapper;

    @MockitoBean
    UserService userService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void create_shouldSuccess_whenValidUserDate() throws Exception {
        UserDto userDto = new UserDto(null, "Name", "Email@gmail.com", 20, null);
        User expectedUser = new User(1L, "Name", "Email@gmail.com", 20, new ArrayList<>());
        String userJson = objectMapper.writeValueAsString(userDto);

        when(userService.create(userDto)).thenReturn(expectedUser);

        String actualUserJson = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson))
                .andExpect(status().is(201))
                .andReturn()
                .getResponse()
                .getContentAsString();

        User actualUser = objectMapper.readValue(actualUserJson, User.class);
        assertEquals(expectedUser, actualUser);
    }

    @Test
    void create_shouldReturnException_whenNoValidName() throws Exception {
        UserDto userDto = new UserDto(null, " ", "Email@gmail.com", 20, null);
        String userJson = objectMapper.writeValueAsString(userDto);
        String expectedMessage = "Error validation";

        String actualJson = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson))
                .andExpect(status().is(400))
                .andReturn()
                .getResponse()
                .getContentAsString();

        ErrorResponse actualError = objectMapper.readValue(actualJson, ErrorResponse.class);
        assertEquals(expectedMessage, actualError.getMessage());
    }

    @Test
    void getAll_shouldReturnListUsers() throws Exception {
        User user1 = new User(1L, "Name1", "Email@gmail.com", 20, new ArrayList<>());
        User user2 = new User(2L, "Name2", "Email@gmail.com", 20, new ArrayList<>());
        List<User> expected = List.of(user1, user2);

        when(userService.getAll()).thenReturn(expected);

        String actualJson = mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<User> actual = objectMapper.readValue(actualJson, new TypeReference<List<User>>() {});
        assertEquals(expected, actual);
    }

    @Test
    void getById_shouldReturnUser_whenIdUserExist() throws Exception {
        User user2 = new User(2L, "Name2", "Email@gmail.com", 20, new ArrayList<>());

        when(userService.getById(user2.getId())).thenReturn(user2);

        String actualJson = mockMvc.perform(get("/users/{id}", user2.getId()))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        User actual = objectMapper.readValue(actualJson, User.class);
        assertEquals(user2, actual);
    }

    @Test
        void getById_shouldException_whenIdUserNoFount() throws Exception {
        when(userService.getById(100L)).thenThrow(new NoSuchElementException("User with id = 100 not found"));

        mockMvc.perform(get("/users/{id}", 100))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Entity no found"))
                .andExpect(jsonPath("$.detailedMessage").value("User with id = 100 not found"));
    }

    @Test
    void update_shouldSuccess_whenValidUserDate() throws Exception {
        UserDto userDto = new UserDto(1L, "Name", "Email@gmail.com", 20, new ArrayList<>());
        User expectedUser = new User(1L, "Name", "Email@gmail.com", 20, new ArrayList<>());
        User existingUser = new User(1L, "BadName", "Bad@gmail.com", 10, new ArrayList<>());
        String userJson = objectMapper.writeValueAsString(userDto);

        when(userService.getById(1L)).thenReturn(existingUser);
        when(userService.update(userDto)).thenReturn(expectedUser);

        String actualUserJson = mockMvc.perform(put("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        User actualUser = objectMapper.readValue(actualUserJson, User.class);
        assertEquals(expectedUser, actualUser);
    }

    @Test
    void update_shouldReturnException_whenNoValidEmail() throws Exception {
        UserDto userDto = new UserDto(1L, "Name", "hhh", 20, new ArrayList<>());
        User existingUser = new User(1L, "BadName", "Bad@gmail.com", 10, new ArrayList<>());
        String userJson = objectMapper.writeValueAsString(userDto);
        String expectedMessage = "Error validation";

        when(userService.getById(1L)).thenReturn(existingUser);

        String actualUserJson = mockMvc.perform(put("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson))
                .andExpect(status().is(400))
                .andReturn()
                .getResponse()
                .getContentAsString();

        ErrorResponse actualError = objectMapper.readValue(actualUserJson, ErrorResponse.class);
        assertEquals(expectedMessage, actualError.getMessage());
    }

    @Test
    void delete_shouldSuccess_whenUserExist() throws Exception {
        User existingUser = new User(1L, "BadName", "Bad@gmail.com", 10, new ArrayList<>());

        when(userService.getById(1L)).thenReturn(existingUser);

        mockMvc.perform(delete("/users/{id}", existingUser.getId()))
                .andExpect(status().isOk());

        verify(userService).delete(existingUser);
    }
}