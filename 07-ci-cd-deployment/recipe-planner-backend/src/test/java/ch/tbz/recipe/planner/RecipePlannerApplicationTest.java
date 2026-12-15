package ch.tbz.recipe.planner;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integrationstest: ganze Applikation mit H2 Datenbank, Controller -> Service -> Mapper -> Repository.
 */
@SpringBootTest
@AutoConfigureMockMvc
class RecipePlannerApplicationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Beim Start werden die 15 Beispielrezepte geladen")
    void initialData() throws Exception {
        mockMvc.perform(get("/api/recipes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(15))))
                .andExpect(jsonPath("$[*].name", hasItem("Lasagne al Forno")))
                .andExpect(jsonPath("$[0].ingredients[0].name").value("Tomato"));
    }

    @Test
    @DisplayName("Neues Rezept speichern und über die ID wieder laden")
    void saveAndLoad() throws Exception {
        String response = mockMvc.perform(post("/api/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Rösti\",\"description\":\"Anbraten\",\"ingredients\":"
                                + "[{\"name\":\"Kartoffeln\",\"unit\":\"KILOGRAMM\",\"amount\":1}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.ingredients[0].id").isNotEmpty())
                .andReturn().getResponse().getContentAsString();

        String id = com.jayway.jsonpath.JsonPath.read(response, "$.id");

        mockMvc.perform(get("/api/recipes/recipe/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Rösti"))
                .andExpect(jsonPath("$.ingredients[0].unit").value("KILOGRAMM"));
    }

    @Test
    @DisplayName("Rezept bearbeiten: Name ändern, Zutat ersetzen")
    void editRecipe() throws Exception {
        String created = mockMvc.perform(post("/api/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Pasta\",\"ingredients\":[{\"name\":\"Nudeln\",\"unit\":\"GRAMM\",\"amount\":500}]}"))
                .andReturn().getResponse().getContentAsString();
        String id = com.jayway.jsonpath.JsonPath.read(created, "$.id");

        mockMvc.perform(put("/api/recipes/recipe/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Pasta al Pomodoro\",\"description\":\"Mit Sauce\","
                                + "\"ingredients\":[{\"name\":\"Tomaten\",\"unit\":\"PIECE\",\"amount\":4}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));

        mockMvc.perform(get("/api/recipes/recipe/{id}", id))
                .andExpect(jsonPath("$.name").value("Pasta al Pomodoro"))
                .andExpect(jsonPath("$.description").value("Mit Sauce"))
                .andExpect(jsonPath("$.ingredients", hasSize(1)))
                .andExpect(jsonPath("$.ingredients[0].name").value("Tomaten"));
    }
}
