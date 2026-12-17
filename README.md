# Evaluación 4 – API REST de la biblioteca

- **Nombre:** Sofia Henriquez
- **Cédula:** 32.378.766
- **Materia:**  Lenguaje de Programación III
- **Sección:** 3401BM 
- **Video:** https://drive.google.com/file/d/1buglVSMbVjWvoIqKrY5agLEqNp9UrjA8/view?usp=drivesdk

## Cómo ejecutar

Para arrancar la aplicación desde la raíz del proyecto con Maven:

    mvn spring-boot:run

También puedes ejecutarla directamente desde IntelliJ corriendo la clase `BibliotecaApplication`. El servidor levanta por defecto 
en `http://localhost:8080`.

## Endpoints

| Método | Ruta | Respuesta |
| :--- | :--- | :--- |
| GET | `/api/materiales` | 200 OK – Lista materiales (filtros opcionales: `disponible`, `danado`, `q`) |
| GET | `/api/materiales/{codigo}` | 200 OK – Obtiene un material por código / 404 si no existe |
| POST | `/api/materiales` | 201 Created – Crea un material (valida con `@Valid`) |
| PUT | `/api/materiales/{codigo}` | 200 OK – Actualiza un material existente |
| DELETE | `/api/materiales/{codigo}` | 204 No Content – Elimina un material por código |
| POST | `/api/prestamos` | 200 OK – Registra un préstamo (`codigo`, `usuario`) |
| POST | `/api/prestamos/devolver/{codigo}` | 200 OK – Devuelve un material prestado |
| GET | `/api/prestamos/historial/{codigo}` | 200 OK – Consulta el historial de préstamos de un material |

## Ejemplos curl
curl.exe -i -X POST "http://localhost:8080/api/prestamos?codigo=LIB001&usuario=%20sofia%20"
curl.exe -i -X POST "http://localhost:8080/api/prestamos/devolver/LIB001"
curl.exe -i -X POST "http://localhost:8080/api/prestamos?codigo=LIB-001&usuario=Ana"
curl.exe -i -X POST "http://localhost:8080/api/prestamos?codigo=LIB-001&usuario=Luis"

