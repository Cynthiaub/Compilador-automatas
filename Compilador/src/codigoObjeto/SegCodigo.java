
package codigoObjeto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*en el segmento de codigo creamos una tabla la cual contiene 
 * 
 */
public class SegCodigo {

	private StringBuilder codigo = new StringBuilder();
    private SegDatos sd;
    private ArrayList<FilaC> tablaCodigo = new ArrayList<>();
    private final Map<String, Integer> etiquetaOffset = new HashMap<>(); 
    private final List<Line> parsedLines = new ArrayList<>();
    private int contadorDireccion = 0;
    
    public String tablaSC;

    private static class Line {
        String etiqueta;
        String instruccion;
        String operandos;
        String tipo;    
        int offset;     
        int size;      
        String assembled;
    }

    public void cargarPrograma(String programa, SegDatos segdatos) {
        sd = segdatos;
        tablaCodigo.clear();
        etiquetaOffset.clear();
        parsedLines.clear();
        contadorDireccion = 0;

        String[] lines = programa.split("\\r?\\n");
        for (String raw : lines) {
            String linea = raw.trim();
            if (linea.isEmpty() || linea.startsWith(";")) continue;

            Line ln = new Line();
            ln.etiqueta = "";
            ln.instruccion = "";
            ln.operandos = "";
            ln.tipo = "sin-op";
            ln.offset = contadorDireccion;

            
            if (linea.contains(":")) {
                String[] parts = linea.split(":", 2);
                ln.etiqueta = parts[0].trim();
                linea = parts.length > 1 ? parts[1].trim() : "";
                if (!ln.etiqueta.isEmpty()) {
                    etiquetaOffset.put(ln.etiqueta, contadorDireccion);
                }
            }
            if (linea.matches("(?i)\\s*\\w+\\s+PROC\\b.*")) { 
                String[] parts = linea.trim().split("\\s+");
                if (parts.length >= 2 && parts[1].equalsIgnoreCase("PROC")) {
                    ln.etiqueta = parts[0].trim();
                    etiquetaOffset.put(ln.etiqueta, contadorDireccion);
                    linea = linea.replaceFirst("(?i)" + parts[0] + "\\s+PROC", "").trim();
                }
            }

            if (linea.isEmpty()) {
                ln.size = 0;
                parsedLines.add(ln);
                continue;
            }
            if (linea.contains(".code") || linea.contains("ENDP") || linea.contains("main")) {
                continue;
            }

            String[] toks = linea.split("\\s+", 2);
            ln.instruccion = toks[0].toUpperCase();
            ln.operandos = toks.length > 1 ? toks[1].trim() : "";
            ln.tipo = detectarTipo(ln.operandos, sd);
            ln.size = estimarTamano(ln.instruccion, ln.tipo, ln.operandos);
            ln.offset = contadorDireccion;

            parsedLines.add(ln);
            contadorDireccion += ln.size;
        }
        for (Line ln : parsedLines) {
            ln.assembled = ensamblarLinea(ln, sd);
            String offsetBin = direccionABinario16(ln.offset);
            tablaCodigo.add(new FilaC(
                    ln.instruccion == null ? "" : ln.instruccion,
                    ln.etiqueta == null ? "" : ln.etiqueta,
                    ln.size,
                    ln.offset,
                    offsetBin,
                    ln.assembled == null ? "" : ln.assembled,
                    ln.tipo,
                    ln.operandos
            ));
        }
        for (FilaC fila : tablaCodigo) {
        	SegundaVuelta(fila);
        }
    }
    private void SegundaVuelta(FilaC fila) {

        String inst = fila.getInstruccion();
        String ops = fila.getDatos();
        String desp = "";
        if (requiereDesplazamiento(inst)) {
            desp = calcularDespSaltos(ops, fila.getDireccion(), fila.getTamano());
        }

        fila.setDesp(desp);
    }
    private String ensamblarLinea(Line ln, SegDatos sd) {
        String inst = ln.instruccion == null ? "" : ln.instruccion.toUpperCase();
        String ops = ln.operandos == null ? "" : ln.operandos;

        // Instrucciones
        switch (inst) {
            case "RET":
                return formatBits("11000011"); 
            case "PUSH":
                return formatBits("01010" + reg3(ops));
            case "POP":
                return formatBits("01011" + reg3(ops));
            case "INT":
                int immInt = parseImmediateSafe(ops);
                return formatBits("11001101") + " " + formatByteBits(immInt);
            case "CALL":
            	return formatBits("11101000") ;
            case "JMP":
            	return formatBits("11101011");
            case "JE":
            	return formatBits("0000111110000100");
            case "JNE":
            	return formatBits("0000111110000101");
            case "JL":
            	return formatBits("0000111110001100");
            case "JGE":
            	return formatBits("0000111110001101");
            case "JLE":
            	return formatBits("0000111110001110");
            case "JG":
            	return formatBits("0000111110001111");
            case "LOOP":
                return formatBits("11100010") ;
            case "MOV":
            case "ADD":
            case "SUB":
            case "XOR":
            case "CMP":
            case "MUL":
            case "DIV":
                return generarOpcodeGeneral(inst, ops, ln, sd);

            default:
                return formatBits("00000000");
        }
    }
    //para operaciones con distintos modos de direccionamiento
    private String generarInstrucciones(String inst, String ops, Line ln, SegDatos sd) {
    	inst = inst.toUpperCase();
        String op1 = "";
        String op2 = "";
        if (ops != null && ops.contains(",")) {
            String[] p = ops.split(",", 2);
            op1 = p[0].trim();
            op2 = p.length > 1 ? p[1].trim() : "";
        } else {
            op1 = ops != null ? ops.trim() : "";
            op2 = "";
        }
        int sizeBits = tamOperacion(op1, op2, sd); 
        String W = sizeBits == 8 ? "0" : "1";
        
        if (esRegistro(op1) && esInmediato(op2)) {
            String regbits = reg3(op1);
            String opcode = "1011" + W + regbits; 
            int imm = parseImmediateSafe(op2);
            if (sizeBits == 8) return formatBits(opcode) + " " + formatByteBits(imm);
            else return formatBits(opcode) + " " + formatWordBits(imm);
        }

        if ((esMemoria(op1) || esVariableDirecta(op1, sd)) && esInmediato(op2)) {
            boolean isByte = sizeBits == 8;
            String prefix = isByte ? "11000110" : "11000111"; 
            String modrm = modRMWithRegField(op1, "000", sizeBits, sd);
            int imm = parseImmediateSafe(op2);
            return formatBits(prefix) + " " + modrm + " " + (isByte ? formatByteBits(imm) : formatWordBits(imm));
        }
        String D = (esRegistro(op1) && esRegistro(op2)) || (esRegistro(op1) && (esMemoria(op2) || esVariableDirecta(op2, sd))) ? "1" : "0";
        String base = "100010" + D + W;
        String modrm = modRM(op1, op2, sizeBits, sd);
        return formatBits(base) + " " + modrm;
        
    	//return formatBits("00000000");
    }
    private String generarOpcodeGeneral(String inst, String ops, Line ln, SegDatos sd) {
        inst = inst.toUpperCase();
        String op1 = "";
        String op2 = "";
        if (ops != null && ops.contains(",")) {
            String[] p = ops.split(",", 2);
            op1 = p[0].trim();
            op2 = p.length > 1 ? p[1].trim() : "";
        } else {
            op1 = ops != null ? ops.trim() : "";
            op2 = "";
        }

        int sizeBits = tamOperacion(op1, op2, sd); 
        String W = sizeBits == 8 ? "0" : "1";

        switch (inst) {
            case "MOV":
                return generarMov(op1, op2, W, sizeBits, sd);
            case "ADD":
                return generarAdd(op1, op2, W, sizeBits, sd);
            case "SUB":
                return generarSub(op1, op2, W, sizeBits, sd);
            case "XOR":
                return generarXor(op1, op2, W, sizeBits, sd);
            case "CMP":
                return generarCmp(op1, op2, W, sizeBits, sd);
            case "MUL":
            case "DIV":
                return generarMulDiv(inst, op1, sizeBits, sd);
            default:
                return formatBits("00000000");
        }
    }

