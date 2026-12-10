import java.util.Scanner;

public class DataCenter {
    static final int MAX_EMPRESAS = 50;
    static String[] empresas = new String[MAX_EMPRESAS];
    static String[] telefonos = new String[MAX_EMPRESAS];
    static int totalEmpresas = 0;

    static final int MAX_RACKS = 50;
    static String[] idsRacks = new String[MAX_RACKS];
    static int[] capacidades = new int[MAX_RACKS];
    // false = libre; true = ocupada
    static boolean[][] ocupadas = new boolean[MAX_RACKS][42];
    static int totalRacks = 0;

    // Datos de los servidores instalados
    static final int MAX_SERVIDORES = 100;
    static String[][] servidorEnUnidad = new String[MAX_RACKS][42];
    static String[] idsServidores = new String[MAX_SERVIDORES];
    static String[] clientesServidores = new String[MAX_SERVIDORES];
    static String[] racksServidores = new String[MAX_SERVIDORES];
    static int[] unidadesInicio = new int[MAX_SERVIDORES];
    static int[] unidadesFin = new int[MAX_SERVIDORES];
    static int[] unidadesOcupadasSrv = new int[MAX_SERVIDORES];
    static int totalServidores = 0;

    public static void main(String[] args) {
        Scanner entrada = new Scanner(System.in);
        final String USUARIO_CORRECTO = "admin";
        final String CONTRASENA_CORRECTA = "12345";
        final int MAX_INTENTOS = 3;
        int intentos = 0;
        boolean acceso = false;

        System.out.println("================================");
        System.out.println("       SISTEMA DATA CENTER");
        System.out.println("================================");

        while (intentos < MAX_INTENTOS && !acceso) {
            System.out.println("\n       INICIO DE SESION");
            System.out.print("Usuario: ");
            String usuario = entrada.nextLine();
            System.out.print("Contrasena: ");
            String contrasena = entrada.nextLine();
            if (usuario.equals(USUARIO_CORRECTO) && contrasena.equals(CONTRASENA_CORRECTA)) {
                System.out.println("\nAcceso autorizado.");
                System.out.println("Bienvenido al sistema.");
                acceso = true;
            } else {
                intentos++;
                System.out.println("\nUsuario o contrasena incorrectos.");
                System.out.println("Intentos restantes: " + (MAX_INTENTOS - intentos));
            }
        }

        if (!acceso) {
            System.out.println("\nACCESO BLOQUEADO.");
            System.out.println("Ha superado el limite de intentos.");
            entrada.close();
            return;
        }

        int opcion;
        do {
            System.out.println("\n================================");
            System.out.println("       MENU DATA CENTER");
            System.out.println("================================");
            System.out.println("1. Registrar nueva empresa");
            System.out.println("2. Mostrar lista de empresas");
            System.out.println("3. Crear rack (12, 24 o 42 unidades)");
            System.out.println("4. Ver espacios de un rack");
            System.out.println("5. Listar racks");
            System.out.println("6. Instalar servidor");
            System.out.println("7. Listar servidores instalados");
            System.out.println("0. Cerrar sistema");
            System.out.print("Elige una opcion: ");
            while (!entrada.hasNextInt()) {
                System.out.print("Ingresa un numero valido: ");
                entrada.next();
            }
            opcion = entrada.nextInt();
            entrada.nextLine();
            switch (opcion) {
                case 1: registrarEmpresa(entrada); break;
                case 2: mostrarEmpresas(); break;
                case 3: crearRack(entrada); break;
                case 4: verEspacios(entrada); break;
                case 5: listarRacks(); break;
                case 6: instalarServidor(entrada); break;
                case 7: listarServidores(); break;
                case 0: System.out.println("Cerrando el sistema..."); break;
                default: System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);
        entrada.close();
    }

    public static void registrarEmpresa(Scanner entrada) {
        if (totalEmpresas >= MAX_EMPRESAS) {
            System.out.println("No hay espacio para mas empresas.");
            return;
        }
        System.out.print("Nombre de la empresa: ");
        String nombre = entrada.nextLine().trim();
        System.out.print("Telefono de contacto: ");
        String telefono = entrada.nextLine().trim();
        if (nombre.isEmpty() || telefono.isEmpty()) {
            System.out.println("Falta el nombre o el telefono.");
            return;
        }
        for (int i = 0; i < totalEmpresas; i++) {
            if (empresas[i].equalsIgnoreCase(nombre)) {
                System.out.println("Ya existe una empresa con ese nombre.");
                return;
            }
        }
        empresas[totalEmpresas] = nombre;
        telefonos[totalEmpresas] = telefono;
        totalEmpresas++;
        System.out.println("Empresa guardada correctamente.");
    }

    public static void mostrarEmpresas() {
        if (totalEmpresas == 0) {
            System.out.println("No hay empresas registradas.");
            return;
        }
        System.out.println("\n--- LISTA DE EMPRESAS ---");
        for (int i = 0; i < totalEmpresas; i++) {
            System.out.println((i + 1) + ". " + empresas[i] + " - " + telefonos[i]);
        }
    }

    public static void crearRack(Scanner sc) {
        if (totalRacks >= MAX_RACKS) {
            System.out.println("Limite de racks alcanzado.");
            return;
        }
        System.out.print("ID del rack: ");
        String id = sc.nextLine().trim();
        if (id.isEmpty() || buscarRack(id) != -1) {
            System.out.println("ID vacio o ya registrado.");
            return;
        }
        int cap = 0;
        while (cap != 12 && cap != 24 && cap != 42) {
            System.out.print("Capacidad (12, 24 o 42): ");
            if (sc.hasNextInt()) {
                cap = sc.nextInt();
                sc.nextLine();
                if (cap != 12 && cap != 24 && cap != 42)
                    System.out.println("Solo se permiten 12, 24 o 42 unidades.");
            } else {
                System.out.println("Ingresa un numero valido.");
                sc.next();
            }
        }
        idsRacks[totalRacks] = id;
        capacidades[totalRacks] = cap;
        for (int i = 0; i < cap; i++) ocupadas[totalRacks][i] = false;
        totalRacks++;
        System.out.println("Rack '" + id + "' de " + cap + "U creado.");
    }

    public static void verEspacios(Scanner sc) {
        if (totalRacks == 0) {
            System.out.println("No hay racks creados.");
            return;
        }
        listarRacks();
        System.out.print("ID del rack a revisar: ");
        String id = sc.nextLine().trim();
        int idx = buscarRack(id);
        if (idx == -1) {
            System.out.println("Rack no encontrado.");
            return;
        }
        int cap = capacidades[idx], libres = 0, cantOcupadas = 0;
        for (int i = 0; i < cap; i++) {
            if (ocupadas[idx][i]) cantOcupadas++;
            else libres++;
        }
        System.out.println("\nRack: " + idsRacks[idx] + " (" + cap + "U)");
        System.out.println("Libres: " + libres + " | Ocupadas: " + cantOcupadas);
        for (int i = 0; i < cap; i++) {
            String estado = ocupadas[idx][i] ? "OCUPADA" : "LIBRE";
            System.out.println("U" + (i + 1) + ": " + estado);
        }
    }

    public static void listarRacks() {
        if (totalRacks == 0) {
            System.out.println("No hay racks creados.");
            return;
        }
        System.out.println("\n--- RACKS ---");
        for (int i = 0; i < totalRacks; i++) {
            int libres = 0;
            for (int u = 0; u < capacidades[i]; u++) if (!ocupadas[i][u]) libres++;
            int cantOcupadas = capacidades[i] - libres;
            System.out.println((i + 1) + ". " + idsRacks[i] + " | " + capacidades[i]
                    + "U | Libres: " + libres + " | Ocupadas: " + cantOcupadas);
        }
    }

    public static int buscarRack(String id) {
        for (int i = 0; i < totalRacks; i++)
            if (idsRacks[i].equalsIgnoreCase(id)) return i;
        return -1;
    }

    // Instala un servidor en un rango continuo de unidades libres.
    public static void instalarServidor(Scanner sc) {
        System.out.println("\n==================================");
        System.out.println("     INSTALACION DE SERVIDORES");
        System.out.println("==================================");

        if (totalEmpresas == 0) {
            System.out.println("No hay empresas clientes registradas. Registra una primero.");
            return;
        }
        if (totalRacks == 0) {
            System.out.println("No hay racks creados. Crea un rack primero.");
            return;
        }
        if (totalServidores >= MAX_SERVIDORES) {
            System.out.println("Se alcanzo el limite de servidores.");
            return;
        }

        System.out.println("\nEmpresas clientes:");
        for (int i = 0; i < totalEmpresas; i++) {
            System.out.println((i + 1) + ". " + empresas[i]);
        }
        System.out.print("Selecciona el numero de la empresa cliente: ");
        int numCliente = leerEnteroServidor(sc);
        if (numCliente < 1 || numCliente > totalEmpresas) {
            System.out.println("Seleccion de empresa no valida.");
            return;
        }
        String clienteElegido = empresas[numCliente - 1];

        System.out.print("ID o nombre del servidor: ");
        String idServidor = sc.nextLine().trim();
        if (idServidor.isEmpty()) {
            System.out.println("El ID del servidor no puede estar vacio.");
            return;
        }
        for (int i = 0; i < totalServidores; i++) {
            if (idsServidores[i].equalsIgnoreCase(idServidor)) {
                System.out.println("Ya existe un servidor con ese ID.");
                return;
            }
        }

        System.out.print("Cuantas unidades ocupa el servidor (1 o mas): ");
        int cantUnidades = leerEnteroServidor(sc);
        if (cantUnidades < 1) {
            System.out.println("Cada servidor debe ocupar al menos 1 unidad.");
            return;
        }

        System.out.println("\nRacks disponibles:");
        for (int i = 0; i < totalRacks; i++) {
            int libres = 0;
            for (int u = 0; u < capacidades[i]; u++) {
                if (!ocupadas[i][u]) libres++;
            }
            System.out.println("- " + idsRacks[i] + " (" + capacidades[i]
                    + "U | Libres: " + libres + ")");
        }

        System.out.print("Ingresa el ID del rack donde instalaras el servidor: ");
        String idRack = sc.nextLine().trim();
        int idxRack = buscarRack(idRack);
        if (idxRack == -1) {
            System.out.println("Rack no encontrado.");
            return;
        }

        int capRack = capacidades[idxRack];
        System.out.print("Unidad inicial (1 a " + capRack + "): ");
        int unidadInicio = leerEnteroServidor(sc);
        int idxInicio = unidadInicio - 1;
        int idxFin = idxInicio + cantUnidades;
        if (idxInicio < 0 || idxFin > capRack) {
            System.out.println("Error: el servidor de " + cantUnidades
                    + "U no cabe desde la unidad " + unidadInicio
                    + " en un rack de " + capRack + "U.");
            return;
        }

        for (int i = idxInicio; i < idxFin; i++) {
            if (ocupadas[idxRack][i]) {
                String srvActual = servidorEnUnidad[idxRack][i];
                System.out.println("Error: la unidad " + (i + 1)
                        + " ya esta ocupada" + (srvActual != null
                        ? " por '" + srvActual + "'" : "") + ".");
                return;
            }
        }

        // Se actualizan ambos arreglos para que todos los modulos vean la ocupacion.
        for (int i = idxInicio; i < idxFin; i++) {
            ocupadas[idxRack][i] = true;
            servidorEnUnidad[idxRack][i] = idServidor;
        }

        int unidadFin = unidadInicio + cantUnidades - 1;
        idsServidores[totalServidores] = idServidor;
        clientesServidores[totalServidores] = clienteElegido;
        racksServidores[totalServidores] = idsRacks[idxRack];
        unidadesInicio[totalServidores] = unidadInicio;
        unidadesFin[totalServidores] = unidadFin;
        unidadesOcupadasSrv[totalServidores] = cantUnidades;
        totalServidores++;

        System.out.println("\nServidor '" + idServidor + "' instalado en el rack '"
                + idsRacks[idxRack] + "' (U" + unidadInicio + " a U" + unidadFin
                + ") para '" + clienteElegido + "'.");
    }

    public static int leerEnteroServidor(Scanner sc) {
        String dato = sc.nextLine().trim();
        try {
            return Integer.parseInt(dato);
        } catch (NumberFormatException e) {
            System.out.println("Debes ingresar un numero entero valido.");
            return -1;
        }
    }

    public static void listarServidores() {
        if (totalServidores == 0) {
            System.out.println("No hay servidores instalados.");
            return;
        }
        System.out.println("\n--- SERVIDORES INSTALADOS ---");
        for (int i = 0; i < totalServidores; i++) {
            System.out.println((i + 1) + ". " + idsServidores[i]
                    + " | Cliente: " + clientesServidores[i]
                    + " | Rack: " + racksServidores[i]
                    + " | Unidades: U" + unidadesInicio[i] + " a U" + unidadesFin[i]
                    + " (" + unidadesOcupadasSrv[i] + "U)");
        }
    }
}