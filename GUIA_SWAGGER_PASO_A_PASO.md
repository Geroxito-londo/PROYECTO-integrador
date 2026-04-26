# Guia Swagger Paso a Paso

## 1. Donde abrir Swagger

- URL: `http://localhost:8082/swagger-ui.html`
- La app corre en el puerto `8082`.
- Todo lo de esta guia se hace en Swagger, sin Postman.

## 2. Antes de empezar

- Ejecuta la API.
- Abre Swagger.
- Si una historia crea algo, la respuesta correcta puede ser `201 Created` y no `200 OK`.
- En este proyecto eso es normal. No fuerces `200` en endpoints de creacion.

## 3. Usuarios semilla para login

- Admin: `admin@gymxxx.com` / `Admin123*`
- Recepcion: `recepcion@gymxxx.com` / `Recepcion123*`
- Miembro: `miembro@gymxxx.com` / `Miembro123*`
- Instructor: `instructor@gymxxx.com` / `Instructor123*`

## 4. Como usar los candados en Swagger

1. Haz login en `POST /api/auth/login`.
2. Copia el valor de `access_token`.
3. Pulsa `Authorize` en Swagger, o el candado del endpoint.
4. Pega el token.
5. Si Swagger no lo toma con solo el token, pega `Bearer TU_TOKEN`.
6. Pulsa `Authorize` y luego `Close`.
7. Cada vez que cambies de rol, vuelve a `Authorize` y reemplaza el token anterior.

## 5. Valores que debes ir guardando

- `TOKEN_ADMIN`
- `TOKEN_RECEPCION`
- `TOKEN_MIEMBRO`
- `TOKEN_INSTRUCTOR`
- `PLAN_BASICO_ID`
- `PLAN_CORTO_ID`
- `TIPO_YOGA_ID`
- `INSTRUCTOR_ID`
- `MIEMBRO_1_ID`
- `MIEMBRO_2_ID`
- `MEMBRESIA_1_ID`
- `CLASE_MANANA_ID`
- `CLASE_HOY_ID`
- `RESERVA_HOY_ID`

## 6. Orden recomendado para mostrar todas las historias en Swagger

### Historia 1. Ver planes publicos

1. Ejecuta `GET /api/public/plans`.
2. Debe responder `200`.
3. Guarda el `id` de `Plan Basico` como `PLAN_BASICO_ID`.

### Historia 2. Login de instructor para obtener su id

1. Ejecuta `POST /api/auth/login` con:

```json
{
  "email": "instructor@gymxxx.com",
  "password": "Instructor123*"
}
```

2. Debe responder `200`.
3. Guarda `access_token` como `TOKEN_INSTRUCTOR`.
4. Guarda `user_id` como `INSTRUCTOR_ID`.

### Historia 3. Login de admin

1. Ejecuta `POST /api/auth/login` con:

```json
{
  "email": "admin@gymxxx.com",
  "password": "Admin123*"
}
```

2. Debe responder `200`.
3. Guarda `access_token` como `TOKEN_ADMIN`.
4. Abre el candado con `TOKEN_ADMIN`.

### Historia 4. Listar tipos de clase para sacar el id de Yoga

1. Ejecuta `GET /api/admin/class-types`.
2. Debe responder `200`.
3. Guarda el `id` de `Yoga` como `TIPO_YOGA_ID`.

### Historia 5. CRUD de tipo de clase

1. Ejecuta `POST /api/admin/class-types` con:

```json
{
  "nombre": "Pilates Demo",
  "descripcion": "Clase de demostracion.",
  "duracion_minutos": 50,
  "capacidad_maxima": 16,
  "requiere_reserva": true
}
```

2. Debe responder `201`.
3. Guarda el `id` que regrese.
4. Ejecuta `PUT /api/admin/class-types/{classTypeId}` con:

```json
{
  "nombre": "Pilates Demo Pro",
  "descripcion": "Clase de demostracion actualizada.",
  "duracion_minutos": 55,
  "capacidad_maxima": 18,
  "requiere_reserva": true
}
```

5. Debe responder `200`.
6. Ejecuta `DELETE /api/admin/class-types/{classTypeId}`.
7. Debe responder `200`.

### Historia 6. CRUD de instructor

1. Ejecuta `POST /api/admin/instructors` con:

```json
{
  "nombre": "Sara",
  "apellido": "Lopez",
  "documento": "INST-DEMO-01",
  "email": "sara.demo@gymxxx.com",
  "telefono": "3015555555",
  "fecha_nacimiento": "1991-06-10",
  "contacto_emergencia": "Contacto Sara",
  "especialidades": [TIPO_YOGA_ID]
}
```

2. Debe responder `201`.
3. Guarda el `id` del instructor creado.
4. Ejecuta `GET /api/admin/instructors`.
5. Debe responder `200`.
6. Ejecuta `PUT /api/admin/instructors/{instructorId}` con:

