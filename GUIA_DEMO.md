# Guía de Demo y Trazabilidad — E-Park Mobile
### Revisión de 20 minutos · IC-5821 Requerimientos de Software

> Objetivo: demostrar **todas** las funcionalidades y requerimientos logrados en el menor tiempo posible, sin titubeos. Seguir el guion en orden — está diseñado como una sola historia continua que toca los 12 casos de uso.

---

## 0. Checklist ANTES de la revisión (no cuenta en los 20 min)

- [ ] **Backend corriendo** (`dotnet run` en `Proyecto02RequeBackendAPI`) y respondiendo
- [ ] **BD Azure accesible** (la tabla `HistorialTarifas` ya creada con el script de migración)
- [ ] **APK instalada** en emulador o dispositivo físico con internet
- [ ] **Permisos concedidos**: Ubicación (GPS) y Notificaciones
- [ ] **Cuenta conductor** de prueba lista (con email/contraseña conocidos)
- [ ] **Cuenta administrador** de prueba lista (su `userId` = su municipalidad)
- [ ] **Datos sembrados**: 2–3 zonas activas, 1 multa pendiente para la placa de prueba, 1 sesión histórica finalizada
- [ ] **Tarjeta de prueba** a mano: número de 8 dígitos (ej. `41111111`), fecha futura, CVV
- [ ] Tener el **emulador en pantalla compartida** desde el inicio

---

## 1. Guion cronometrado (~20 min)

### 🟦 Bloque Conductor (~12 min)

| # | Acción | CU | Qué decir mientras lo haces |
|---|--------|----|-----------------------------|
| 1 | Abrir app → **Registrarse** (mostrar validación de contraseña fuerte y cédula) | CU-01 | "Registro con validación: 8+ caracteres, mayúscula, minúscula, símbolo" |
| 2 | **Iniciar sesión** como conductor → redirige al panel de conductor | CU-02 | "Mismo login para ambos roles; el sistema detecta el rol y redirige" |
| 3 | Ir a **Perfil** → datos personales (contraseña enmascarada) | CU-09 | "Datos sensibles enmascarados (NFR seguridad)" |
| 4 | En Perfil → **Agregar vehículo** (placa) → guardar | CU-03 | "Validación de placa; un vehículo no puede estar en dos cuentas" |
| 5 | En Perfil → **Agregar método de pago** (tarjeta) → guardar | CU-09 | "La tarjeta se guarda y se muestra solo con los últimos 4 dígitos" |
| 6 | **Parquear** → Seleccionar municipalidad (orden por GPS) | CU-04 | "Municipalidades; al elegir, zonas ordenadas por cercanía con el GPS" |
| 7 | Seleccionar **zona** (muestra tarifa y horario) | CU-04 | "Cada zona muestra tarifa vigente y horario de operación" |
| 8 | Ingresar **espacio de 4 dígitos** + elegir **vehículo** + **duración** → Iniciar Parqueo | CU-04 / CU-14 | "Código de 4 dígitos, vehículo, y duración para el recordatorio" |
| 9 | ⭐ **Cae la notificación** "✅ Parqueo iniciado" al instante | CU-14 | "Notificación local de confirmación; además programamos un recordatorio 10 min antes del vencimiento (sin Firebase, funciona offline)" |
| 10 | **Sesión activa**: cronómetro corriendo + costo en tiempo real | CU-05 | "Tiempo y costo acumulado en tiempo real; el costo lo calcula el servidor" |
| 11 | **Finalizar y Pagar** → seleccionar tarjeta → confirmar | CU-06 | "Confirmación antes de pagar; se cobra por tiempo real transcurrido" |
| 12 | Ver **comprobante** digital generado | CU-06 | "Comprobante con monto, placa, zona, espacio y método" |
| 13 | Ir a **Historial** → lista por fecha → **Descargar PDF** | CU-08 | "Historial ordenado por fecha; comprobante exportable a PDF" |
| 14 | Ir a **Multas** → ver multa pendiente → **Pagar** → estado actualizado | CU-07 | "Multas por placa; al pagar, el estado cambia automáticamente" |

### 🟩 Bloque Administrador (~6 min)

| # | Acción | CU | Qué decir |
|---|--------|----|-----------|
| 15 | **Cerrar sesión** → login como **administrador** → panel admin | CU-02 | "Mismo login; ahora detecta rol Administrador y muestra el panel municipal" |
| 16 | **Zonas de parqueo** → ver zonas de su municipalidad | CU-10 | "Solo ve las zonas de SU municipalidad (seguridad por rol)" |
| 17 | **Agregar zona** → llenar formulario → guardar | CU-10 | "Validación: espacios > 0, tarifa ≥ 0" |
| 18 | **Editar** una zona → cambiar datos → actualizar | CU-10 | "Confirmación antes de guardar cambios" |
| 19 | **Desactivar/Activar** una zona (toggle) | CU-10 | "Se desactiva sin borrar el histórico" |
| 20 | **Gestión de Tarifas** → cambiar tarifa de una zona → Actualizar | CU-11 | "El cambio solo aplica a sesiones nuevas, no a las activas" |
| 21 | Mostrar que el cambio **quedó en el historial** de la zona | CU-11 | "Trazabilidad: cada cambio de tarifa queda registrado con fecha" |
| 22 | **Reportes** → elegir rango de fechas → Generar | CU-12 | "Valida que la fecha inicio sea anterior a la fin" |
| 23 | Ver **totales** (sesiones, ingresos, multas) + **ingresos por zona** → **Descargar PDF** | CU-12 | "Resumen consolidado + desglose por zona, exportable a PDF" |

