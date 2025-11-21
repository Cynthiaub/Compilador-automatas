package GUI;

import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.awt.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;

import analizador.AnalisisLexico;
import analizador.AnalisisSintactico;
import analizador.CodigoIntermedio;
import analizador.TabladeSimbolos;
import analizador.Token;

public class Interfaz extends JFrame{
    private static final long serialVersionUID = 1L;
    private boolean hayError=false;
    private boolean Scanner=false;
    private boolean Parser=false;
    private boolean Semantico=false;
    private boolean CI=false;
    private boolean CO=false;
    
    private TabladeSimbolos tablaSimbolos;
    List<Token> listaTokens = new ArrayList<>();
    
    private List<String> erroresSemanticos;
    
    //colores
    Color fondo= new Color(51,51,51);
    Color lila=new Color(200,162,200);
    Color rosa=new Color(252,175,174);
    Color rosita=new Color(255, 220, 220);

	//crear botones
	JButton btnScanner = new JButton("Scanner");
	JButton btnParser = new JButton("Parser");
	JButton btnSemantico = new JButton("Semantico");
	JButton btnAbrirArchivo = new JButton("Abrir archivo");
	JButton btnLimpiar = new JButton("Limpiar");
	JButton btnSalir =new JButton("Salir");
	JButton btnCI = new JButton("Codigo intermedio");
	JButton btnCO = new JButton("Codigo objeto");
	
	JTextArea AreaTexto = new JTextArea();

	
	//tablas
	String[] ColumnasTokens = {"Token","Tipo", "linea"};
    DefaultTableModel ModeloTokens = new DefaultTableModel(null, ColumnasTokens);
    JTable TablaTokens = new JTable(ModeloTokens);
    JScrollPane ScrollTokens = new JScrollPane(TablaTokens);

    
    DefaultListModel<String> ModeloErrores = new DefaultListModel<>();
    JList<String> ListaErrores = new JList<>(ModeloErrores);
    JScrollPane ScrollErrores = new JScrollPane(ListaErrores);
	
	//los recuadros de codigo intermedio y codigo objeto
    JScrollPane ScrollCIntermedio = new JScrollPane();
    JTextArea AreaIntermedio = new JTextArea();
    
    JScrollPane ScrollCObjeto = new JScrollPane();
    

    public Interfaz() {
    	setTitle("Compilador");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setResizable(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Componentes();
        setVisible(true);
    }
    private void Componentes() {
    	JPanel panelPrincipal = new JPanel(new BorderLayout(0,0));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        panelPrincipal.setBackground(fondo);
        
      //menu de botones
        
		 JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
		 panelBotones.setBackground(fondo);
		 
		 crearBoton(btnAbrirArchivo);
		 crearBoton(btnScanner);
		 crearBoton(btnParser);
		 crearBoton(btnSemantico);
		 crearBoton(btnCI);
		 crearBoton(btnCO);
		 crearBoton(btnLimpiar);
		 crearBoton(btnSalir);
	     
	     btnAbrirArchivo.addActionListener(e -> abrirArchivo());
	     panelBotones.add(btnAbrirArchivo);
	     btnScanner.addActionListener(e -> realizarAnalisis());
	     panelBotones.add(btnScanner);
	     btnParser.addActionListener(e -> realizarParser());
	     panelBotones.add(btnParser);
	     btnSemantico.addActionListener(e -> realizarSemantico());
	     panelBotones.add(btnSemantico);
	     btnCI.addActionListener(e -> generarCodigoIntermedio());
	     panelBotones.add(btnCI);
	 //    btnCO.addActionListener(e -> generarCodigoObjeto());
	     panelBotones.add(btnCO);
	     btnLimpiar.addActionListener(e -> limpiarTodo());
	     panelBotones.add(btnLimpiar);
	     
	     panelBotones.add(Box.createHorizontalGlue());
	     btnSalir.addActionListener(e -> System.exit(0));
	     panelBotones.add(btnSalir);
	     
	     panelPrincipal.add(panelBotones, BorderLayout.NORTH);

        JPanel panelContenido = new JPanel(new BorderLayout(15, 0));
        panelContenido.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));
        panelContenido.setBackground(fondo);
        panelPrincipal.add(panelContenido, BorderLayout.CENTER);

        //area del codigo a analizar
        JPanel panelPrograma = new JPanel(new BorderLayout());
        panelPrograma.setPreferredSize(new Dimension(
            (int)(Toolkit.getDefaultToolkit().getScreenSize().width * 0.3),
            Toolkit.getDefaultToolkit().getScreenSize().height));
        
