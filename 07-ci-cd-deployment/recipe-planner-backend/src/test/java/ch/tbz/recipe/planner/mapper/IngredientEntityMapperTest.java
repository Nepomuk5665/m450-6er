package ch.tbz.recipe.planner.mapper;

import ch.tbz.recipe.planner.domain.Ingredient;
import ch.tbz.recipe.planner.domain.Unit;
import ch.tbz.recipe.planner.entities.IngredientEntity;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

/**
 * Mapper Tests mit SoftAssertions: alle Felder werden geprüft, auch wenn ein Feld schon falsch ist.
 * Am Schluss sieht man alle falschen Felder auf einmal statt nur das erste.
 */
class IngredientEntityMapperTest {

    private IngredientEntityMapper mapper;
    private UUID id;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(IngredientEntityMapper.class);
        id = UUID.randomUUID();
    }

    @Test
    @DisplayName("Domain -> Entity: alle Felder werden übernommen")
    void domainToEntity() {
        Ingredient ingredient = new Ingredient(id, "Tomato", "The big ones", Unit.PIECE, 5);

        IngredientEntity entity = mapper.domainToEntity(ingredient);

        // Variante 1: SoftAssertions von Hand, assertAll() am Schluss nicht vergessen
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(entity.getId()).as("id").isEqualTo(id);
        softly.assertThat(entity.getName()).as("name").isEqualTo("Tomato");
        softly.assertThat(entity.getComment()).as("comment").isEqualTo("The big ones");
        softly.assertThat(entity.getUnit()).as("unit").isEqualTo(Unit.PIECE);
        softly.assertThat(entity.getAmount()).as("amount").isEqualTo(5);
        softly.assertAll();
    }

    @Test
    @DisplayName("Entity -> Domain: alle Felder werden übernommen")
    void entityToDomain() {
        IngredientEntity entity = new IngredientEntity(id, "Mehl", "Weissmehl", Unit.GRAMM, 500);

        Ingredient ingredient = mapper.entityToDomain(entity);

        // Variante 2: assertSoftly ruft assertAll() automatisch auf
        assertSoftly(softly -> {
            softly.assertThat(ingredient.getId()).as("id").isEqualTo(id);
            softly.assertThat(ingredient.getName()).as("name").isEqualTo("Mehl");
            softly.assertThat(ingredient.getComment()).as("comment").isEqualTo("Weissmehl");
            softly.assertThat(ingredient.getUnit()).as("unit").isEqualTo(Unit.GRAMM);
            softly.assertThat(ingredient.getAmount()).as("amount").isEqualTo(500);
        });
    }

    @Test
    @DisplayName("Hin und zurück gibt wieder das gleiche Objekt")
    void roundTrip() {
        Ingredient original = new Ingredient(id, "Milch", null, Unit.DECILITRE, 3);

        Ingredient result = mapper.entityToDomain(mapper.domainToEntity(original));

        assertSoftly(softly -> {
            softly.assertThat(result).as("gleiche Werte").isEqualTo(original);
            softly.assertThat(result).as("neues Objekt").isNotSameAs(original);
        });
    }

    @Test
    @DisplayName("null bleibt null")
    void nullStaysNull() {
        assertSoftly(softly -> {
            softly.assertThat(mapper.domainToEntity(null)).as("domainToEntity").isNull();
            softly.assertThat(mapper.entityToDomain(null)).as("entityToDomain").isNull();
            softly.assertThat(mapper.domainsToEntities(null)).as("domainsToEntities").isNull();
            softly.assertThat(mapper.entitiesToDomains(null)).as("entitiesToDomains").isNull();
        });
    }

    @Test
    @DisplayName("Listen werden in der gleichen Reihenfolge gemappt")
    void lists() {
        List<Ingredient> ingredients = List.of(
                new Ingredient(UUID.randomUUID(), "Wasser", null, Unit.LITRE, 1),
                new Ingredient(UUID.randomUUID(), "Kartoffeln", "festkochend", Unit.KILOGRAMM, 2));

        List<IngredientEntity> entities = mapper.domainsToEntities(ingredients);
        List<Ingredient> back = mapper.entitiesToDomains(entities);

        assertSoftly(softly -> {
            softly.assertThat(entities).hasSize(2);
            softly.assertThat(entities).extracting(IngredientEntity::getName).containsExactly("Wasser", "Kartoffeln");
            softly.assertThat(entities).extracting(IngredientEntity::getUnit).containsExactly(Unit.LITRE, Unit.KILOGRAMM);
            softly.assertThat(back).isEqualTo(ingredients);
        });
    }

    @Test
    @DisplayName("Leere Liste gibt leere Liste")
    void emptyList() {
        assertSoftly(softly -> {
            softly.assertThat(mapper.domainsToEntities(List.of())).isEmpty();
            softly.assertThat(mapper.entitiesToDomains(List.of())).isEmpty();
        });
    }
}