    private String generarMov(String op1, String op2, String W, int sizeBits, SegDatos sd) {

        if (esRegistro(op1) && esInmediato(op2)) {
            String regbits = reg3(op1);
            String opcode = "1011" + W + regbits; 
            int imm = parseImmediateSafe(op2);
            if (sizeBits == 8) return formatBits(opcode) + " " + formatByteBits(imm);
            else return formatBits(opcode) + " " + formatWordBits(imm);
        }

        if ((esMemoria(op1) || esVariableDirecta(op1, sd)) && esInmediato(op2)) {
            boolean isByte = sizeBits == 8;
            String prefix = isByte ? "11000110" : "11000111"; 
            String modrm = modRMWithRegField(op1, "000", sizeBits, sd);
            int imm = parseImmediateSafe(op2);
            return formatBits(prefix) + " " + modrm + " " + (isByte ? formatByteBits(imm) : formatWordBits(imm));
        }
        String D = (esRegistro(op1) && esRegistro(op2)) || (esRegistro(op1) && (esMemoria(op2) || esVariableDirecta(op2, sd))) ? "1" : "0";
        String base = "100010" + D + W;
        String modrm = modRM(op1, op2, sizeBits, sd);
        return formatBits(base) + " " + modrm;
    }

    private String generarAdd(String op1, String op2, String W, int sizeBits, SegDatos sd) {
        if (esRegistro(op1) && esInmediato(op2)) {
            String base = "100000" + W; // 80/81
            String modrm = modRMWithRegField(op1, "000", sizeBits, sd);
            int imm = parseImmediateSafe(op2);
            return formatBits(base) + " " + modrm + " " + (sizeBits == 8 ? formatByteBits(imm) : formatWordBits(imm));
        }
        String D = (esRegistro(op1) && esRegistro(op2)) || (esRegistro(op1) && (esMemoria(op2) || esVariableDirecta(op2, sd))) ? "1" : "0";
        String base = "000000" + D + W;
        String modrm = modRM(op1, op2, sizeBits, sd);
        return formatBits(base) + " " + modrm;
    }

