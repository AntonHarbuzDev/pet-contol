package school.sorokin.pet_contol.model;

import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class UserMapper {

    private final PetMapper petMapper;

    public UserMapper(PetMapper petMapper) {
        this.petMapper = petMapper;
    }

    public User toUser(UserDto userDto) {
        return new User(
                userDto.getId(),
                userDto.getName(),
                userDto.getEmail(),
                userDto.getAge(),
                userDto.getPets() != null ? userDto.getPets().stream().map(petMapper::toPet).toList() :
                        new ArrayList<>());
    }

    public UserDto toDto(User user) {
        return new UserDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAge(),
                user.getPets().stream().map(petMapper::toDto).toList());
    }
}
