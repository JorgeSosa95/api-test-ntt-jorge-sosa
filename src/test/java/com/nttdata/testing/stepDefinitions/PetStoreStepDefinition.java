package com.nttdata.testing.stepDefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.restassured.response.Response;
import io.restassured.http.ContentType;
import java.util.Map;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class PetStoreStepDefinition {

    private Response lastResponse;
    private final String BASE_URL = "https://petstore.swagger.io/v2";
    private Map<String, Object> requestBody; // Para el cuerpo de POST/PUT
    private static long lastPetId;


    // ---------------------- CP01: POST - Crear Mascota ----------------------

    @Given("el actor establece el endpoint de Pet Store")
    public void elActorEstableceElEndpointDePetStore() {
        // No se requiere código Rest Assured. El BASE_URL es suficiente.
    }

    @Given("el actor crea una mascota con los datos {long}, {string} y {string}")
    public void elActorCreaUnaMascotaConLosDatos(long id, String name, String status) {
        // Creación del Payload/Body de la solicitud
        requestBody = Map.of(
                "id", id,
                "name", name,
                "status", status
                // Puedes añadir 'category', 'photoUrls', 'tags' si es necesario
        );
    }

    @When("el actor realiza una solicitud POST")
    public void elActorRealizaUnaSolicitudPOST() {
        lastResponse = given()
                .baseUri(BASE_URL)
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/pet");
    }

    @Then("el id de la mascota en la respuesta debe ser {long}")
    public void elIdDeLaMascotaEnLaRespuestaDebeSer(long expectedId) {
        // Rest Assured automáticamente convierte la respuesta JSON a long
        lastResponse.then().body("id", equalTo((int)expectedId));
    }

    // ---------------------- CP02: GET por ID ----------------------
    @Given("el actor establece el endpoint de Pet Store con un ID valido")
    public void elActorEstableceElEndpointDePetStoreConUnIDValido() {
        // ID de prueba común que suele existir
        // No se requiere código Rest Assured aquí, solo la preparación mental del ID.
    }

    @When("el actor realiza una solicitud GET")
    public void elActorRealizaUnaSolicitudGET() {
        int petId = 999;
        lastResponse = given()
                .baseUri(BASE_URL)
                .pathParam("petId", petId)
                .when()
                .get("/pet/{petId}");
    }

    @Then("el código de respuesta debe ser {int}")
    public void elCodigoDeRespuestaDebeSer(int expectedStatusCode) {
        lastResponse.then().statusCode(expectedStatusCode);
    }

    @Then("el status de la mascota debe ser {string}")
    public void elStatusDeLaMascotaDebeSer(String expectedStatus) {
        lastResponse.then().body("status", equalTo(expectedStatus));
    }



    // ---------------------- CP03: PUT - Actualizar Mascota ----------------------
    @Given("el actor establece el endpoint de Pet Store con un ID valido {long}")
    public void elActorEstableceElEndpointDePetStoreConUnIDValido(long id) {
        lastPetId = id;
    }
    @Given("el actor prepara los datos para actualizar el nombre a {string} y el status a {string}")
    public void elActorPreparaLosDatosParaActualizarElNombreYElStatus(String newName, String newStatus) {
        // Reutilizamos el ID de la mascota creada en CP02 (ID: 999)
        // Sobreescribimos el requestBody para la actualización
        requestBody = Map.of(
                "id", 999L, // Hardcodeamos el ID del ejemplo
                "name", newName,
                "status", newStatus
        );
    }

    @When("el actor realiza una solicitud PUT para actualizar la mascota")
    public void elActorRealizaUnaSolicitudPUTParaActualizarLaMascota() {
        lastResponse = given()
                .baseUri(BASE_URL)
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .put("/pet");
    }

    @Then("el nombre de la mascota en la respuesta debe ser {string}")
    public void elNombreDeLaMascotaEnLaRespuestaDebeSer(String expectedName) {
        lastResponse.then().body("name", equalTo(expectedName));
    }


    // ---------------------- CP04: GET - Listar por Status ----------------------

    @Given("el actor establece el endpoint de Pet Store para buscar por status")
    public void elActorEstableceElEndpointDePetStoreParaBuscarPorStatus() {
        // Endpoint: /pet/findByStatus. No se requiere código Rest Assured aquí.
    }

    @When("el actor realiza una solicitud GET con el status {string}")
    public void elActorRealizaUnaSolicitudGETConElStatus(String status) {
        lastResponse = given()
                .baseUri(BASE_URL)
                .queryParam("status", status)
                .when()
                .get("/pet/findByStatus");
    }

    @Then("el cuerpo de respuesta debe ser una lista con al menos un elemento")
    public void elCuerpoDeRespuestaDebeSerUnaListaConAlMenosUnElemento() {
        lastResponse.then().body("$", not(empty()));
    }

    @Then("todos los elementos de la lista deben tener el status {string}")
    public void todosLosElementosDeLaListaDebenTenerElStatus(String expectedStatus) {
        // Verifica que CADA elemento del Array JSON tenga el status correcto
        lastResponse.then().body("status", everyItem(equalTo(expectedStatus)));
    }
}