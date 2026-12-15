package ch.tbz.recipe.planner.controller;

import ch.tbz.recipe.planner.domain.Ingredient;
import ch.tbz.recipe.planner.domain.Recipe;
import ch.tbz.recipe.planner.domain.Unit;
import ch.tbz.recipe.planner.mapper.RecipeEntityMapper;
import ch.tbz.recipe.planner.repository.RecipeRepository;
import ch.tbz.recipe.planner.service.RecipeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testet alle Controller Methoden über HTTP mit MockMvc. Der Service ist gemockt, es braucht keine Datenbank.
 */
@WebMvcTest(RecipeController.class)
class RecipeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecipeService service;

    @MockitoBean
    private RecipeEntityMapper mapper;

    // wird nur vom CommandLineRunner in RecipePlannerApplication gebraucht
    @MockitoBean
    private RecipeRepository repository;

    private UUID id;
    private Recipe lasagne;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        lasagne = new Recipe(id, "Lasagne", "Im Ofen backen", "https://bild.ch/lasagne.jpg",
                List.of(new Ingredient(UUID.randomUUID(), "Tomato", "The big ones", Unit.PIECE, 5)));
    }

    @Test
    @DisplayName("GET /api/recipes gibt alle Rezepte als JSON")
    void getRecipes() throws Exception {
        Recipe rice = new Recipe(UUID.randomUUID(), "Fried Rice", null, null, List.of());
        when(service.getRecipes()).thenReturn(List.of(lasagne, rice));

        mockMvc.perform(get("/api/recipes"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Lasagne"))
                .andExpect(jsonPath("$[0].ingredients[0].unit").value("PIECE"))
                .andExpect(jsonPath("$[1].name").value("Fried Rice"));

        verify(service).getRecipes();
    }

    @Test
    @DisplayName("GET /api/recipes ohne Rezepte gibt leeres Array")
    void getRecipesEmpty() throws Exception {
        when(service.getRecipes()).thenReturn(List.of());

        mockMvc.perform(get("/api/recipes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/recipes/recipe/{id} gibt das Rezept")
    void getRecipe() throws Exception {
        when(service.getRecipeById(id)).thenReturn(lasagne);

        mockMvc.perform(get("/api/recipes/recipe/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Lasagne"))
                .andExpect(jsonPath("$.description").value("Im Ofen backen"))
                .andExpect(jsonPath("$.ingredients[0].amount").value(5));

        verify(service).getRecipeById(id);
    }

    @Test
    @DisplayName("GET mit unbekannter ID gibt 200 ohne Body (kein 404)")
    void getRecipeUnknown() throws Exception {
        // Gefunden beim Testen: der Service gibt null zurück und der Controller antwortet trotzdem mit 200
        when(service.getRecipeById(any())).thenReturn(null);

        mockMvc.perform(get("/api/recipes/recipe/{id}", UUID.randomUUID()))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    @DisplayName("GET mit ungültiger UUID gibt 400")
    void getRecipeInvalidId() throws Exception {
        mockMvc.perform(get("/api/recipes/recipe/keine-uuid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("POST /api/recipes speichert das Rezept und gibt es zurück")
    void addRecipe() throws Exception {
        when(service.addRecipe(any(Recipe.class))).thenReturn(lasagne);

        mockMvc.perform(post("/api/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Lasagne",
                                  "description": "Im Ofen backen",
                                  "imageUrl": "https://bild.ch/lasagne.jpg",
                                  "ingredients": [
                                    { "name": "Tomato", "comment": "The big ones", "unit": "PIECE", "amount": 5 }
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Lasagne"));

        verify(service).addRecipe(argThat(r ->
                r.getName().equals("Lasagne")
                        && r.getIngredients().size() == 1
                        && r.getIngredients().get(0).getUnit() == Unit.PIECE));
    }

    @Test
    @DisplayName("POST mit kaputtem JSON gibt 400")
    void addRecipeInvalidJson() throws Exception {
        mockMvc.perform(post("/api/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ kaputt"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("POST mit unbekannter Einheit gibt 400")
    void addRecipeUnknownUnit() throws Exception {
        mockMvc.perform(post("/api/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"X\",\"ingredients\":[{\"name\":\"Y\",\"unit\":\"TASSE\",\"amount\":1}]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /api/recipes/recipe/{id} speichert die Änderungen")
    void updateRecipe() throws Exception {
        when(service.updateRecipe(eq(id), any(Recipe.class))).thenReturn(lasagne);

        mockMvc.perform(put("/api/recipes/recipe/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Lasagne\",\"ingredients\":[]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Lasagne"));

        verify(service).updateRecipe(eq(id), argThat(r -> r.getName().equals("Lasagne")));
    }

    @Test
    @DisplayName("PUT mit unbekannter ID gibt 404")
    void updateRecipeUnknown() throws Exception {
        when(service.updateRecipe(any(), any())).thenReturn(null);

        mockMvc.perform(put("/api/recipes/recipe/{id}", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"X\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT mit ungültiger UUID gibt 400")
    void updateRecipeInvalidId() throws Exception {
        mockMvc.perform(put("/api/recipes/recipe/keine-uuid")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"X\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("CORS: das React Frontend auf localhost:3000 darf zugreifen")
    void corsFrontend() throws Exception {
        when(service.getRecipes()).thenReturn(List.of());

        mockMvc.perform(get("/api/recipes").header("Origin", "http://localhost:3000"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
    }
}
