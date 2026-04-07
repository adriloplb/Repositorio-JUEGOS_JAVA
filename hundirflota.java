package IJ;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class hundirflota {

    // ===============================
    // CONSTANTES DEL JUEGO
    // ===============================
    private static final int TAMAÑO_TABLERO = 6;
    private static final int PUNTOS_VICTORIA = 100;


    private Scanner scanner = new Scanner(System.in);

    // ===============================
    // MAIN
    // ===============================
    public static void main(String[] args) {

        hundirflota juego = new hundirflota();

        Jugador jugador1 = new Jugador("Jugador 1", TAMAÑO_TABLERO);
        Jugador jugador2 = new Jugador("Jugador 2", TAMAÑO_TABLERO);

        // Colocación de flotas con aviso de privacidad
        juego.colocarFlota(jugador1);
        juego.colocarFlota(jugador2);

        // Inicio de la fase de disparos
        juego.faseDisparos(jugador1, jugador2);
    }

    // ===============================
    // MÉTODOS DE APOYO
    // ===============================

    // Simula limpiar la consola
    private void limpiarPantalla() {
        for (int i = 0; i < 40; i++) {
            System.out.println();
        }
    }

    // Aviso para evitar que el rival mire el tablero
    private void avisoPrivacidad(String nombreJugador) {
        limpiarPantalla();
        System.out.println("====================================");
        System.out.println("Turno de " + nombreJugador);
        System.out.println("Asegúrate de que el otro jugador NO mire");
        System.out.println("Pulsa ENTER para continuar");
        System.out.println("====================================");
        scanner.nextLine();
        limpiarPantalla();
    }

    // Petición de coordenadas con Easter Egg incluido
    private int[] pedirCoordenadas() {

        System.out.print("Introduce coordenada: ");
        String entrada = scanner.nextLine().toUpperCase();

        // Easter Egg
        if (entrada.equals("K6")) {
            System.out.println("Nada, aquí jugando");
            return pedirCoordenadas(); // No altera el turno
        }
        // Las coordenadas se ponen con un espacio en medio, ejemplo: "0 0"
        try {
            String[] partes = entrada.split(" ");
            int f = Integer.parseInt(partes[0]);
            int c = Integer.parseInt(partes[1]);
            return new int[]{f, c};
        } catch (Exception e) {
            System.out.println("Entrada inválida. Usa formato: fila columna");
            return pedirCoordenadas();
        }
    }

    // ===============================
    // COLOCACIÓN DE FLOTA
    // ===============================
    private void colocarFlota(Jugador jugador) {

        avisoPrivacidad(jugador.getNombre());

        Tablero tablero = jugador.getTablero();

        for (Barco barco : jugador.getFlota()) {

            boolean colocado = false;

            while (!colocado) {

                tablero.mostrarFlota();
                System.out.println("Colocando barco de tamaño " + barco.getTamaño());

                int[] coords = pedirCoordenadas();
                System.out.print("Orientación (H/V): ");
                char ori = scanner.nextLine().toUpperCase().charAt(0);

                colocado = tablero.colocarBarco(barco, coords[0], coords[1], ori);

                if (!colocado) {
                    System.out.println("No se puede colocar ahí. Intenta de nuevo.");
                }
            }
        }

        limpiarPantalla();
        tablero.mostrarFlota();
        System.out.println("Flota colocada correctamente.");
        System.out.println("Pulsa ENTER para continuar.");
        scanner.nextLine();
    }

    // ===============================
    // FASE DE DISPAROS
    // ===============================
    private void faseDisparos(Jugador j1, Jugador j2) {

        Jugador atacante = j1;
        Jugador defensor = j2;

        while (true) {

            avisoPrivacidad(atacante.getNombre());
            boolean sigueTurno = true;

            while (sigueTurno) {

                System.out.println(atacante.getNombre() + " - Puntos: " + atacante.getPuntos());

                // MOSTRAR TABLERO DE DISPAROS DEL ATACANTE
                System.out.println("Tablero de disparos:");
                atacante.getTableroDisparos().mostrarFlota();

                System.out.println("Introduce coordenadas de disparo:");
                int[] coords = pedirCoordenadas();

                boolean acierto = defensor.getTablero().recibirDisparo(coords[0], coords[1]);

                // REGISTRAR RESULTADO EN TABLERO DE DISPAROS DEL ATACANTE
                atacante.getTableroDisparos().marcarDisparo(coords[0], coords[1], acierto);

                if (acierto) {
                    System.out.println("¡TOCADO! +10 puntos");
                    atacante.sumarPuntos(10);
                } else {
                    System.out.println("Agua... Cambio de turno");
                    atacante.sumarPuntos(-1);
                    sigueTurno = false;
                }

                System.out.println("Puntos actuales: " + atacante.getPuntos());

                if (defensor.todosHundidos() || atacante.getPuntos() >= PUNTOS_VICTORIA) {
                    System.out.println("¡¡¡GANADOR: " + atacante.getNombre() + "!!!");
                    return;
                }
            }

            // Intercambio de turnos
            Jugador temp = atacante;
            atacante = defensor;
            defensor = temp;
        }
    }
}

