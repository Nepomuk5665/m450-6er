package ch.tbz.m450.testing.tools;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Testet die REST Schnittstelle /students über echtes HTTP mit REST Assured.
 * Spring startet den Server auf einem zufälligen Port mit der H2 Datenbank und den 5 Startdaten.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StudentApiTest {

    @LocalServerPort
    private int port;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.basePath = "/students";
    }

    private int countStudents() {
        return when().get().then().statusCode(200).extract().jsonPath().getList("$").size();
    }

    @Test
    @DisplayName("GET /students gibt 200 und JSON")
    void getStudentsReturnsJson() {
        when()
                .get()
        .then()
                .statusCode(200)
                .contentType(ContentType.JSON);
    }

    @Test
    @DisplayName("GET /students enthält die 5 Startdaten")
    void getStudentsContainsInitialData() {
        when()
                .get()
        .then()
                .statusCode(200)
                .body("name", hasItems("Jonas", "Patrick", "Yves", "Peter", "Ann"))
                .body("find { it.name == 'Jonas' }.email", equalTo("jonas@tbz.ch"))
                .body("size()", greaterThanOrEqualTo(5));
    }

    @Test
    @DisplayName("Jeder Student hat id, name und email")
    void everyStudentHasAllFields() {
        List<Map<String, Object>> students = when().get().then().extract().jsonPath().getList("$");

        for (Map<String, Object> student : students) {
            assertEquals(3, student.size(), "Felder von " + student);
            assertEquals(true, student.containsKey("id"));
            assertEquals(true, student.containsKey("name"));
            assertEquals(true, student.containsKey("email"));
        }
    }

    @Test
    @DisplayName("POST /students speichert einen neuen Studenten")
    void postStudent() {
        int before = countStudents();

        given()
                .contentType(ContentType.JSON)
                .body(Map.of("name", "Nepomuk", "email", "nepomuk@tbz.ch"))
        .when()
                .post()
        .then()
                .statusCode(200);

        when()
                .get()
        .then()
                .body("size()", equalTo(before + 1))
                .body("find { it.name == 'Nepomuk' }.email", equalTo("nepomuk@tbz.ch"))
                .body("find { it.name == 'Nepomuk' }.id", greaterThan(5));
    }

    @Test
    @DisplayName("POST vergibt jedem Studenten eine eigene ID")
    void postGeneratesUniqueIds() {
        for (int i = 0; i < 3; i++) {
            given()
                    .contentType(ContentType.JSON)
                    .body(Map.of("name", "Klon", "email", "klon@tbz.ch"))
                    .post()
            .then()
                    .statusCode(200);
        }

        List<Integer> ids = when().get().then().extract().jsonPath().getList("id");
        assertEquals(ids.size(), ids.stream().distinct().count(), "IDs müssen eindeutig sein");
    }

    @Test
    @DisplayName("POST mit kaputtem JSON gibt 400")
    void postInvalidJson() {
        given()
                .contentType(ContentType.JSON)
                .body("{ das ist kein json")
        .when()
                .post()
        .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("POST ohne JSON Content-Type gibt 415")
    void postWrongContentType() {
        given()
                .contentType(ContentType.TEXT)
                .body("Nepomuk")
        .when()
                .post()
        .then()
                .statusCode(415);
    }

    @Test
    @DisplayName("POST ohne Name wird trotzdem gespeichert (keine Validierung im Backend)")
    void postWithoutNameIsAccepted() {
        // Gefunden beim Testen: das Backend prüft die Eingaben nicht, nur das Formular im Frontend
        given()
                .contentType(ContentType.JSON)
                .body("{}")
        .when()
                .post()
        .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("DELETE ist nicht erlaubt (405)")
    void deleteNotAllowed() {
        when()
                .delete()
        .then()
                .statusCode(405);
    }

    @Test
    @DisplayName("Unbekannter Pfad gibt 404")
    void unknownPath() {
        given()
                .basePath("/teachers")
        .when()
                .get()
        .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("CORS: Angular auf localhost:4200 darf zugreifen")
    void corsAllowsAngular() {
        given()
                .header("Origin", "http://localhost:4200")
        .when()
                .get()
        .then()
                .statusCode(200)
                .header("Access-Control-Allow-Origin", "http://localhost:4200");
    }

    @Test
    @DisplayName("CORS: andere Webseiten dürfen nicht zugreifen")
    void corsBlocksOtherOrigins() {
        given()
                .header("Origin", "http://boese-seite.ch")
        .when()
                .get()
        .then()
                .statusCode(403);
    }

    @Test
    @DisplayName("GET antwortet in unter 2 Sekunden")
    void responseTime() {
        when()
                .get()
        .then()
                .time(lessThan(2000L));
    }
}
