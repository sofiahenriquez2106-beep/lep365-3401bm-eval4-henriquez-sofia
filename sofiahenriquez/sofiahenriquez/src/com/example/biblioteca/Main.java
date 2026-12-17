package com.example.biblioteca;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.IntStream;

public class Main {

    private static final Path RUTA_BINARIO = Path.of("datos", "biblioteca.bin");
    private static final Path RUTA_CSV = Path.of("datos", "biblioteca.csv");
    private static final Path RUTA_REPORTE = Path.of("datos", "reporte.txt");

    private static final Biblioteca biblioteca = new Biblioteca(true);
    private static final Repositorio repositorioBinario = new RepositorioBinario(RUTA_BINARIO);
    private static final Repositorio repositorioCsv = new RepositorioCsv(RUTA_CSV);
    private static final BibliotecaService servicio = new BibliotecaService(
            biblioteca,
            repositorioBinario,
            repositorioCsv,
            RUTA_BINARIO,
            RUTA_CSV,
            RUTA_REPORTE
    );

    public static void main(String[] args) {
        System.out.println(servicio.cargarInicial());

        Scanner scanner = new Scanner(System.in);
        int opcion;

        do {
            mostrarMenu();
            opcion = leerEntero(scanner, "Seleccione una opción: ");

            switch (opcion) {
                case 1:
                    registrarMaterial(scanner);
                    break;
                case 2:
                    listarMateriales();
                    break;
                case 3:
                    buscarMaterial(scanner);
                    break;
                case 4:
                    actualizarMaterial(scanner);
                    break;
                case 5:
                    eliminarMaterial(scanner);
                    break;
                case 6:
                    prestarMaterial(scanner);
                    break;
                case 7:
                    devolverMaterial(scanner);
                    break;
                case 8:
                    mostrarReportes(scanner);
                    break;
                case 9:
                    guardarBinario();
                    break;
                case 10:
                    exportarCsv();
                    break;
                case 11:
                    generarReporteTxt();
                    break;
                case 0:
                    System.out.println("Saliendo del programa. ¡Hasta pronto!");
                    break;
                default:
                    System.out.println("Opción inválida. Intente de nuevo.");
                    break;
            }
        } while (opcion != 0);

        scanner.close();
    }

    private static void mostrarMenu() {
        System.out.println("\n=== SISTEMA DE GESTIÓN DE BIBLIOTECA ===");
        System.out.println("1. Registrar material (Libro / Revista)");
        System.out.println("2. Listar materiales");
        System.out.println("3. Buscar material por código");
        System.out.println("4. Actualizar material");
        System.out.println("5. Eliminar material");
        System.out.println("6. Prestar material");
        System.out.println("7. Devolver material");
        System.out.println("8. Ver reportes");
        System.out.println("9. Guardar (binario atómico)");
        System.out.println("10. Exportar CSV");
        System.out.println("11. Generar reporte (datos/reporte.txt)");
        System.out.println("0. Salir");
    }

