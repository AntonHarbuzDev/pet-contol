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
import school.sorokin.pet_contol.model.Pet;
import school.sorokin.pet_contol.model.PetDto;
import school.sorokin.pet_contol.model.PetMapper;
import school.sorokin.pet_contol.service.PetService;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PetMapper petMapper;

    @MockitoBean
    private PetService petService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void create_shouldSuccess_whenValidPetDate() throws Exception {
        PetDto petDto = new PetDto(null, "Dog", 2L);
        Pet existingPet = new Pet(1L, "Dog", 2L);
        String petJson = objectMapper.writeValueAsString(petDto);

        when(petService.create(petDto)).thenReturn(existingPet);

        String actualJson = mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(petJson))
                .andExpect(status().is(201))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Pet actualPet = objectMapper.readValue(actualJson, Pet.class);
        assertEquals(existingPet, actualPet);
    }

    @Test
    void create_ReturnException_whenNoValidName() throws Exception {
        PetDto petDto = new PetDto(null, " ", 2L);
        String petJson = objectMapper.writeValueAsString(petDto);
        String expectedMessage = "Error validation";

        String actualJson = mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(petJson))
                .andExpect(status().is(400))
                .andReturn()
                .getResponse()
                .getContentAsString();

        ErrorResponse actualError = objectMapper.readValue(actualJson, ErrorResponse.class);
        assertEquals(expectedMessage, actualError.getMessage());
    }

    @Test
    void getById_shouldReturnUser_whenIdUserExist() throws Exception {
        Pet pet1 = new Pet(2L, "Cat", 3L);

        when(petService.getById(pet1.getId())).thenReturn(pet1);

        String actualJson = mockMvc.perform(get("/pets/{id}", pet1.getId()))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Pet actual = objectMapper.readValue(actualJson, Pet.class);
        assertEquals(pet1, actual);
    }


    @Test
    void getById_shouldException_whenIdUserNoFount() throws Exception {
        when(petService.getById(999L)).thenThrow(new NoSuchElementException("Pet with id = 999 not found"));

        mockMvc.perform(get("/pets/{id}", 999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Entity no found"))
                .andExpect(jsonPath("$.detailedMessage").value("Pet with id = 999 not found"));
    }

    @Test
    void getAll_shouldReturnListPets() throws Exception {
        Pet pet1 = new Pet(2L, "Cat", 3L);
        Pet pet2 = new Pet(3L, "Rabbit", 3L);
        List<Pet> expected = List.of(pet1, pet2);

        when(petService.getAll()).thenReturn(expected);

        String actualJson = mockMvc.perform(get("/pets"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<Pet> actual = objectMapper.readValue(actualJson, new TypeReference<List<Pet>>() {
        });
        assertEquals(expected, actual);
    }

    @Test
    void update_shouldSuccess_whenValidUserDate() throws Exception {
        PetDto petDto = new PetDto(3L, "Cat", 3L);
        Pet expectedPet = new Pet(3L, "Cat", 3L);
        Pet existingPet = new Pet(3L, "Cccccc", 3L);
        String petJson = objectMapper.writeValueAsString(petDto);

        when(petService.getById(petDto.getId())).thenReturn(existingPet);
        when(petService.update(petDto)).thenReturn(expectedPet);

        String actualPetJson = mockMvc.perform(put("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(petJson))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Pet actualPet = objectMapper.readValue(actualPetJson, Pet.class);
        assertEquals(expectedPet, actualPet);
    }

    @Test
    void update_shouldReturnException_whenNoValidName() throws Exception {
        PetDto petDto = new PetDto(3L, " ", 3L);
        Pet existingPet = new Pet(3L, "Cccccc", 3L);
        String petJson = objectMapper.writeValueAsString(petDto);
        String expectedMessage = "Error validation";

        when(petService.getById(petDto.getId())).thenReturn(existingPet);

        String actualJson = mockMvc.perform(put("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(petJson))
                .andExpect(status().is(400))
                .andReturn()
                .getResponse()
                .getContentAsString();

        ErrorResponse actualError = objectMapper.readValue(actualJson, ErrorResponse.class);
        assertEquals(expectedMessage, actualError.getMessage());
    }

    @Test
    void delete_shouldSuccess_whenPetExist() throws Exception {
        Pet pet = new Pet(3L, "Cat", 3L);

        when(petService.getById(pet.getId())).thenReturn(pet);

        mockMvc.perform(delete("/pets/{id}", pet.getId()))
                .andExpect(status().isOk());

        verify(petService).delete(pet);
    }
}