// ==========================================
// CLASE BARCO
// ==========================================
class Barco {

    private int tamaño;
    private List<int[]> coordenadas;
    private int impactos;

    public Barco(int tamaño) {
        this.tamaño = tamaño;
        this.coordenadas = new ArrayList<>();
        this.impactos = 0;
    }

    public int getTamaño() {
        return tamaño;
    }

    public void setCoordenadas(List<int[]> coordenadas) {
        this.coordenadas = coordenadas;
    }

    public boolean ocupa(int f, int c) {
        for (int[] coord : coordenadas) {
            if (coord[0] == f && coord[1] == c) return true;
        }
        return false;
    }

    public void impactar() {
        impactos++;
    }

    public boolean hundido() {
        return impactos >= tamaño;
    }
}

// ==========================================
// CLASE TABLERO
// ==========================================
class Tablero {

    private int tamaño;
    private char[][] matrizFlota;

    public Tablero(int tamaño) {
        this.tamaño = tamaño;
        matrizFlota = new char[tamaño][tamaño];

        for (int i = 0; i < tamaño; i++) {
            for (int j = 0; j < tamaño; j++) {
                matrizFlota[i][j] = '~';
            }
        }
    }

    public void mostrarFlota() {
        System.out.print("  ");
        for (int i = 0; i < tamaño; i++) System.out.print(i + " ");
        System.out.println();

        for (int i = 0; i < tamaño; i++) {
            System.out.print(i + " ");
            for (int j = 0; j < tamaño; j++) {
                System.out.print(matrizFlota[i][j] + " ");
            }
            System.out.println();
        }
    }

    public boolean colocarBarco(Barco barco, int f, int c, char o) {

        List<int[]> temp = new ArrayList<>();

        for (int i = 0; i < barco.getTamaño(); i++) {
            int nf = f + (o == 'V' ? i : 0);
            int nc = c + (o == 'H' ? i : 0);

            if (nf >= tamaño || nc >= tamaño || matrizFlota[nf][nc] != '~') {
                return false;
            }
            temp.add(new int[]{nf, nc});
        }

        for (int[] pos : temp) {
            matrizFlota[pos[0]][pos[1]] = 'B';
        }

        barco.setCoordenadas(temp);
        return true;
    }

    public boolean recibirDisparo(int f, int c) {

        if (matrizFlota[f][c] == 'B') {
            matrizFlota[f][c] = 'X';
            return true;
        }
        if (matrizFlota[f][c] == '~') {
            matrizFlota[f][c] = 'O';
        }
        return false;
    }

    // Marcar disparo en el tablero de disparos
    public void marcarDisparo(int f, int c, boolean acierto) {
        if (acierto) {
            matrizFlota[f][c] = 'X'; // Tocado
        } else {
            matrizFlota[f][c] = 'O'; // Agua
        }
    }
}

// ==========================================
// CLASE JUGADOR
// ==========================================
class Jugador {

    private String nombre;
    private Tablero tablero;
    private Tablero tableroDisparos;
    private List<Barco> flota;
    private int puntos;

    public Jugador(String nombre, int tamañoTablero) {
        this.nombre = nombre;
        this.tablero = new Tablero(tamañoTablero);
        this.tableroDisparos = new Tablero(tamañoTablero);
        this.puntos = 0;

        flota = new ArrayList<>();
        flota.add(new Barco(3));
        flota.add(new Barco(2));
        flota.add(new Barco(1));
    }

    public String getNombre() {
        return nombre;
    }

    public Tablero getTablero() {
        return tablero;
    }

    public Tablero getTableroDisparos() {
        return tableroDisparos;
    }

    public List<Barco> getFlota() {
        return flota;
    }

    public int getPuntos() {
        return puntos;
    }

    public void sumarPuntos(int p) {
        puntos += p;
    }

    public boolean todosHundidos() {
        for (Barco b : flota) {
            if (!b.hundido()) return false;
        }
        return true;
    }
}

// Durante el desarrollo del programa, tuve varios problemas. Estos problemas estaban relacionados principalmente con la organización del código, el uso correcto de métodos y la coherencia entre las clases.
// En algunos momentos, añadí fragmentos de código y nuevas funcionalidades que parecían correctas. Sin embargo, al ejecutar el programa, no se detectaban o no funcionaban como esperaba. Esto se debía a que no estaban bien conectadas con el resto del código o no se llamaban correctamente desde el main.
// Estos problemas provocaron errores de compilación.