```json
{
  "nombre": "Sara",
  "apellido": "Lopez Diaz",
  "documento": "INST-DEMO-01",
  "email": "sara.demo.actualizada@gymxxx.com",
  "telefono": "3015555556",
  "fecha_nacimiento": "1991-06-10",
  "contacto_emergencia": "Contacto Sara",
  "especialidades": [TIPO_YOGA_ID]
}
```

7. Debe responder `200`.
8. Ejecuta `DELETE /api/admin/instructors/{instructorId}`.
9. Debe responder `200`.

### Historia 7. Crear un plan corto para la renovacion

1. Ejecuta `POST /api/admin/plans` con:

```json
{
  "nombre": "Plan Express Demo",
  "descripcion": "Plan corto para probar renovacion.",
  "duracion_dias": 3,
  "precio": 29.90,
  "max_clases_grupales": 2,
  "incluye_casillero": false
}
```

2. Debe responder `201`.
3. Guarda el `id` como `PLAN_CORTO_ID`.

### Historia 8. CRUD de plan normal

1. Ejecuta `POST /api/admin/plans` con:

```json
{
  "nombre": "Plan Corporativo Demo",
  "descripcion": "Plan de prueba.",
  "duracion_dias": 45,
  "precio": 149.90,
  "max_clases_grupales": 20,
  "incluye_casillero": true
}
```

2. Debe responder `201`.
3. Guarda su `id`.
4. Ejecuta `PUT /api/admin/plans/{planId}` con:

```json
{
  "nombre": "Plan Corporativo Demo Plus",
  "descripcion": "Plan de prueba actualizado.",
  "duracion_dias": 60,
  "precio": 169.90,
  "max_clases_grupales": 25,
  "incluye_casillero": true
}
```

5. Debe responder `200`.
6. Ejecuta `DELETE /api/admin/plans/{planId}`.
7. Debe responder `200`.

### Historia 9. Registrar 2 miembros nuevos

1. Ejecuta `POST /api/auth/register` para miembro 1:

```json
{
  "nombre": "Ana",
  "apellido": "Demo",
  "documento": "DOC-DEMO-01",
  "email": "ana.demo@gymxxx.com",
  "telefono": "3001234567",
  "fecha_nacimiento": "1998-05-20",
  "contacto_emergencia": "Maria Demo",
  "password": "Password123"
}
```

2. Debe responder `201`.
3. Guarda `user_id` como `MIEMBRO_1_ID` y `access_token` como `TOKEN_MIEMBRO`.
4. Ejecuta `POST /api/auth/register` para miembro 2:

```json
{
  "nombre": "Luis",
  "apellido": "Renovacion",
  "documento": "DOC-DEMO-02",
  "email": "luis.renovacion@gymxxx.com",
  "telefono": "3001234568",
  "fecha_nacimiento": "1997-04-15",
  "contacto_emergencia": "Paula Demo",
  "password": "Password123"
}
```

5. Debe responder `201`.
6. Guarda `user_id` como `MIEMBRO_2_ID`.

### Historia 10. Login de recepcion

1. Ejecuta `POST /api/auth/login` con:

```json
{
  "email": "recepcion@gymxxx.com",
  "password": "Recepcion123*"
}
```

2. Debe responder `200`.
3. Guarda `access_token` como `TOKEN_RECEPCION`.
4. Abre el candado con `TOKEN_RECEPCION`.

### Historia 11. Asignar membresia al miembro 1

1. Ejecuta `POST /api/reception/memberships` con:

```json
{
  "miembro_id": MIEMBRO_1_ID,
  "plan_id": PLAN_BASICO_ID,
  "fecha_inicio": "2026-04-25",
  "metodo_pago": "EFECTIVO",
  "referencia_pago": "PAGO-DEMO-01"
}
```

2. Debe responder `201`.
3. Guarda el `id` como `MEMBRESIA_1_ID`.

### Historia 12. Asignar y renovar membresia del miembro 2

1. Ejecuta `POST /api/reception/memberships` con:

```json
{
  "miembro_id": MIEMBRO_2_ID,
  "plan_id": PLAN_CORTO_ID,
  "fecha_inicio": "2026-04-25",
  "metodo_pago": "TRANSFERENCIA",
  "referencia_pago": "PAGO-DEMO-02"
}
```

2. Debe responder `201`.
3. Ejecuta `POST /api/reception/memberships/renew` con:

```json
{
  "miembro_id": MIEMBRO_2_ID,
  "plan_id": PLAN_BASICO_ID,
  "metodo_pago": "TRANSFERENCIA",
  "referencia_pago": "PAGO-DEMO-03"
}
```

4. Debe responder `201`.

### Historia 13. Programar dos clases con admin

1. Vuelve a poner el candado con `TOKEN_ADMIN`.
2. Ejecuta `POST /api/admin/group-classes` para una clase de manana:

```json
{
  "tipo_clase_id": TIPO_YOGA_ID,
  "instructor_id": INSTRUCTOR_ID,
  "fecha": "2026-04-26",
  "hora_inicio": "10:00:00",
  "sala": "Sala A"
}
```

