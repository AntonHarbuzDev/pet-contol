package school.sorokin.pet_contol.service;

import org.springframework.stereotype.Service;
import school.sorokin.pet_contol.model.Pet;
import school.sorokin.pet_contol.model.User;
import school.sorokin.pet_contol.model.UserDto;
import school.sorokin.pet_contol.model.UserMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class UserService {

    Long idCounter = 0L;
    List<User> users = new ArrayList<>();

    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public User create(UserDto userDto) {
        User user = userMapper.toUser(userDto);
        user.setId(++idCounter);
        users.add(user);
        return user;
    }

    public List<User> getAll() {
        return users;
    }

    public User getById(Long id) {
        return users.stream().filter(user -> user.getId().equals(id)).findFirst()
                .orElseThrow(() -> new NoSuchElementException("User with id = " + id + " no found."));
    }

    public User update(UserDto userDto) {
        User user = userMapper.toUser(userDto);
        User existingUser = getById(user.getId());
        existingUser.setName(user.getName());
        existingUser.setEmail(user.getEmail());
        existingUser.setAge(user.getAge());
        return existingUser;
    }

    public void delete(User user) {
        users.remove(user);
    }
}
