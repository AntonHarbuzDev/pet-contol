package school.sorokin.pet_contol.contoller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import school.sorokin.pet_contol.model.Pet;
import school.sorokin.pet_contol.model.PetDto;
import school.sorokin.pet_contol.service.PetService;

import java.util.List;

@RestController
@RequestMapping("/pets")
public class PetController {

    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    @PostMapping
    public ResponseEntity<Pet> create(@RequestBody @Valid PetDto petDto) {
        Pet pet = petService.create(petDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(pet);
    }

    @GetMapping("/{id}")
    public Pet getById(@PathVariable Long id) {
        return petService.getById(id);
    }

    @GetMapping
    public List<Pet> getAll() {
        return petService.getAll();
    }

    @PutMapping()
    public ResponseEntity<Pet> update(@RequestBody @Valid PetDto petDto) {
        Pet pet = petService.update(petDto);
        return ResponseEntity.ok().body(pet);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        petService.delete(petService.getById(id));
        return ResponseEntity.ok().build();
    }
}
