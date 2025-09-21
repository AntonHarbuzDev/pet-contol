package school.sorokin.pet_contol.service;

import org.springframework.stereotype.Service;
import school.sorokin.pet_contol.model.Pet;
import school.sorokin.pet_contol.model.PetDto;
import school.sorokin.pet_contol.model.PetMapper;
import school.sorokin.pet_contol.model.User;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class PetService {

    private Long idCounter = 0L;

    private final UserService userService;
    private final PetMapper petMapper;

    public PetService(UserService userService, PetMapper petMapper) {
        this.userService = userService;
        this.petMapper = petMapper;
    }

    public Pet create(PetDto petDto) {
        Pet pet = petMapper.toPet(petDto);
        pet.setId(++idCounter);
        userService.getById(pet.getUserId()).getPets().add(pet);
        return pet;
    }

    public Pet getById(Long id) {
        Optional<Pet> pet = userService.getAll().stream().flatMap(u -> u.getPets().stream())
                .filter(p -> p.getId().equals(id)).findFirst();
        return pet.orElseThrow(() -> new NoSuchElementException("Pet with id = " + id + " no found."));
    }

    public List<Pet> getAll() {
        return userService.getAll().stream().flatMap(u -> u.getPets().stream()).toList();
    }

    public Pet update(PetDto petDto) {
        Pet updatedPet = petMapper.toPet(petDto);
        Pet existingPet = getById(updatedPet.getId());
        existingPet.setName(updatedPet.getName());
        if (!existingPet.getUserId().equals(updatedPet.getUserId())) {
            User updatedUser = userService.getById(updatedPet.getUserId());
            User existingUser = userService.getById(existingPet.getUserId());

            existingUser.getPets().remove(existingPet);
            updatedUser.getPets().add(updatedPet);
            existingPet.setUserId(updatedPet.getUserId());
        }
        return existingPet;
    }

    public void delete(Pet pet) {
        userService.getById(pet.getUserId()).getPets().remove(pet);
    }
}