        JLabel lblPrograma = crearEncabezado("PROGRAMA A ANALIZAR");
        panelPrograma.setBackground(fondo);
        panelPrograma.add(lblPrograma, BorderLayout.NORTH);
        
        AreaTexto.setFont(new Font("Consolas", Font.PLAIN, 14));
        AreaTexto.setTabSize(4);
        AreaTexto.setLineWrap(true);
        AreaTexto.setWrapStyleWord(true);

        JScrollPane scrollTexto = new JScrollPane(AreaTexto);
        scrollTexto.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(10, 0, 10, 0),
            BorderFactory.createLineBorder(Color.GRAY)
        ));
        scrollTexto.setBackground(fondo);  
        
        NumeroLinea numeroLinea = new NumeroLinea(AreaTexto);
        scrollTexto.setRowHeaderView(numeroLinea);
        
        panelPrograma.add(scrollTexto, BorderLayout.CENTER);
        

		//resultados ///////
		JPanel panelResultados = new JPanel(new BorderLayout());
		panelResultados.setBackground(fondo);
        JPanel panelTablas = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        
        TablaTokens.setFont(new Font("Arial", Font.PLAIN, 12));
        ListaErrores.setFont(new Font("Arial", Font.PLAIN, 12));
        
		//tabla de tokens 
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 10, 10);
        panelTablas.add(crearEncabezado("TOKENS"), gbc);
        panelTablas.setBackground(fondo);
        
        gbc.gridy = 1;
        gbc.weighty = 0.4;
        gbc.fill = GridBagConstraints.BOTH;
        ScrollTokens.setPreferredSize(new Dimension(
            (int)(Toolkit.getDefaultToolkit().getScreenSize().width * 0.17), 250));
        ScrollTokens.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        panelTablas.add(ScrollTokens, gbc);
        TablaTokens.setFont(new Font("Arial", Font.PLAIN, 12)); 
        TablaTokens.setRowHeight(22);  
        TablaTokens.getTableHeader().setFont(new Font("Arial", Font.ITALIC, 14));
        TablaTokens.setDefaultEditor(Object.class, null);


		
		//lista de errores
        //ScrollErrores
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 10, 10, 0);
        panelTablas.add(crearEncabezado("ERRORES"), gbc);

        gbc.gridy = 1;
        gbc.weighty = 0.4;
        gbc.fill = GridBagConstraints.BOTH;
        ScrollErrores.setPreferredSize(new Dimension(
            (int)(Toolkit.getDefaultToolkit().getScreenSize().width * 0.17),250));
        ScrollErrores.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        panelTablas.add(ScrollErrores, gbc);

        
      //codigo intermedio
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 10);
        panelTablas.add(crearEncabezado("CODIGO INTERMEDIO"), gbc);

