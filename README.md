# Compilador-automatas

Compilador desarrollado en **Java** con interfaz gráfica para la materia de Autómatas / Lenguajes y Autómatas. Toma un programa escrito en un lenguaje sencillo (inspirado en Java) y recorre todas las fases de compilación: análisis léxico, sintáctico, semántico, código intermedio (ensamblador) y código objeto (binario).

**Autora:** Cynthia Urías Beltrán · Grupo 12:00 – 1:00

![Interfaz del compilador](docs/interfaz.png)

## Características

- **Scanner (análisis léxico):** genera la tabla de tokens con su tipo y línea (`PAL-RESERVADA`, `ID`, `LLAVE-A`, `PUNTO-COMA`, `SIM-ASIGNACION`, `NUM-ENTERO`, `PARENTESIS-A`, `OP-MAYOR-QUE`, etc.).
- **Parser (análisis sintáctico):** valida el programa contra la gramática del lenguaje.
- **Semántico:** usa una tabla de símbolos para detectar errores como variables no declaradas.
- **Código intermedio:** genera ensamblador para 8086 (`.MODEL small`, `.STACK`, `.DATA`, `.CODE`).
- **Código objeto:** traduce las instrucciones a binario.
- **Interfaz gráfica** con numeración de líneas, paneles de tokens, errores, código intermedio y código objeto, y botones para abrir archivo, limpiar y salir.

## Estructura del proyecto

```
Compilador/
├── bin/                      # Clases compiladas
└── src/
    ├── Ejemplos/             # Programas de prueba
    ├── GUI/
    │   ├── App.java          # Punto de entrada
    │   ├── Interfaz.java     # Ventana principal
    │   └── NumeroLinea.java  # Numeración de líneas del editor
    ├── analizador/
    │   ├── AnalisisLexico.java
    │   ├── AnalisisSintactico.java
    │   ├── CodigoIntermedio.java
    │   ├── Simbolo.java
    │   ├── TabladeSimbolos.java
    │   └── Token.java
    └── module-info.java
```

## Requisitos

- JDK 9 o superior (el proyecto usa `module-info.java`). Ajusta esta línea a la versión que uses.

## Instalación y ejecución

```bash
git clone https://github.com/Cynthiaub/Compilador-automatas.git
cd Compilador-automatas/Compilador/src
javac -d ../bin module-info.java GUI/*.java analizador/*.java
java -cp ../bin GUI.App
```

También puedes abrir la carpeta `Compilador` en un IDE (Eclipse, NetBeans, IntelliJ) y ejecutar `App.java`.

## Uso

1. Escribe tu programa en el panel **Programa a analizar** o usa **Abrir archivo** (hay ejemplos en `src/Ejemplos`).
2. Presiona los botones en orden: **Scanner → Parser → Semantico → Codigo interm. → Codigo objeto**.
3. Revisa los resultados en cada panel. Si hay errores, aparecen en **Errores**.
4. **Limpiar** reinicia todos los paneles.

### Ejemplo

Entrada:

```
Class c {
    int x;
    x = 9;

    if (x > 5) {
        print x;
    }
}
```

Salida de código intermedio:

```asm
        	 TITLE 	c
	 .MODEL 	 small 
	 .STACK 	 100h 
	 .DATA
	x	DW 	 ?
	 .CODE
 main PROC
	 MOV 	 AX, 9
	 MOV 	 x, AX


	 MOV 	 AX, 	 x
	 CMP 	 AX, 	 5
	 JLE 	 fin_if_1
	 ; codigo si la condicion if(x>5) se cumple

	 MOV 	 AX, x
	 CALL NUM_IMP

fin_if_1:
	 MOV AH, 4Ch
	 INT 21h
main endp
NUM_IMP	PROC
	PUSH	AX
	PUSH	BX
	PUSH	CX
	PUSH	DX
	MOV	CX, 0
	MOV	BX, 10

CICLO_DIV:
	 XOR	DX, DX
	 DIV	BX
	PUSH	DX
	INC	CX
	CMP	AX, 0
		JNE	CICLO_DIV
CICLO_IMPRIMIR:
		POP	DX
	ADD	DL, '0'
	MOV	AH, 2
	INT	21h
	LOOP	CICLO_IMPRIMIR
	MOV	DL, 13
	MOV	AH, 2
	INT	21h
	MOV	DL, 10
	MOV	AH, 2
	INT	21h
	POP	DX
	POP	CX
	POP	BX
	POP	AX
	RET
NUM_IMP	ENDP
end main

```

Árbol de derivación del programa de ejemplo:

![Árbol de derivación](docs/arbol-ejemplo.png)

