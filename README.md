Sistema de Gestión de Préstamos Bancarios

Aplicación full-stack para solicitar, consultar y administrar préstamos. Los usuarios envían solicitudes; los administradores las aprueban o rechazan.

Versiones

Componente  Versión 
Java | 17 
Spring Boot  3.3.5 
Angular | 17.3 
Base de datos  H2 (en memoria) 

Credenciales de acceso

 Rol  Email Contraseña 
 Usuario `usuario@test.com`  `123` 
 Administrador  `admin@test.com`  `123` 

El usuario puede solicitar préstamos y ver los suyos. El administrador ve todas las solicitudes y puede aprobarlas o rechazarlas.

## Cómo ejecutar

Backend (puerto 8080):

```bash
cd backend
run.bat
```

**Frontend** (puerto 4200):

```bash
cd frontend
npm install
npm start
```

Abrir http://localhost:4200


 Tests

```bash
cd backend
run-test.bat
```