    private static int leerEntero(Scanner scanner, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida: debe ingresar un número entero.");
            }
        }
    }

    private static int leerEnteroPositivo(Scanner scanner, String mensaje) {
        int valor = leerEntero(scanner, mensaje);
        while (valor <= 0) {
            System.out.println("El valor debe ser mayor que cero.");
            valor = leerEntero(scanner, mensaje);
        }
        return valor;
    }

    private static String leerTextoNoVacio(Scanner scanner, String mensaje) {
        System.out.print(mensaje);
        String texto = scanner.nextLine().trim();
        while (texto.isEmpty()) {
            System.out.println("El campo no puede estar vacío.");
            System.out.print(mensaje);
            texto = scanner.nextLine().trim();
        }
        return texto;
    }

    private static void registrarMaterial(Scanner scanner) {
        System.out.println("\nTipo de material a registrar:");
        System.out.println("1. Libro");
        System.out.println("2. Revista");
        int tipo = leerEntero(scanner, "Elija tipo (1 o 2): ");

        switch (tipo) {
            case 1:
            case 2:
                break;
            default:
                System.out.println("Tipo de material no válido. Registro cancelado.");
                return;
        }

        String codigo = leerTextoNoVacio(scanner, "Ingrese el código: ");
        boolean yaExiste = biblioteca.buscar(codigo).isPresent();
        while (yaExiste) {
            System.out.println("Error: ya existe un material registrado con el código '" + codigo + "'.");
            codigo = leerTextoNoVacio(scanner, "Ingrese otro código: ");
            yaExiste = biblioteca.buscar(codigo).isPresent();
        }

        String titulo = leerTextoNoVacio(scanner, "Ingrese el título: ");
        int anio = leerEnteroPositivo(scanner, "Ingrese el año de publicación: ");
        int paginas = leerEnteroPositivo(scanner, "Ingrese el número de páginas: ");

        registrarSegunTipo(scanner, tipo, codigo, titulo, anio, paginas);
        System.out.printf("Material registrado con éxito. Total registrados: %d%n", biblioteca.getMateriales().size());
    }

    private static void registrarSegunTipo(Scanner scanner, int tipo, String codigo, String titulo, int anio, int paginas) {
        switch (tipo) {
            case 1:
                String autor = leerTextoNoVacio(scanner, "Ingrese el autor: ");
                biblioteca.agregarMaterial(new Libro(codigo, titulo, anio, paginas, autor, true));
                break;
            case 2:
                String periodicidad = leerTextoNoVacio(scanner, "Ingrese la periodicidad: ");
                int numero = leerEnteroPositivo(scanner, "Ingrese el número de edición: ");
                biblioteca.agregarMaterial(new Revista(codigo, titulo, anio, paginas, numero, periodicidad));
                break;
            default:
                break;
        }
    }

    private static void listarMateriales() {
        List<MaterialBiblioteca> materiales = biblioteca.getMateriales();
        System.out.println("\n--- LISTADO DE MATERIALES ---");

        Map<Boolean, Runnable> acciones = Map.of(
                true, () -> System.out.println("No hay materiales registrados en el sistema."),
                false, () -> {
                    IntStream.range(0, materiales.size())
                            .forEach(i -> System.out.printf("%d. %s%n", i + 1, materiales.get(i).ficha()));
                    System.out.printf("Total de materiales: %d%n", materiales.size());
                }
        );
        acciones.get(materiales.isEmpty()).run();
    }

    private static void buscarMaterial(Scanner scanner) {
        String codigo = leerTextoNoVacio(scanner, "Ingrese el código a buscar: ");
        Optional<MaterialBiblioteca> encontrado = biblioteca.buscar(codigo);

        System.out.println(encontrado
                .map(m -> "Material encontrado:\n" + m.ficha())
                .orElse("No se encontró ningún material con el código '" + codigo + "'."));
    }

    private static void actualizarMaterial(Scanner scanner) {
        String codigo = leerTextoNoVacio(scanner, "Ingrese el código del material a actualizar: ");
        Optional<MaterialBiblioteca> encontrado = biblioteca.buscar(codigo);

        encontrado.ifPresentOrElse(
                actual -> {
                    String nuevoTitulo = leerTextoNoVacio(scanner, "Ingrese el nuevo título: ");
                    int nuevoAnio = leerEnteroPositivo(scanner, "Ingrese el nuevo año de publicación: ");
                    int nuevasPaginas = leerEnteroPositivo(scanner, "Ingrese el nuevo número de páginas: ");

                    actual.setTitulo(nuevoTitulo);
                    actual.setAnioPublicacion(nuevoAnio);
                    actual.setPaginas(nuevasPaginas);

                    actualizarCamposEspecificos(scanner, actual);
                    System.out.println("Material actualizado correctamente:");
                    System.out.println(actual.ficha());
                },
                () -> System.out.println("No se encontró ningún material con el código '" + codigo + "'.")
        );
    }

    private static void actualizarCamposEspecificos(Scanner scanner, MaterialBiblioteca actual) {
        switch (actual.tipo()) {
            case "Libro":
                Libro libro = (Libro) actual;
                libro.setAutor(leerTextoNoVacio(scanner, "Ingrese el nuevo autor: "));
                break;
            case "Revista":
                Revista revista = (Revista) actual;
                revista.setPeriodicidad(leerTextoNoVacio(scanner, "Ingrese la nueva periodicidad: "));
                revista.setNumero(leerEnteroPositivo(scanner, "Ingrese el nuevo número de edición: "));
                break;
            default:
                break;
        }
    }

    private static void eliminarMaterial(Scanner scanner) {
        String codigo = leerTextoNoVacio(scanner, "Ingrese el código del material a eliminar: ");
        Optional<MaterialBiblioteca> encontrado = biblioteca.buscar(codigo);

        encontrado.ifPresentOrElse(
                m -> confirmarYEliminar(scanner, codigo),
                () -> System.out.println("No se encontró ningún material con el código '" + codigo + "'.")
        );
    }

    private static void confirmarYEliminar(Scanner scanner, String codigo) {
        System.out.print("¿Está seguro de eliminar el material con código '" + codigo + "'? (s/n): ");
        String confirmacion = scanner.nextLine().trim().toLowerCase();

        while (!confirmacion.equals("s") && !confirmacion.equals("n")) {
            System.out.println("Responda únicamente 's' o 'n'.");
            System.out.print("¿Está seguro de eliminar el material con código '" + codigo + "'? (s/n): ");
            confirmacion = scanner.nextLine().trim().toLowerCase();
        }

        Map<String, Runnable> acciones = Map.of(
                "s", () -> {
                    biblioteca.eliminarMaterial(codigo);
                    System.out.printf("Material eliminado. Cantidad actual de materiales: %d%n", biblioteca.getMateriales().size());
                },
                "n", () -> System.out.println("Eliminación cancelada.")
        );
        acciones.get(confirmacion).run();
    }

    private static void prestarMaterial(Scanner scanner) {
        String codigo = leerTextoNoVacio(scanner, "Ingrese el código del material a prestar: ");
        Optional<MaterialBiblioteca> encontrado = biblioteca.buscar(codigo);

        encontrado.ifPresentOrElse(
                material -> ejecutarPrestamo(scanner, codigo, material),
                () -> System.out.println("No se encontró ningún material con el código '" + codigo + "'.")
        );
    }

    private static void ejecutarPrestamo(Scanner scanner, String codigo, MaterialBiblioteca material) {
        Map<Boolean, Runnable> tipoAccion = Map.of(
                true, () -> {
                    Prestable prestable = (Prestable) material;
                    Map<Boolean, Runnable> estadoAccion = Map.of(
                            true, () -> {
                                String cedula = leerTextoNoVacio(scanner, "Ingrese la cédula del usuario: ");
                                String usuario = leerTextoNoVacio(scanner, "Ingrese el nombre del usuario: ");
                                biblioteca.registrarPrestamo(new Prestamo(cedula, usuario, material.getCodigo(), LocalDate.now()));
                                System.out.println("Préstamo realizado con éxito para el código '" + codigo + "'.");
                            },
                            false, () -> System.out.println("Préstamo rechazado: el material con código '" + codigo + "' ya se encuentra prestado.")
                    );
                    estadoAccion.get(prestable.prestar()).run();
                },
                false, () -> System.out.println("no es prestable")
        );
        tipoAccion.get(material instanceof Prestable).run();
    }

    private static void devolverMaterial(Scanner scanner) {
        String codigo = leerTextoNoVacio(scanner, "Ingrese el código del material a devolver: ");
        Optional<MaterialBiblioteca> encontrado = biblioteca.buscar(codigo);

        encontrado.ifPresentOrElse(
                material -> ejecutarDevolucion(codigo, material),
                () -> System.out.println("No se encontró ningún material con el código '" + codigo + "'.")
        );
    }

    private static void ejecutarDevolucion(String codigo, MaterialBiblioteca material) {
        Map<Boolean, Runnable> tipoAccion = Map.of(
                true, () -> {
                    Prestable prestable = (Prestable) material;
                    Map<Boolean, Runnable> estadoAccion = Map.of(
                            true, () -> System.out.println("Devolución registrada con éxito para el código '" + codigo + "'."),
                            false, () -> System.out.println("El material con código '" + codigo + "' ya estaba disponible.")
                    );
                    estadoAccion.get(prestable.devolver()).run();
                },
                false, () -> System.out.println("no es prestable")
        );
        tipoAccion.get(material instanceof Prestable).run();
    }

    private static void mostrarReportes(Scanner scanner) {
        Reportes reportes = new Reportes(biblioteca.getMateriales(), biblioteca.getPrestamos());

        System.out.println("\n--- REPORTES ---");
        System.out.println("Total de páginas: " + reportes.totalPaginas());
        System.out.println("Material más largo: " + reportes.masLargo().map(MaterialBiblioteca::ficha).orElse("Ninguno"));
        System.out.println("Resumen disponibilidad: " + reportes.resumenDisponibilidad());
        System.out.println("Promedio páginas por década: " + reportes.promedioPaginasPorDecada());
        System.out.println("Top 3 autores: " + reportes.topAutores(3));
        System.out.println("Top 3 usuarios: " + reportes.topUsuarios(3));

        String tipo = leerTextoNoVacio(scanner, "Filtrar por tipo (Libro/Revista): ");
        int desde = leerEntero(scanner, "Año desde: ");
        int hasta = leerEntero(scanner, "Año hasta: ");
        System.out.println("Por tipo y año: " + reportes.porTipoYAnio(tipo, desde, hasta).stream().map(MaterialBiblioteca::ficha).toList());

        String texto = leerTextoNoVacio(scanner, "Buscar en título o autor: ");
        System.out.println("Búsqueda: " + reportes.buscar(texto).stream().map(MaterialBiblioteca::ficha).toList());

        System.out.println("\n--- CATÁLOGO EXPORTADO ---");
        System.out.println(reportes.exportarReporte());
    }

    private static void guardarBinario() {
        try {
            servicio.guardar();
            System.out.println("Catálogo guardado correctamente en " + RUTA_BINARIO);
        } catch (IOException e) {
            System.out.println("Error al guardar el archivo binario: " + e.getMessage());
        }
    }

    private static void exportarCsv() {
        try {
            servicio.exportarCsv();
            System.out.println("Catálogo exportado correctamente a " + RUTA_CSV);
        } catch (IOException e) {
            System.out.println("Error al exportar el CSV: " + e.getMessage());
        }
    }

    private static void generarReporteTxt() {
        try {
            Path generado = servicio.generarReporte();
            System.out.println("Reporte generado correctamente en " + generado);
        } catch (IOException e) {
            System.out.println("Error al generar el reporte: " + e.getMessage());
        }
    }
}