3. Debe responder `201`.
4. Guarda su `id` como `CLASE_MANANA_ID`.
5. Ejecuta `POST /api/admin/group-classes` para una clase de hoy.
6. Usa la fecha `2026-04-25` y una hora futura respecto al momento de la demo, por ejemplo `20:00:00` si aun no ha pasado:

```json
{
  "tipo_clase_id": TIPO_YOGA_ID,
  "instructor_id": INSTRUCTOR_ID,
  "fecha": "2026-04-25",
  "hora_inicio": "20:00:00",
  "sala": "Sala B"
}
```

7. Debe responder `201`.
8. Guarda su `id` como `CLASE_HOY_ID`.

### Historia 14. Miembro ve su membresia

1. Pon el candado con `TOKEN_MIEMBRO`.
2. Ejecuta `GET /api/member/membership/me`.
3. Debe responder `200`.

### Historia 15. Miembro ve clases disponibles

1. Ejecuta `GET /api/member/group-classes/available`.
2. Debe responder `200`.

### Historia 16. Miembro reserva y cancela la clase de manana

1. Ejecuta `POST /api/member/group-classes/{classId}/reservations` usando `CLASE_MANANA_ID`.
2. Debe responder `201`.
3. Ejecuta `PUT /api/member/group-classes/{classId}/reservations/cancel` usando `CLASE_MANANA_ID`.
4. Debe responder `200`.

### Historia 17. Miembro reserva la clase de hoy para asistencia

1. Ejecuta `POST /api/member/group-classes/{classId}/reservations` usando `CLASE_HOY_ID`.
2. Debe responder `201`.
3. Guarda el `id` de la reserva como `RESERVA_HOY_ID`.

### Historia 18. Instructor ve sus clases

1. Pon el candado con `TOKEN_INSTRUCTOR`.
2. Ejecuta `GET /api/instructor/group-classes/me`.
3. Debe responder `200`.

### Historia 19. Instructor registra asistencia

1. Ejecuta `PUT /api/instructor/group-classes/{classId}/attendance` usando `CLASE_HOY_ID`.
2. Pega este body:

```json
{
  "asistencias": [
    {
      "reserva_id": RESERVA_HOY_ID,
      "estado": "ASISTIO"
    }
  ]
}
```

3. Debe responder `200`.

### Historia 20. Recepcion hace check-in del miembro

1. Pon el candado con `TOKEN_RECEPCION`.
2. Ejecuta `POST /api/reception/check-ins/entry` con:

```json
{
  "documento": "DOC-DEMO-01"
}
```

3. Debe responder `200`.

### Historia 21. Admin ve reportes

1. Pon el candado con `TOKEN_ADMIN`.
2. Ejecuta `GET /api/admin/reports/attendance` con:
- `fecha_inicio = 2026-04-24`
- `fecha_fin = 2026-04-25`
3. Debe responder `200`.
4. Ejecuta `GET /api/admin/reports/memberships` con:
- `fecha_inicio = 2026-03-26`
- `fecha_fin = 2026-04-25`
5. Debe responder `200`.

### Historia 22. Ver metricas publicas

1. Ejecuta `GET /api/v1/metrics/occupancy`.
2. Debe responder `200`.
3. Ejecuta `GET /api/v1/metrics/classes/today`.
4. Debe responder `200`.

### Historia 23. Recepcion hace check-out del miembro

1. Pon el candado con `TOKEN_RECEPCION`.
2. Ejecuta `POST /api/reception/check-ins/exit` con:

```json
{
  "documento": "DOC-DEMO-01"
}
```

3. Debe responder `200`.

### Historia 24. Miembro consulta historial de asistencia

1. Pon el candado con `TOKEN_MIEMBRO`.
2. Ejecuta `GET /api/member/check-ins/history`.
3. Debe responder `200`.

### Historia 25. Admin cancela la membresia del miembro 1

1. Pon el candado con `TOKEN_ADMIN`.
2. Ejecuta `PUT /api/admin/memberships/{membershipId}/cancel` usando `MEMBRESIA_1_ID`.
3. Pega este body:

```json
{
  "motivo_cancelacion": "Solicitud del miembro"
}
```

4. Debe responder `200`.

## 7. Reglas para que no te falle la demo

- Si repites la demo sin reiniciar la app, cambia emails, documentos y nombres unicos.
- La renovacion funciona porque el `Plan Express Demo` dura `3` dias.
- La asistencia del instructor solo funciona con una clase del dia actual.
- La reserva de la clase de hoy solo funciona si la hora de inicio todavia no ha pasado.
- La cancelacion de reserva solo funciona si faltan mas de 2 horas para la clase.
- El check-in solo sale bien si el miembro tiene membresia activa.

## 8. Resumen rapido de respuestas exitosas

- `200`: consultas, login, updates, cancelaciones, check-in, check-out, reportes, metricas.
- `201`: register, crear plan, crear tipo de clase, crear instructor, asignar membresia, renovar membresia, programar clase, reservar clase.
