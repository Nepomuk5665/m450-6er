package ch.tbz.recipe.planner.mapper;

import ch.tbz.recipe.planner.domain.Ingredient;
import ch.tbz.recipe.planner.domain.Recipe;
import ch.tbz.recipe.planner.domain.Unit;
import ch.tbz.recipe.planner.entities.IngredientEntity;
import ch.tbz.recipe.planner.entities.RecipeEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

class RecipeEntityMapperTest {

    private RecipeEntityMapper mapper;
    private UUID recipeId;
    private UUID ingredientId;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(RecipeEntityMapper.class);
        recipeId = UUID.randomUUID();
        ingredientId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Domain -> Entity: Rezept und Zutaten werden übernommen")
    void domainToEntity() {
        Recipe recipe = new Recipe(recipeId, "Lasagne", "Im Ofen backen", "https://bild.ch/lasagne.jpg",
                List.of(new Ingredient(ingredientId, "Tomato", "The big ones", Unit.PIECE, 5)));

        RecipeEntity entity = mapper.domainToEntity(recipe);

        assertSoftly(softly -> {
            softly.assertThat(entity.getId()).as("id").isEqualTo(recipeId);
            softly.assertThat(entity.getName()).as("name").isEqualTo("Lasagne");
            softly.assertThat(entity.getDescription()).as("description").isEqualTo("Im Ofen backen");
            softly.assertThat(entity.getImageUrl()).as("imageUrl").isEqualTo("https://bild.ch/lasagne.jpg");
            softly.assertThat(entity.getIngredients()).as("ingredients").hasSize(1);

            IngredientEntity ingredient = entity.getIngredients().get(0);
            softly.assertThat(ingredient.getId()).as("ingredient.id").isEqualTo(ingredientId);
            softly.assertThat(ingredient.getName()).as("ingredient.name").isEqualTo("Tomato");
            softly.assertThat(ingredient.getComment()).as("ingredient.comment").isEqualTo("The big ones");
            softly.assertThat(ingredient.getUnit()).as("ingredient.unit").isEqualTo(Unit.PIECE);
            softly.assertThat(ingredient.getAmount()).as("ingredient.amount").isEqualTo(5);
        });
    }

    @Test
    @DisplayName("Entity -> Domain: Rezept und Zutaten werden übernommen")
    void entityToDomain() {
        RecipeEntity entity = new RecipeEntity(recipeId, "Fried Rice", "Reis anbraten", "https://bild.ch/reis.jpg",
                new ArrayList<>(List.of(new IngredientEntity(ingredientId, "Reis", null, Unit.GRAMM, 300))));

        Recipe recipe = mapper.entityToDomain(entity);

        assertSoftly(softly -> {
            softly.assertThat(recipe.getId()).as("id").isEqualTo(recipeId);
            softly.assertThat(recipe.getName()).as("name").isEqualTo("Fried Rice");
            softly.assertThat(recipe.getDescription()).as("description").isEqualTo("Reis anbraten");
            softly.assertThat(recipe.getImageUrl()).as("imageUrl").isEqualTo("https://bild.ch/reis.jpg");
            softly.assertThat(recipe.getIngredients()).as("ingredients")
                    .containsExactly(new Ingredient(ingredientId, "Reis", null, Unit.GRAMM, 300));
        });
    }

    @Test
    @DisplayName("Mehrere Zutaten bleiben in der gleichen Reihenfolge")
    void multipleIngredients() {
        Recipe recipe = new Recipe(recipeId, "Pommes Frites", null, null, List.of(
                new Ingredient(UUID.randomUUID(), "Kartoffeln", null, Unit.KILOGRAMM, 1),
                new Ingredient(UUID.randomUUID(), "Öl", null, Unit.LITRE, 2),
                new Ingredient(UUID.randomUUID(), "Salz", null, Unit.GRAMM, 10)));

        RecipeEntity entity = mapper.domainToEntity(recipe);

        assertSoftly(softly -> {
            softly.assertThat(entity.getIngredients()).extracting(IngredientEntity::getName)
                    .containsExactly("Kartoffeln", "Öl", "Salz");
            softly.assertThat(entity.getIngredients()).extracting(IngredientEntity::getAmount)
                    .containsExactly(1, 2, 10);
        });
    }

    @Test
    @DisplayName("Hin und zurück gibt wieder das gleiche Rezept")
    void roundTrip() {
        Recipe original = new Recipe(recipeId, "Spaghetti", "Kochen", "https://bild.ch/spaghetti.jpg",
                List.of(new Ingredient(ingredientId, "Spaghetti", null, Unit.GRAMM, 500)));

        Recipe result = mapper.entityToDomain(mapper.domainToEntity(original));

        assertSoftly(softly -> {
            softly.assertThat(result).as("gleiche Werte").isEqualTo(original);
            softly.assertThat(result).as("neues Objekt").isNotSameAs(original);
        });
    }

    @Test
    @DisplayName("null und fehlende Zutaten")
    void nullValues() {
        Recipe withoutIngredients = new Recipe(recipeId, "Leer", null, null, null);

        assertSoftly(softly -> {
            softly.assertThat(mapper.domainToEntity(null)).as("domainToEntity(null)").isNull();
            softly.assertThat(mapper.entityToDomain(null)).as("entityToDomain(null)").isNull();
            softly.assertThat(mapper.domainToEntity(withoutIngredients).getIngredients()).as("ingredients null").isNull();
            softly.assertThat(mapper.domainToEntity(withoutIngredients).getDescription()).as("description null").isNull();
        });
    }
}