//        gbc.gridy = 3;
//        gbc.weighty = 0.4;
//        gbc.fill = GridBagConstraints.BOTH;
//        ScrollCIntermedio.setPreferredSize(new Dimension(
//            (int)(Toolkit.getDefaultToolkit().getScreenSize().width * 0.17),250));
//        ScrollCIntermedio.setBorder(BorderFactory.createLineBorder(Color.GRAY));
//        panelTablas.add(ScrollCIntermedio, gbc);
        
     // Asignar el JTextArea al JScrollPane
        ScrollCIntermedio.setViewportView(AreaIntermedio);

        // Configurar tamaño y estilo del JScrollPane
        ScrollCIntermedio.setPreferredSize(new Dimension(
            (int)(Toolkit.getDefaultToolkit().getScreenSize().width * 0.17), 250));
        ScrollCIntermedio.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        // Configurar el JTextArea
        AreaIntermedio.setFont(new Font("Consolas", Font.PLAIN, 14));
        AreaIntermedio.setLineWrap(true);       // salto de línea automático
        AreaIntermedio.setWrapStyleWord(true);  // ajustar por palabra

        // Agregar el JScrollPane al panel
        gbc.gridy = 3;
        gbc.weighty = 0.4;
        gbc.fill = GridBagConstraints.BOTH;
        panelTablas.add(ScrollCIntermedio, gbc);
        
        NumeroLinea numeroLinea1 = new NumeroLinea(AreaIntermedio);
        ScrollCIntermedio.setRowHeaderView(numeroLinea1);
        
		
      //codigo objeto
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 0);
        panelTablas.add(crearEncabezado("CODIGO OBJETO"), gbc);

        gbc.gridy = 3;
        gbc.weighty = 0.4;
        gbc.fill = GridBagConstraints.BOTH;
        ScrollCObjeto.setPreferredSize(new Dimension(
            (int)(Toolkit.getDefaultToolkit().getScreenSize().width * 0.17),250));
        ScrollCObjeto.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        panelTablas.add(ScrollCObjeto, gbc);
        
        //agregar todo al panel principal
        panelResultados.add(panelTablas, BorderLayout.CENTER);
        //panelContenido.add(panelBotones, BorderLayout.NORTH);
        panelContenido.add(panelPrograma, BorderLayout.WEST);
        panelContenido.add(panelResultados, BorderLayout.CENTER);
      
        this.getContentPane().add(panelPrincipal);
	}
    
	private void realizarAnalisis() {
    	if (AreaTexto.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No hay código para analizar. Cargue un archivo primero.",
                "Advertencia",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        realizarLexico(AreaTexto.getText());
	}
    
	private void realizarLexico(String codigo) {
		Scanner=true;
		listaTokens = AnalisisLexico.analizar(codigo, ModeloTokens, ModeloErrores); 
		hayError=false;
		for (Token t : listaTokens) {
	        if (t.getTipoToken().equals("ERROR")) {
	            hayError = true;
	            break;
	        }
	    }
		//hayError= AnalisisLexico.analizar(codigo, ModeloTokens, ModeloErrores);
       // JOptionPane.showMessageDialog(this, "Análisis léxico completado", "Resultado", JOptionPane.INFORMATION_MESSAGE);
        ListaErrores.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
    	    JLabel label = new JLabel(value.toString());
            label.setFont(new Font("Arial", Font.PLAIN, 14)); // Fuente y tamaño
    	    if (hayError) {
    	        label.setForeground(Color.RED); // errores en rojo
    	    } else {
    	        label.setForeground(Color.BLACK); // mensajes normales en negro
    	    }

    	   
    	    if (isSelected) {
    	        label.setBackground(list.getSelectionBackground());
    	        label.setForeground(list.getSelectionForeground());
    	        label.setOpaque(true);
    	    }

    	    return label;
    	});
        
        
        TablaTokens.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String tipo = table.getModel().getValueAt(row, 1).toString();

                if (tipo.equals("ERROR")) {
                    c.setForeground(Color.RED);
                } else {
                    c.setForeground(Color.BLACK);
                }

                if (isSelected) {
                    c.setBackground(table.getSelectionBackground());
                } else {
                    c.setBackground(Color.WHITE);
                }
                return c;
            }
        });
        
	}
	
	private void realizarParser() {
	    if (!Scanner) {
	        JOptionPane.showMessageDialog(this,
	                "Para realizar el Parser primero se debe de realizar el Scanner",
	                "Error",
	                JOptionPane.ERROR_MESSAGE);
	    } else if (hayError) { // si hay error léxico
	        JOptionPane.showMessageDialog(this,
	                "Para realizar el Parser el Scanner no debe de marcar error",
	                "Error",
	                JOptionPane.ERROR_MESSAGE);
	    } else {
	    	Parser=true;
	        // Instanciar el parser con los tokens guardados
	       AnalisisSintactico parser = new AnalisisSintactico(listaTokens);
	        boolean hayErrores = parser.analizar(ModeloErrores);
	        erroresSemanticos = parser.obtenerErroresSemanticos();
	        tablaSimbolos= parser.getTablaSimbolos();

	        ListaErrores.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
	    	    JLabel label = new JLabel(value.toString());
	            label.setFont(new Font("Arial", Font.PLAIN, 14)); // Fuente y tamaño
	    	    if (hayErrores) {
	    	        label.setForeground(Color.RED); // errores en rojo
	    	    } else {
	    	        label.setForeground(Color.BLACK); // mensajes normales en negro
	    	    }

	    	   
	    	    if (isSelected) {
	    	        label.setBackground(list.getSelectionBackground());
	    	        label.setForeground(list.getSelectionForeground());
	    	        label.setOpaque(true);
	    	    }

	    	    return label;
	    	});
	     
	    }
	}
	
	private void realizarSemantico() {
		if (!Parser) {
	        JOptionPane.showMessageDialog(this,
	                "Para realizar el analisis semantico primero se debe de realizar el Scanner y el Parser",
	                "Error",
	                JOptionPane.ERROR_MESSAGE);
	    } else if (hayError) { // si hay error léxico
	        JOptionPane.showMessageDialog(this,
	                "Para realizar el analisis semantico el Parser no debe de marcar error",
	                "Error",
	                JOptionPane.ERROR_MESSAGE);
	    } 
	    else {
	    	Semantico=true;
	        // Instanciar el parser con los tokens guardados
	    	boolean hayErrores;
	    	ModeloErrores.clear();
	            for (String e : erroresSemanticos) {
	                ModeloErrores.addElement(e);
	            }
	        
	            if(erroresSemanticos.isEmpty()) {
	            	ModeloErrores.addElement("No de detectaron errores Semanticos :)");
	            	hayErrores=false;
	            }
	            else {
	            	hayErrores=true;
	            	hayError=true;
	            }


	        ListaErrores.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
	    	    JLabel label = new JLabel(value.toString());
	            label.setFont(new Font("Arial", Font.PLAIN, 14)); // Fuente y tamaño
	    	    if (hayErrores) {
	    	        label.setForeground(Color.RED); // errores en rojo
	    	    } else {
	    	        label.setForeground(Color.BLACK); // mensajes normales en negro
	    	    }

	    	   
	    	    if (isSelected) {
	    	        label.setBackground(list.getSelectionBackground());
	    	        label.setForeground(list.getSelectionForeground());
	    	        label.setOpaque(true);
	    	    }

	    	    return label;
	    	});
	     
	    }
	}
	
	private void generarCodigoIntermedio() {
		if (!Semantico) {
	        JOptionPane.showMessageDialog(this,
	                "Primero se debe de realizar el analisis semantico",
	                "Error",
	                JOptionPane.ERROR_MESSAGE);
	    } else if (hayError) { // si hay error léxico
	        JOptionPane.showMessageDialog(this,
	                "Para convertir el codigo a codigo objeto este no debe de tener errores semanticos",
	                "Error",
	                JOptionPane.ERROR_MESSAGE);
	    } 
	    else {
	    	CI=true;

	    	CodigoIntermedio ci = new CodigoIntermedio(listaTokens, tablaSimbolos);
	        ci.convertir(); 
	        AreaIntermedio.setText(ci.obtenerCodigo());
	     
	    }
	}
	
	
 	private void abrirArchivo() {
        JFileChooser selector = new JFileChooser();
        int resultado = selector.showOpenDialog(this);

        if (resultado == JFileChooser.APPROVE_OPTION) {
            File archivo = selector.getSelectedFile();
            try (BufferedReader lector = new BufferedReader(new FileReader(archivo))) {
                AreaTexto.setText("");
                StringBuilder contenido = new StringBuilder();
                String linea;
                while ((linea = lector.readLine()) != null) {
                    contenido.append(linea).append("\n");
                }
                AreaTexto.setText(contenido.toString());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                    "Error al leer el archivo: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

	private void limpiarTodo() {
        AreaTexto.setText("");
        ModeloTokens.setRowCount(0);
        ModeloErrores.clear();
        AreaIntermedio.setText("");
        Parser=false;
        Scanner=false;
        Semantico=false;
        CI=false;
        CO=false;
       
    }
	
	private JLabel crearEncabezado(String texto) {
		 JLabel encabezado = new JLabel(texto);
	        encabezado.setBackground(rosa);
	        encabezado.setForeground(Color.black);
	        encabezado.setOpaque(true);
	        encabezado.setFont(new Font("Arial", Font.BOLD, 14));
	        encabezado.setHorizontalAlignment(JLabel.CENTER);
	        encabezado.setBorder(BorderFactory.createCompoundBorder(
	            BorderFactory.createLineBorder(new Color(140, 90, 40)),
	            BorderFactory.createEmptyBorder(8, 8, 8, 8)
	        ));
	        return encabezado;
	}
	
	
	private void crearBoton(JButton boton) {
	    boton.setUI(new javax.swing.plaf.basic.BasicButtonUI()); 
	    boton.setOpaque(true);
	    boton.setContentAreaFilled(true);
	    boton.setBackground(lila);
	    boton.setFont(new Font("Arial", Font.PLAIN, 14));
	    boton.setFocusPainted(false); 
	    boton.setBorder(BorderFactory.createCompoundBorder(
	        BorderFactory.createLineBorder(new Color(140, 90, 40)),
	        BorderFactory.createEmptyBorder(8, 8, 8, 8)
	    ));
	    boton.setPreferredSize(new Dimension(120, 35));
	    
	    boton.addMouseListener(new java.awt.event.MouseAdapter() {
          public void mouseEntered(java.awt.event.MouseEvent evt) {
              boton.setBackground(rosita); 
          }
          public void mouseExited(java.awt.event.MouseEvent evt) {
              boton.setBackground(lila); 
          }
      });
	}

//	public static void main(String args[]) {
//		SwingUtilities.invokeLater(() -> {
//            try {
//               UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//            
//            Interfaz interfaz = new Interfaz();
//            interfaz.setLocationRelativeTo(null);
//        });
//    }
}
