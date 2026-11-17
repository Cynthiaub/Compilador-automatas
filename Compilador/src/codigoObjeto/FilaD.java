package codigoObjeto;

public class FilaD{
    String nombre;
    int tamano;        // DB = 1, DW = 2
    String direccion;     // offset dentro del .DATA
    String contenido;  // binario

    FilaD(String nombre, int tamano, String direccion, String contenido) {
        this.nombre = nombre;
        this.tamano = tamano;
        this.direccion = direccion;
        this.contenido = contenido;
    }

    public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public int getTamano() {
		return tamano;
	}

	public void setTamano(int tamano) {
		this.tamano = tamano;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public String getContenido() {
		return contenido;
	}

	public void setContenido(String contenido) {
		this.contenido = contenido;
	}

	@Override
    public String toString() {
        return String.format("%-10s | %-6d | %-8s | %s",
                nombre, tamano, "0x" + direccion, contenido);
    }
}
