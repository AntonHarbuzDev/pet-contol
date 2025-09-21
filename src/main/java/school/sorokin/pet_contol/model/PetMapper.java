package school.sorokin.pet_contol.model;

import org.springframework.stereotype.Component;

@Component
public class PetMapper {

    public Pet toPet(PetDto petDto) {
        return new Pet(petDto.getId(), petDto.getName(), petDto.getUserId());
    }

    public PetDto toDto(Pet pet) {
        return new PetDto(pet.getId(), pet.getName(), pet.getUserId());
    }
}