### 🟨 Cierre (~2 min) — Requisitos no funcionales
- "Toda la comunicación pasa por la **API central**; la app es cliente ligero (no toca la BD directamente)"
- "**Seguridad por rol con JWT**: el conductor solo accede a lo suyo; la gestión de zonas/tarifas/reportes está restringida a administradores"
- "**Confirmaciones** antes de acciones críticas (iniciar, pagar, eliminar, desactivar)"
- "**Datos sensibles** protegidos: contraseñas no se muestran, tarjetas solo últimos 4 dígitos"
- "Zona horaria de **Costa Rica** para sesiones, pagos y reportes"

---

## 2. Tabla de trazabilidad completa (REQ/CU → Pantalla)

### Módulo Conductor

| CU | REQ (Wiegers) | Pantalla(s) | Estado |
|----|---------------|-------------|--------|
| CU-01 Registro de cuenta | F1: REQ-1,2,3,6,9 | `Registro.kt` | ✅ Logrado |
| CU-02 Inicio de sesión + roles | F1: REQ-1,4,5,10 | `LogIn.kt` | ✅ Logrado |
| CU-03 Registro/gestión vehículos | REQ-7 / CU-03 | `ProfileScreen.kt`, `AddVehicleScreen.kt` | ✅ Logrado |
| CU-04 Inicio de sesión de parqueo | F3: REQ-1..8,10 | `SelectMunicipality.kt`, `SelectZone.kt`, `ParkingScreen.kt` | ✅ Logrado |
| CU-05 Consulta de sesión activa | F3: REQ-9 | `ActiveSessionScreen.kt` | ✅ Logrado |
| CU-06 Pago de sesiones | F4: REQ-3.5.1,2,3 | `PaymentScreen.kt` | ✅ Logrado |
| CU-07 Consulta y pago de multas | F4: REQ-3.5.4..7 | `FinesScreen.kt`, `PaymentScreen.kt` | ✅ Logrado |
| CU-08 Historial | F4: REQ-3.5.9 / CU-08 | `HistoryScreen.kt` (+ PDF) | ✅ Logrado |
| CU-09 Perfil | CU-09 | `ProfileScreen.kt`, `AddPaymentMethodScreen.kt` | ✅ Logrado |
| CU-14 Notificación de vencimiento | REQ-14 / PB-1.10 | `ParkingScreen.kt` + `NotificationHelper.kt` (notificación local) | ✅ Logrado (local) |

### Módulo Administrador

| CU | REQ (Wiegers) | Pantalla(s) | Estado |
|----|---------------|-------------|--------|
| CU-10 Gestión de zonas | F2: REQ-1..7,10 | `ZonasParqueoAdmin.kt`, `AddZoneScreen.kt`, `EditZoneScreen.kt` | ✅ Logrado |
| CU-11 Gestión de tarifas | F2: REQ-8,9 | `GestionTarifasAdmin.kt` (+ historial) | ✅ Logrado |
| CU-12 Consulta de reportes | CU-12 | `ReportesAdmin.kt` (+ PDF) | ✅ Logrado |

### Requisitos no funcionales (NFR)

| NFR | Cómo se cumple |
|-----|----------------|
| 5.2 Confirmaciones en acciones críticas | Diálogos antes de iniciar, pagar, eliminar, desactivar |
| 5.3 Seguridad y control por rol | JWT + `[Authorize]` en backend; conductor vs administrador |
| 5.3 Datos sensibles | Contraseña enmascarada; tarjeta solo últimos 4 dígitos |
| 5.1 Costo en tiempo real | `ActiveSessionScreen` actualiza tiempo/costo cada segundo |
| Zona horaria CR | Sesiones, pagos y reportes en hora de Costa Rica |
| Cliente ligero + API central | Toda la lógica vía Retrofit contra la API; la app no toca la BD |

---

## 3. Funcionalidades diferidas (cómo justificarlas si preguntan)

| Funcionalidad | Justificación |
|---------------|---------------|
| **Verificación por correo** (REQ-7,8) | El documento de **Alcance (3.1)** define el MVP como "Autenticación básica"; la verificación por email requiere infraestructura SMTP, diferida a versión posterior |
| **Push notifications reales** | El **Alcance (3.1)** especifica "**alertas locales** en el dispositivo" para el MVP — implementadas con WorkManager, sin dependencia de Firebase |
| **Modo offline completo** | El **Alcance (3.3)** lo lista como exclusión: "La aplicación funcionará solo con conexión a internet". El Plan de Pruebas ya documenta esta decisión como riesgo conocido |
| **Pasarela de pago real** | El **Alcance (3.1)** define "simulación de pagos"; integración real es para V1.1+ |

> 💡 Estas no son carencias: son **decisiones de alcance documentadas** en tus propios entregables. Decirlo así demuestra dominio del proyecto.

---

## 4. Tip final para los 20 minutos
- **No navegues de más**: sigue el orden del guion, es una sola historia.
- Si algo falla, **no te detengas** a depurar — di "esta función está implementada, sigamos" y continúa.
- Ten **dos dispositivos/cuentas** listos (conductor y admin) para no perder tiempo en logout/login si es posible.
- Cierra mencionando los **NFR** y las **decisiones de alcance** — eso sube la nota de madurez del proyecto.
