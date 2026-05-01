# 04 — Seguridad y autenticación

## Objetivo
Configurar Spring Security 6 con autenticación por usuario/contraseña, BCrypt, control de acceso por rol, sesión de 30 minutos, cambio obligatorio de contraseña temporal y botón de WhatsApp en el login para recuperar contraseña.

## Dependencias previas
- 03 — Repositorios cerrados (necesita `UsuarioRepository`).

## Alcance

### Archivos a crear

1. **`config/SecurityConfig.java`**
   - `@Configuration @EnableWebSecurity`
   - Bean `PasswordEncoder` → `BCryptPasswordEncoder`.
   - Bean `SecurityFilterChain` con:
     - Públicos: `/login`, `/css/**`, `/js/**`, `/uploads/**` (los públicos), `/error`.
     - `/admin/**` → `hasRole("ADMIN")`.
     - `/secretaria/**` → `hasRole("SECRETARIA")`.
     - `/director/**` → `hasRole("DIRECTOR")`.
     - `/docente/**` → `hasRole("DOCENTE")`.
     - `/toe/**` → `hasRole("COORDINADOR_TOE")`.
     - `/auxiliar/**` → `hasRole("AUXILIAR")`.
     - `/estudiante/**` → `hasRole("ESTUDIANTE")`.
     - `/padre/**` → `hasRole("PADRE")`.
     - `/notificaciones/**` → autenticado.
     - `/cambiar-password` → autenticado.
     - Resto → autenticado.
   - Form login custom: `/login`, success handler que redirige según rol y revisa `passwordTemporal`.
   - Logout: `/logout` → `/login?logout`.
   - Session timeout: `server.servlet.session.timeout=30m` ya en properties; configurar `SessionCreationPolicy.IF_REQUIRED`.
   - CSRF: habilitado (default Thymeleaf forms).

2. **`service/UsuarioDetailsService.java`** (`implements UserDetailsService`)
   - Carga `Usuario` por username.
   - Mapea rol → `SimpleGrantedAuthority("ROLE_" + rol.name())`.
   - Lanza `UsernameNotFoundException` si no existe o `activo=false`.

3. **`config/CustomAuthenticationSuccessHandler.java`**
   - Inspecciona el rol del usuario logueado.
   - Si `passwordTemporal == true` → redirige a `/cambiar-password`.
   - Si no → redirige al dashboard del rol (`/admin`, `/secretaria`, etc.).

4. **`controller/AuthController.java`**
   - `GET /login` → `auth/login.html`.
   - `GET /cambiar-password` → `auth/cambiar-password.html`.
   - `POST /cambiar-password` → valida nueva contraseña (mín 8, distinta del DNI), encripta con BCrypt, marca `passwordTemporal=false`, redirige al dashboard.

5. **Vistas Thymeleaf**
   - `templates/auth/login.html` — formulario `username` + `password` + botón "¿Olvidaste tu contraseña?" que abre WhatsApp con mensaje predefinido (`https://wa.me/<numero-admin>?text=...`).
   - `templates/auth/cambiar-password.html` — formulario con `nueva` y `confirmar`.

### Reglas de autenticación
- Todas las contraseñas se almacenan **BCrypt-encriptadas** (cost 10).
- Contraseña temporal = DNI del usuario (encriptado al guardarse).
- `Usuario.passwordTemporal=true` fuerza redirect al cambio.
- Después del cambio, `passwordTemporal` pasa a `false`.
- Sesiones inactivas > 30 min se cierran (manejado por Tomcat).

### Botón WhatsApp en login
- Configurable vía `application.properties`:
  ```
  sga.whatsapp.admin=51999999999
  sga.whatsapp.mensaje=Hola, soy {{usuario}}, necesito restablecer mi contraseña del SGA.
  ```
- En el HTML un `<a href="https://wa.me/...">` con icono.

## Criterios de aceptación
- [ ] Compila y arranca sin errores.
- [ ] Acceder a `/admin` sin login redirige a `/login`.
- [ ] Login con usuario inexistente muestra error genérico.
- [ ] Login con usuario `admin / admin123` (sembrado en 05) redirige a `/admin`.
- [ ] Login con cuenta de password temporal redirige a `/cambiar-password`.
- [ ] Tras cambiar contraseña, redirige al dashboard correspondiente al rol.
- [ ] El botón de WhatsApp abre el chat con el número configurado.
- [ ] Sesión expira a los 30 min (verificable en config).
- [ ] Logout limpia sesión y redirige a `/login?logout`.

## Pruebas mínimas
- Test `@SpringBootTest` con `MockMvc`:
  - GET `/admin` sin auth → 302 a `/login`.
  - POST `/login` con admin/admin123 → 302 a `/admin`.
  - GET `/admin` con rol DOCENTE → 403.

## Notas
- BCrypt es no reversible — el admin **no puede** ver las contraseñas, solo restablecerlas.
- "Restablecer" significa setear `password = bcrypt(dni)` y `passwordTemporal=true`.
- El número de WhatsApp del admin debería poder cambiarse sin recompilar — por eso vive en `application.properties`.