    private String generarSub(String op1, String op2, String W, int sizeBits, SegDatos sd) {
        if (esRegistro(op1) && esInmediato(op2)) {
            String base = "100000" + W;
            String modrm = modRMWithRegField(op1, "101", sizeBits, sd);
            int imm = parseImmediateSafe(op2);
            return formatBits(base) + " " + modrm + " " + (sizeBits == 8 ? formatByteBits(imm) : formatWordBits(imm));
        }
        String D = (esRegistro(op1) && esRegistro(op2)) || (esRegistro(op1) && (esMemoria(op2) || esVariableDirecta(op2, sd))) ? "1" : "0";
        String base = "001010" + D + W;
        String modrm = modRM(op1, op2, sizeBits, sd);
        return formatBits(base) + " " + modrm;
    }

    private String generarXor(String op1, String op2, String W, int sizeBits, SegDatos sd) {
        String D = (esRegistro(op1) && esRegistro(op2)) || (esRegistro(op1) && (esMemoria(op2) || esVariableDirecta(op2, sd))) ? "1" : "0";
        String base = "001100" + D + W;
        String modrm = modRM(op1, op2, sizeBits, sd);
        return formatBits(base) + " " + modrm;
    }

    private String generarCmp(String op1, String op2, String W, int sizeBits, SegDatos sd) {
        if (esRegistro(op1) && esInmediato(op2)) {
            String base = "100000" + W;
            String modrm = modRMWithRegField(op1, "111", sizeBits, sd); 
            int imm = parseImmediateSafe(op2);
            return formatBits(base) + " " + modrm + " " + (sizeBits == 8 ? formatByteBits(imm) : formatWordBits(imm));
        }
        String D = (esRegistro(op1) && esRegistro(op2)) || (esRegistro(op1) && (esMemoria(op2) || esVariableDirecta(op2, sd))) ? "1" : "0";
        String base = "001110" + D + W;
        String modrm = modRM(op1, op2, sizeBits, sd);
        return formatBits(base) + " " + modrm;
    }

