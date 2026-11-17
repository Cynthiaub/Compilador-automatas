package codigoObjeto;

import java.util.ArrayList;

import analizador.Simbolo;
import analizador.TabladeSimbolos;

public class SegDatos {
	

    private ArrayList<FilaD> tablaDatos = new ArrayList<>();

    public ArrayList<FilaD> getTablaDatos() {
        return tablaDatos;
    }

    public void generarTablaDatos(TabladeSimbolos ts) {

        tablaDatos.clear();  

        for (Simbolo s : ts.getSimbolos()) {

            int tamano = obtenerTamano(s.getEnsamblador());
            String direccion = direccionABinario16(s.getDireccion());
            String contenido = generarContenidoBinario(tamano);

            tablaDatos.add(new FilaD(
                    s.getNombre(),
                    tamano,
                    direccion,
                    contenido
            ));
        }
    }

    private int obtenerTamano(String tipo) {
    	if(tipo=="DB") {
    		return 1;
    	}
    	else { //DW
    		return 2;
    	}
    }


    private String generarContenidoBinario(int tamano) {
        int bits = tamano * 8;
        StringBuilder bin = new StringBuilder();
        for (int i = 0; i < bits; i++) {
            bin.append('0');
        }
        StringBuilder separado = new StringBuilder();
        for (int i = 0; i < bin.length(); i++) {
            if (i > 0 && i % 4 == 0) {
            	separado.append(' ');
            }
            separado.append(bin.charAt(i));
        }

        return separado.toString();
    }
    private String direccionABinario16(int direccion) {

        String bin = String.format("%16s", Integer.toBinaryString(direccion))
                       .replace(' ', '0');
        StringBuilder formateado = new StringBuilder();
        for (int i = 0; i < bin.length(); i++) {
            if (i > 0 && i % 4 == 0) {
                formateado.append(' ');
            }
            formateado.append(bin.charAt(i));
        }

        return formateado.toString();
    }
    public String buscarE(String nombre) {
        for (FilaD fila : tablaDatos) {
            if (fila.getNombre().equalsIgnoreCase(nombre)) {
                return nombre;
            }
            else {
            	return null;
            }
        }
        return null; 
    }

    public FilaD buscar(String nombre) {
        for (FilaD fila : tablaDatos) {
            if (fila.getNombre().equalsIgnoreCase(nombre)) {
                return fila;
            }
        }
        return null;
    }
    
    public void imprimirTablaCodigo() {

        for (FilaD fila : tablaDatos) {
            System.out.println(fila.getDireccion()+" | "+ fila.getContenido());
        }

        System.out.println("-----------------------------------------------");
    }
    
    public String tablaDatosToString() {
        StringBuilder sb = new StringBuilder();
        for (FilaD fila : tablaDatos) {
            sb.append(String.format("%-10s | %-10s%n",
                    fila.getDireccion(),
                    fila.getContenido()
            ));
        }
        sb.append("----------------------------------------------\n");
        return sb.toString();
    }

}

