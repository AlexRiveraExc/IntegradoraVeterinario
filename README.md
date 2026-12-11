# Sistema de Veterinaria

Proyecto integrador de la materia de Aplicaciones Web. Es una API hecha con Spring Boot para una veterinaria.

Tiene la parte de recepcion (incluido el cobro de las citas), los catalogos y usuarios del administrador, y la atencion y el expediente que usa el veterinario.

## Que se necesita

- Java 21
- MySQL
- IntelliJ o cualquier IDE

## Como correrlo

1. Tener MySQL prendido. La base de datos veterinaria se crea sola.
2. Si su usuario y contraseña de MySQL no son root, cambiarlos en application.properties.
3. Correr la clase VeterinariaApplication o usar ./mvnw spring-boot:run

Para ver los servicios se puede entrar a http://localhost:8080/swagger-ui.html o importar en Postman el archivo Veterinaria.postman_collection.json

## Servicios

- Especies: listar, registrar y actualizar
- Veterinarios: listar, consultar, registrar, actualizar y activar o desactivar
- Dueños: listar, buscar, consultar, registrar, actualizar, eliminar y ver sus mascotas
- Mascotas: listar, buscar, consultar, registrar y actualizar
- Citas: agendar, reprogramar, consultar, ver la agenda, cancelar y marcar que no asistio
- Insumos: listar con su existencia, consultar, registrar, actualizar, activar o desactivar y registrar lotes
- Atenciones: listar, filtrar por especie, consultar, registrar, actualizar y activar o desactivar
- Atencion del veterinario: iniciar la cita, registrar notas clinicas, aplicar atenciones, registrar uso de insumos y terminar la cita
- Cobro (HU-REC-04): registrar pagos de una cita (`POST /api/citas/{id}/pagos`) y listarlos (`GET /api/citas/{id}/pagos`). Cuando se paga todo el saldo la cita queda CERRADA
- Expediente (HU-VET-04): `GET /api/mascotas/{id}/expediente` regresa los datos de la mascota y su dueño, el ultimo peso, la ultima visita, las vacunas con su proxima fecha y el historial de todas sus citas con notas, atenciones, insumos y pagos
- Usuarios (HU-ADM-01): listar (filtro por rol y activo), consultar, registrar, actualizar, activar o desactivar, cambiar contraseña e iniciar sesion (`POST /api/usuarios/login`)

## Usuarios de prueba

| Usuario | Contraseña | Rol |
|---|---|---|
| admin | Admin1234 | ADMINISTRADOR |
| recepcion | Recepcion1234 | RECEPCIONISTA |
| veterinario | Veterinario1234 | VETERINARIO |

## Validaciones

- La mascota tiene que tener un dueño y una especie que existan
- No se puede borrar un dueño si tiene mascotas
- Un veterinario no puede tener dos citas al mismo tiempo
- Un veterinario inactivo no puede recibir citas nuevas
- Solo se pueden cambiar las citas que estan programadas
- Una atencion solo se aplica a las especies que tiene permitidas
- Si la atencion tiene edad minima la mascota la tiene que cumplir
- Si la atencion tiene intervalo ya tuvo que pasar ese tiempo desde la ultima vez
- No se puede usar un lote caducado
- No se puede usar mas de lo que hay en el lote
- Si la atencion necesita un insumo se descuenta de un lote vigente y si no hay no se registra
- Al terminar la cita queda por cobrar con el cargo de las atenciones y los insumos (si el cargo es 0 se cierra sola)
- Solo se cobran citas por cobrar, el pago no puede ser mayor al saldo y los pagos con tarjeta o transferencia necesitan referencia
- La cita no se puede cerrar a mano, se cierra al registrar el pago completo
- El usuario y el correo no se pueden repetir y la contraseña se guarda cifrada con BCrypt
- Un usuario veterinario tiene que estar ligado a un veterinario y cada veterinario solo tiene un usuario
- Siempre debe quedar al menos un administrador activo
- Un usuario desactivado no puede iniciar sesion