    private String generarMulDiv(String inst, String op, int sizeBits, SegDatos sd) {
        boolean isByte = sizeBits == 8;
        String prefix = isByte ? "11110110" : "11110111"; 
        int subcode = inst.equals("MUL") ? 4 : 6;
        String modrm = modRMForSingleOperand(op, subcode, sizeBits, sd);
        return formatBits(prefix) + " " + modrm;
    }

    // ----------------------------
    // MOD-RM 
    private String modRM(String op1, String op2, int tamBits, SegDatos sd) {
        boolean r1 = esRegistro(op1);
        boolean r2 = esRegistro(op2);
        boolean m1 = esMemoria(op1);
        boolean m2 = esMemoria(op2);
        boolean v1 = esVariableDirecta(op1, sd);
        boolean v2 = esVariableDirecta(op2, sd);

        // reg-reg
        if (r1 && r2) {
            String mod = "11";
            String reg = reg3(op2);
            String rm  = reg3(op1);
            return groupBits(mod + reg + rm);
        }
        // reg, mem
        if (esRegistro(op1) && (m2 || v2)) {
            String reg = reg3(op1);
            if (m2) return modrmMem(op2, reg, tamBits, sd);
            else return modrmDirectVariable(op2, reg, tamBits, sd);
        }
        // mem, reg
        if ((m1 || v1) && esRegistro(op2)) {
            String reg = reg3(op2);
            if (m1) return modrmMem(op1, reg, tamBits, sd);
            else return modrmDirectVariable(op1, reg, tamBits, sd);
        }
        return groupBits("00000000");
    }

    private String modRMWithRegField(String memOrReg, String regField3, int tamBits, SegDatos sd) {
        if (esRegistro(memOrReg)) {
            String mod = "11";
            String rm = reg3(memOrReg);
            return groupBits(mod + regField3 + rm);
        }
        if (esMemoria(memOrReg)) {
            return modrmMem(memOrReg, regField3, tamBits, sd);
        }
        if (esVariableDirecta(memOrReg, sd)) {
            return modrmDirectVariable(memOrReg, regField3, tamBits, sd);
        }
        return groupBits("00" + regField3 + "000");
    }

    private String modRMForSingleOperand(String op, int subcode, int tamBits, SegDatos sd) {
        String regField = String.format("%3s", Integer.toBinaryString(subcode)).replace(' ', '0');
        if (esRegistro(op)) {
            String mod = "11";
            String rm = reg3(op);
            return groupBits(mod + regField + rm);
        } else if (esMemoria(op)) {
            return modrmMem(op, regField, tamBits, sd);
        } else {
            return modrmDirectVariable(op, regField, tamBits, sd);
        }
    }

