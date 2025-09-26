Feature: Automatización de Servicios en Pet Store API

  Como usuario de la Pet Store API
  Quiero gestionar mascotas
  Para poder verificar la creación, consulta y actualización de sus datos


  @CP01_PetStore @POST @PetStore
  Scenario Outline: Crear una nueva mascota exitosamente (POST)
    Given el actor establece el endpoint de Pet Store
    And el actor crea una mascota con los datos <id>, "<name>" y "<status>"
    When el actor realiza una solicitud POST
    Then el código de respuesta debe ser 200

    Examples:
      | id  | name      | status    |
      | 999 | Firulais  | pending   |
      | 888 | Solovino  | available |


  @CP02_PetStore @GET @PetStore
  Scenario: Obtener una mascota existente por ID (GET)
    Given el actor establece el endpoint de Pet Store con un ID valido
    When el actor realiza una solicitud GET
    Then el código de respuesta debe ser 200



  @CP03_PetStore @PUT @PetStore
  Scenario Outline: Actualizar el estado de una mascota existente (PUT)
    # NOTA: En la implementación Java, este paso asume que la mascota con el <id> ya existe (creada en CP02).
    Given el actor establece el endpoint de Pet Store con un ID valido <id>
    And el actor prepara los datos para actualizar el nombre a "<name_nuevo>" y el status a "sold"
    When el actor realiza una solicitud PUT para actualizar la mascota
    Then el código de respuesta debe ser 200
    And el nombre de la mascota en la respuesta debe ser "<name_nuevo>"

    Examples:
      | id  | name_nuevo |
      | 999 | FirulaisUP |
      | 888 | SolovinoUP |


  @CP04_PetStore @GET @ListPets @PetStore
  Scenario: Listar todas las mascotas "disponibles" (GET /findByStatus)
    Given el actor establece el endpoint de Pet Store para buscar por status
    When el actor realiza una solicitud GET con el status "available"
    Then el código de respuesta debe ser 200
    And el cuerpo de respuesta debe ser una lista con al menos un elemento
    And todos los elementos de la lista deben tener el status "available"