## Gramática del lenguaje

```
Programa   → Class Id { ListaDecl* }
ListaDecl  → [ Decl ]*
Decl       → Tipo Id ;
           | Id = Valor ;
           | if ( Condición ) { ListaDecl* }
           | for ( Id = Valor ; Condición ; Iteración ) { ListaDecl* }
           | while ( Condición ) { ListaDecl* }
           | print Id ;
Tipo       → int | boolean | float
Id         → Letra [ Letra | Digito ]*
Valor      → Id | Número | ( Valor OpA Valor ) | Af
Af         → True | False
Condición  → [ Id | Número ] OpR [ Id | Número ]
Iteración  → Id++ | Id--
Texto      → [ Letra | Símbolo | Digito ]*
Letra   → A | B | ... | Z | a | b | ... | z
Digito  → 0 | 1 | 2 | ... | 9
Número  → Digito+ | Digito+ . Digito+
OpA     → + | - | = | * | /
OpR     → < | > | == | != | <= | >=
```

## Tabla de conversión a binario (código objeto)

Notación: `d` = dirección, `w` = tamaño palabra, `s` = signo extendido, `oo` = modo, `rrr` = registro, `mmm` = registro/memoria, `desp` = desplazamiento, `datos` = valor inmediato.
`REG` = registro, `MEM` = memoria, `VI` = valor inmediato, `ACU` = acumulador.

### Aritméticas

| Instrucción | Variante | Binario |
|---|---|---|
| `ADD` | REG,REG / REG,MEM / MEM,REG | `000000dw oorrrmmm desp` |
| `ADD` | REG,VI / MEM,VI | `100000sw oo000mmm desp datos` |
| `SUB` | REG,REG / REG,MEM / MEM,REG | `000101dw oorrrmmm desp` |
| `SUB` | REG,VI / MEM,VI | `1111011w oo101mmm desp` |
| `MUL` | REG / MEM | `1111011w oo100mmm desp` |
| `DIV` | REG / MEM | `1111011w oo110mmm desp` |
| `XOR` | REG,REG / MEM,REG / REG,MEM | `000110dw oorrrmmm desp` |
| `XOR` | REG,VI / MEM,VI | `100000sw oo110mmm desp datos` |
| `INC` | REG / MEM | `1111111w oo000mmm desp` |

### Transferencia

| Instrucción | Variante | Binario |
|---|---|---|
| `MOV` | REG,REG / MEM,REG / REG,MEM | `100010dw oorrrmmm desp` |
| `MOV` | MEM,VI | `1100011w oo000mmm datos desp` |
| `MOV` | REG,VI | `1011wrrr datos` |
| `MOV` | MEM,ACU / ACU,MEM | `101000dw desp` |
| `LEA` | REG,MEM | `10001101 oorrrmmm desp` |
| `INT` | TIPO | `11001101 tipo` |
| `PUSH` | REG | `01010rrr` |
| `PUSH` | MEM | `11111111 oo110mmm desp` |
| `PUSH` | SEG | `00001111 10sss000` |
| `PUSH` | VI | `011010s0 datos` |
| `POP` | REG | `01011rrr` |
| `POP` | MEM | `10001111 oo000mmm desp` |

### Condicional

| Instrucción | Variante | Binario |
|---|---|---|
| `CMP` | REG,REG / MEM,REG / REG,MEM | `001110dw oorrrmmm desp` |
| `CMP` | REG,VI / MEM,VI | `100000sw oo111mmm desp datos` |

### Saltos

| Instrucción | Operador | Variante | Binario |
|---|---|---|---|
| `JMP` | | Etiqueta corto | `11101011 desp` |
| `JMP` | | Etiqueta cercano | `11101001 desp` |
| `JMP` | | Etiqueta lejano | `11101010 desp` |
| `JMP` | | REG | `11111111 oo100mmm` |
| `JE` | `==` | Desp. 8 bits / 16 bits | `01110100` / `00001111 10000100` |
| `JNE` | `!=` | Desp. 8 bits / 16 bits | `01110101` / `00001111 10000101` |
| `JG` | `>` | Desp. 8 bits / 16 bits | `01111111` / `00001111 10001111` |
| `JGE` | `>=` | Desp. 8 bits / 16 bits | `01111101` / `00001111 10001101` |
| `JL` | `<` | Desp. 8 bits / 16 bits | `01111100` / `00001111 10001100` |
| `JLE` | `<=` | Desp. 8 bits / 16 bits | `01111110` / `00001111 10001110` |

## Autora

**Cynthia Urías Beltrán** — [@Cynthiaub](https://github.com/Cynthiaub)