    private String modrmMem(String memOp, String regField3, int tamBits, SegDatos sd) {
        String inside = memOp.substring(memOp.indexOf('[')+1, memOp.indexOf(']')).trim();
        String base = inside;
        int disp = 0;
        boolean hasDisp = false;

        if (inside.contains("+")) {
            String[] parts = inside.split("\\+");
            base = parts[0].trim();
            String dispStr = parts[1].trim();
            disp = parseNumber(dispStr);
            hasDisp = true;
        }

        String rm;
        switch (base.toUpperCase()) {
            case "BX+SI": rm = "000"; break;
            case "BX+DI": rm = "001"; break;
            case "BP+SI": rm = "010"; break;
            case "BP+DI": rm = "011"; break;
            case "SI":    rm = "100"; break;
            case "DI":    rm = "101"; break;
            case "BP":    rm = "110"; break; 
            case "BX":    rm = "111"; break;
            default: rm = "000"; break;
        }

        String mod;
        String dispBits = "";
        if (!hasDisp) {
            if (base.equalsIgnoreCase("BP")) {
                mod = "01"; 
                dispBits = formatByteBits(0);
            } else {
                mod = "00";
            }
        } else {
            if (disp >= -128 && disp <= 127) {
                mod = "01";
                dispBits = formatSignedByteBits(disp);
            } else {
                mod = "10";
                dispBits = formatWordBits(disp);
            }
        }

        String bits = mod + regField3 + rm;
        String out = groupBits(bits);
        if (!dispBits.isEmpty()) out += " " + dispBits;
        return out;
    }

    private String modrmDirectVariable(String varName, String regField3, int tamBits, SegDatos sd) {
        int addr = 0;
        FilaD f = null;
        try {
            f = sd.buscar(varName);
        } catch (Exception e) {
            f = null;
        }
        if (f != null) {
            try {
                Object o = f.getClass().getMethod("getDireccion").invoke(f);
                if (o instanceof Integer) addr = (Integer)o;
                else if (o instanceof String) {
                    String s = (String)o;
                    addr = Integer.parseInt(s.replace(" ", ""), 2);
                }
            } catch (Exception ex) {
                try {
                    java.lang.reflect.Field fld = f.getClass().getDeclaredField("direccion");
                    fld.setAccessible(true);
                    Object val = fld.get(f);
                    if (val instanceof Integer) addr = (Integer) val;
                    else if (val instanceof String) addr = Integer.parseInt(((String) val).replace(" ", ""), 2);
                } catch (Exception ex2) {
                    addr = 0;
                }
            }
        }
        String bits = "00" + regField3 + "110";
        String out = groupBits(bits);
        out += " " + formatWordBits(addr);
        return out;
    }

    // ----------------------------
    // tamaño
    private int tamOperacion(String op1, String op2, SegDatos sd) {
        if (op1 != null && !op1.isEmpty()) {
            if (esRegistro8(op1)) return 8;
            if (esRegistro16(op1)) return 16;
            if (esMemoria(op1) || esVariableDirecta(op1, sd)) {
                if (op1.toUpperCase().contains("BYTE")) return 8;
                return 16;
            }
        }
        if (op2 != null && !op2.isEmpty()) {
            if (esRegistro8(op2)) return 8;
            if (esRegistro16(op2)) return 16;
        }
        return 16;
    }

    private boolean esVariableDirecta(String token, SegDatos sd) {
        if (sd == null || token == null) return false;
        try {
            FilaD f = sd.buscar(token);
            return f != null;
        } catch (Exception e) {
            return false;
        }
    }

    private int estimarTamano(String inst, String tipo, String ops) {
        inst = inst == null ? "" : inst.toUpperCase();
        switch (inst) {
            case "RET": return 1;
            case "PUSH": case "POP": return 1;
            case "INT": return 2;
            case "CALL": case "JMP": return 3;
            case "LOOP": return 2;
            case "JE": 
           	case "JNE": 
            case "JL": 
            case "JGE": 
            case "JG": 
            case "JLE": return 2;
            case "MUL": 
            case "DIV": return 2; 
            case "MOV": case "ADD": case "SUB": case "CMP": case "XOR":
                if (tipo == null) return 1;
                switch (tipo) {
                    case "reg-reg": return 2;
                    case "reg-mem": return 2;
                    case "mem-reg": return 4;
                    case "reg8-inm": return 2;
                
                    case "reg16-inm": return 3;
                    default: return 1;
                }
            default: return 0;
        }
    }

