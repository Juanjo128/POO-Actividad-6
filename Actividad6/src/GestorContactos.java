import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

public class GestorContactos {

    private final File archivo;

    public GestorContactos(String rutaArchivo) {
        this.archivo = new File(rutaArchivo);
    }

    public String crearContacto(String nuevoNombre, long nuevoNumero) throws IOException {
        if (!archivo.exists()) {
            archivo.createNewFile();
        }

        try (RandomAccessFile raf = new RandomAccessFile(archivo, "rw")) {
            boolean existe = false;
            String linea;

            while (raf.getFilePointer() < raf.length()) {
                linea = raf.readLine();
                String[] partes = linea.split("!");
                if (partes.length < 2) continue;

                String nombre = partes[0];
                long numero = Long.parseLong(partes[1]);

                if (nombre.equalsIgnoreCase(nuevoNombre) || numero == nuevoNumero) {
                    existe = true;
                    break;
                }
            }

            if (!existe) {
                raf.seek(raf.length());
                String registro = nuevoNombre + "!" + nuevoNumero;
                raf.writeBytes(registro);
                raf.writeBytes(System.lineSeparator());
                return "Contacto guardado exitosamente.";
            } else {
                return "Error: El nombre o el número ya existen en el archivo.";
            }
        }
    }


    public String leerContactos(String nombreBuscado) throws IOException {
        if (!archivo.exists()) {
            return "El archivo de contactos aún no existe.";
        }

        StringBuilder resultado = new StringBuilder();
        boolean encontrado = false;

        try (RandomAccessFile raf = new RandomAccessFile(archivo, "r")) {
            String linea;
            while (raf.getFilePointer() < raf.length()) {
                linea = raf.readLine();
                String[] partes = linea.split("!");
                if (partes.length < 2) continue;

                String nombre = partes[0];
                String numero = partes[1];

                if (nombreBuscado == null || nombreBuscado.trim().isEmpty()) {
                    resultado.append("Nombre: ").append(nombre)
                             .append("  |  Número: ").append(numero).append("\n");
                    encontrado = true;
                } else if (nombre.equalsIgnoreCase(nombreBuscado.trim())) {
                    resultado.append("Contacto encontrado:\nNombre: ").append(nombre)
                             .append("\nNúmero: ").append(numero);
                    encontrado = true;
                    break;
                }
            }
        }

        if (!encontrado) {
            return (nombreBuscado == null || nombreBuscado.trim().isEmpty())
                    ? "No hay contactos registrados."
                    : "No se encontró ningún contacto con el nombre: " + nombreBuscado;
        }
        return resultado.toString();
    }


    public String actualizarContacto(String nombreObjetivo, long nuevoNumero) throws IOException {
        if (!archivo.exists()) {
            return "El archivo no existe.";
        }

        boolean encontrado = false;
        try (RandomAccessFile raf = new RandomAccessFile(archivo, "r")) {
            String linea;
            while (raf.getFilePointer() < raf.length()) {
                linea = raf.readLine();
                String[] partes = linea.split("!");
                if (partes.length >= 2 && partes[0].equalsIgnoreCase(nombreObjetivo)) {
                    encontrado = true;
                    break;
                }
            }
        }

        if (!encontrado) {
            return "El contacto '" + nombreObjetivo + "' no existe.";
        }

        File archivoTemp = new File("temp.txt");
        try (RandomAccessFile raf = new RandomAccessFile(archivo, "rw");
             RandomAccessFile tmpRaf = new RandomAccessFile(archivoTemp, "rw")) {

            String linea;
            while (raf.getFilePointer() < raf.length()) {
                linea = raf.readLine();
                String[] partes = linea.split("!");
                if (partes.length < 2) continue;

                if (partes[0].equalsIgnoreCase(nombreObjetivo)) {
                    linea = partes[0] + "!" + nuevoNumero;
                }
                tmpRaf.writeBytes(linea);
                tmpRaf.writeBytes(System.lineSeparator());
            }

            raf.seek(0);
            tmpRaf.seek(0);

            while (tmpRaf.getFilePointer() < tmpRaf.length()) {
                raf.writeBytes(tmpRaf.readLine());
                raf.writeBytes(System.lineSeparator());
            }
            raf.setLength(tmpRaf.length());
        }

        archivoTemp.delete();
        return "Contacto actualizado correctamente.";
    }

  
    public String eliminarContacto(String nombreObjetivo) throws IOException {
        if (!archivo.exists()) {
            return "El archivo no existe.";
        }

        boolean encontrado = false;
        try (RandomAccessFile raf = new RandomAccessFile(archivo, "r")) {
            String linea;
            while (raf.getFilePointer() < raf.length()) {
                linea = raf.readLine();
                String[] partes = linea.split("!");
                if (partes.length >= 2 && partes[0].equalsIgnoreCase(nombreObjetivo)) {
                    encontrado = true;
                    break;
                }
            }
        }

        if (!encontrado) {
            return "El contacto '" + nombreObjetivo + "' no existe.";
        }

        File archivoTemp = new File("temp.txt");
        try (RandomAccessFile raf = new RandomAccessFile(archivo, "rw");
             RandomAccessFile tmpRaf = new RandomAccessFile(archivoTemp, "rw")) {

            String linea;
            while (raf.getFilePointer() < raf.length()) {
                linea = raf.readLine();
                String[] partes = linea.split("!");
                if (partes.length < 2) continue;

                if (partes[0].equalsIgnoreCase(nombreObjetivo)) {
                    continue; // Omite el contacto a eliminar
                }
                tmpRaf.writeBytes(linea);
                tmpRaf.writeBytes(System.lineSeparator());
            }

            raf.seek(0);
            tmpRaf.seek(0);

            while (tmpRaf.getFilePointer() < tmpRaf.length()) {
                raf.writeBytes(tmpRaf.readLine());
                raf.writeBytes(System.lineSeparator());
            }
            raf.setLength(tmpRaf.length());
        }

        archivoTemp.delete();
        return "Contacto eliminado correctamente.";
    }
}