    private Integer resolveLabelOrVariableAsOffset(String op) {
        if (op == null) return null;
        String t = op.trim();
        if (etiquetaOffset.containsKey(t)) return etiquetaOffset.get(t);
        if (sd != null) {
            try {
                FilaD f = sd.buscar(t);
                if (f != null) {
                    Object o = f.getClass().getMethod("getDireccion").invoke(f);
                    if (o instanceof Integer) return (Integer)o;
                    if (o instanceof String) {
                        return Integer.parseInt(((String)o).replace(" ", ""), 2);
                    }
                }
            } catch (Exception e) {
            }
        }
        try {
            return parseImmediateSafe(op);
        } catch (Exception e) {
            return null;
        }
    }

    private String formatSignedRel8ForLabel(String label, int nextInstrOffset) {
        Integer target = resolveLabelOrVariableAsOffset(label);
        int rel = 0;
        if (target != null) rel = target - nextInstrOffset;
        return formatSignedByteBits(rel);
    }
//------------------------------------------------------------registros
    private boolean esRegistro(String op) {
        if (op == null) return false;
        op = op.toUpperCase();
        return op.equals("AX") || op.equals("BX") || op.equals("CX") || op.equals("DX") ||
               op.equals("SP") || op.equals("BP") || op.equals("SI") || op.equals("DI") ||
               op.equals("AL") || op.equals("BL") || op.equals("CL") || op.equals("DL") ||
               op.equals("AH") || op.equals("BH") || op.equals("CH") || op.equals("DH");
    }

    private boolean esRegistro8(String r) {
        if (r == null) return false;
        r = r.toUpperCase();
        return r.equals("AL") || r.equals("BL") || r.equals("CL") || r.equals("DL") ||
               r.equals("AH") || r.equals("BH") || r.equals("CH") || r.equals("DH");
    }

    private boolean esRegistro16(String r) {
        if (r == null) return false;
        r = r.toUpperCase();
        return r.equals("AX") || r.equals("BX") || r.equals("CX") || r.equals("DX") ||
               r.equals("SP") || r.equals("BP") || r.equals("SI") || r.equals("DI");
    }

    private boolean esMemoria(String op) {
        if (op == null) return false;
        return op.contains("[") && op.contains("]");
    }

    private boolean esInmediato(String op) {
        if (op == null || op.isEmpty()) return false;
        return op.matches("-?\\d+") || op.matches("[0-9A-Fa-f]+H") || op.matches("'.'");
    }

    private int parseImmediateSafe(String token) {
        if (token == null || token.isEmpty()) return 0;
        token = token.trim();
        if (token.startsWith("'") && token.endsWith("'") && token.length() == 3) {
            return token.charAt(1);
        }
        if (token.endsWith("H") || token.endsWith("h")) {
            String hex = token.substring(0, token.length()-1);
            return Integer.parseInt(hex, 16);
        }
        if (token.startsWith("0x") || token.startsWith("0X")) {
            return Integer.parseInt(token.substring(2), 16);
        }
        return Integer.parseInt(token);
    }

    private int parseNumber(String token) {
        try { return parseImmediateSafe(token); } catch (Exception e) { return 0; }
    }

    private String reg3(String reg) {
        if (reg == null) return "000";
        reg = reg.replace(",", "").trim().toUpperCase();
        return switch (reg) {
            case "AL", "AX" -> "000";
            case "CL", "CX" -> "001";
            case "DL", "DX" -> "010";
            case "BL", "BX" -> "011";
            case "AH", "SP" -> "100";
            case "CH", "BP" -> "101";
            case "DH", "SI" -> "110";
            case "BH", "DI" -> "111";
            default -> "000";
        };
    }

    private String detectarTipo(String ops, SegDatos sd) {
        if (ops == null || ops.isEmpty()) return "sin-op";

        if (ops.contains(",")) {
            String[] p = ops.split(",", 2);
            String op1 = p[0].trim();
            String op2 = p[1].trim();

            boolean r1 = esRegistro(op1);
            boolean r2 = esRegistro(op2);
            boolean m1 = esMemoria(op1) || esVariableDirecta(op1, sd);
            boolean m2 = esMemoria(op2) || esVariableDirecta(op2, sd);
            boolean i2 = esInmediato(op2);
            boolean r8 = esRegistro8(op1);

            if (r1 && r2) return "reg-reg";
            if (r1 && m2) return "reg-mem";
            if (m1 && r2) return "mem-reg";
            if (r1 && i2) {
            	if(r8) {
            		return "reg8-inm";
            	}
            	else {
            		return "reg16-inm";
            	}
            }
            	
            	
            if (m1 && i2) return "mem-inm";
        } else {
            if (esRegistro(ops)) return "solo-reg";
            if (esMemoria(ops) || (sd != null && sd.buscar(ops) != null)) return "solo-mem";
            if (esInmediato(ops)) return "solo-inm";
        }
        return "desconocido";
    }

    private String direccionABinario16(int dir) {
        String bin = String.format("%16s", Integer.toBinaryString(dir)).replace(' ', '0');
        return bin.replaceAll("(.{4})", "$1 ").trim();
    }
    // =====================================================desplazamiento

    private boolean requiereDesplazamiento(String inst) {
        return inst.matches("JMP|JE|JNE|JL|JGE|JG|JLE|LOOP|CALL");
    }

    private String calcularDespSaltos(String etiqueta, int dirActual, int tam) {

        for (FilaC f : tablaCodigo) {
            if (f.getEtiqueta().equals(etiqueta)) {

                int destino = f.getDireccion();
                
                String d=f.getOffset();

                return d;
            }
        }

        return "0000000000000000";
    }
    public void imprimirTablaCodigo() {

        for (FilaC fila : tablaCodigo) {

            // Ignorar filas cuyo contenido ensamblado sea "00000000"
            String contenido = fila.getContenido();
            if (contenido == null || contenido.equals("0000 0000")) {
                continue;
            }
            System.out.println(fila.getOffset()+" | "+ contenido +" "+ fila.getDesp());
            tablaSC+=fila.getOffset()+" | "+ contenido +" "+ fila.getDesp()+"\n";
        }

        System.out.println("------------------------------------------------------------");
    }
    public ArrayList<FilaC> getTablaCodigo() {
        return tablaCodigo;
    }
    public String tablaCodigoToString() {
        StringBuilder sb = new StringBuilder();


        for (FilaC fila : tablaCodigo) {
            String contenido = fila.getContenido();
            if (contenido == null || contenido.equals("0000 0000")) {
                continue;
            }
            sb.append(fila.getOffset()+" | "+fila.getContenido()+" "+fila.getDesp()+"\n");
        }

        return sb.toString();
    }

    private String formatBits(String bitsNoSpaces) {
        String s = bitsNoSpaces.replace(" ", "");
        int rem = s.length() % 8;
        if (rem != 0) s = s + "0".repeat(8 - rem);
        return s.replaceAll("(.{4})", "$1 ").trim();
    }

    private String formatByteBits(int value) {
        int b = value & 0xFF;
        String s = String.format("%8s", Integer.toBinaryString(b)).replace(' ', '0');
        return s.replaceAll("(.{4})", "$1 ").trim();
    }

    private String formatSignedByteBits(int val) {
        int b = val & 0xFF;
        String s = String.format("%8s", Integer.toBinaryString(b)).replace(' ', '0');
        return s.replaceAll("(.{4})", "$1 ").trim();
    }

    private String formatWordBits(int value) {
        int v = value & 0xFFFF;
        int lo = v & 0xFF;
        int hi = (v >> 8) & 0xFF;
        return formatByteBits(lo) + " " + formatByteBits(hi);
    }

    private String groupBits(String bits) {
        String s = bits.replace(" ", "");
        int rem = s.length() % 8;
        if (rem != 0) s = s + "0".repeat(8 - rem);
        return s.replaceAll("(.{4})", "$1 ").trim();
    }

}

