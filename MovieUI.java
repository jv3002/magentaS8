package magenta.ui;

import magenta.model.Movie;
import magenta.service.MovieService;
import magenta.service.MovieService.OperationResult;
import magenta.service.MovieService.ValidationResult;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class MovieUI extends JFrame {

    private JTextField tfId = new JTextField(6);
    private JTextField tfTitle = new JTextField(20);
    private JTextField tfGenre = new JTextField(15);
    private JTextField tfDuration = new JTextField(6);
    private JTextField tfRating = new JTextField(6);
    private JTextField tfRelease = new JTextField(10);

    private JButton btnBuscarId = new JButton("Buscar por ID");
    private JButton btnBuscarTitulo = new JButton("Buscar por título");
    private JButton btnInsertar = new JButton("Insertar");
    private JButton btnModificar = new JButton("Modificar");
    private JButton btnEliminar = new JButton("Eliminar");
    private JButton btnLimpiar = new JButton("Limpiar");
    private JButton btnExport = new JButton("Exportar CSV");

    private JComboBox<String> cbGenres = new JComboBox<>();
    private JTextField tfFilterTitle = new JTextField(12);
    private JTextField tfYearFrom = new JTextField(5);
    private JTextField tfYearTo = new JTextField(5);
    private JButton btnFilter = new JButton("Filtrar");

    private JTable table;
    private DefaultTableModel tableModel;

    private MovieService service = new MovieService();

    public MovieUI() {
        super("Cine Magenta - Gestión de Películas (CL)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(950, 560);
        setLocationRelativeTo(null);
        initComponents();
        addListeners();
        loadAll();
    }

    private void initComponents() {
        JPanel left = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.anchor = GridBagConstraints.WEST;

        int r = 0;
        c.gridx = 0; c.gridy = r; left.add(new JLabel("ID:"), c);
        c.gridx = 1; left.add(tfId, c);

        r++;
        c.gridx = 0; c.gridy = r; left.add(new JLabel("Título:"), c);
        c.gridx = 1; left.add(tfTitle, c);

        r++;
        c.gridx = 0; c.gridy = r; left.add(new JLabel("Género:"), c);
        c.gridx = 1; left.add(tfGenre, c);

        r++;
        c.gridx = 0; c.gridy = r; left.add(new JLabel("Duración (min):"), c);
        c.gridx = 1; left.add(tfDuration, c);

        r++;
        c.gridx = 0; c.gridy = r; left.add(new JLabel("Rating (0-10):"), c);
        c.gridx = 1; left.add(tfRating, c);

        r++;
        c.gridx = 0; c.gridy = r; left.add(new JLabel("Fecha (YYYY-MM-DD):"), c);
        c.gridx = 1; left.add(tfRelease, c);

        r++;
        c.gridx = 0; c.gridy = r; left.add(btnBuscarId, c);
        c.gridx = 1; left.add(btnBuscarTitulo, c);

        r++;
        JPanel rowBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        rowBtns.add(btnInsertar); rowBtns.add(btnModificar); rowBtns.add(btnEliminar);
        rowBtns.add(btnLimpiar); rowBtns.add(btnExport);
        c.gridx = 0; c.gridy = r; c.gridwidth = 2; left.add(rowBtns, c);
        c.gridwidth = 1;

        // Right panel: table + filters
        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        rightTop.add(new JLabel("Filtrar por género:"));
        cbGenres.addItem("Todos");
        rightTop.add(cbGenres);
        rightTop.add(new JLabel("Título contiene:"));
        rightTop.add(tfFilterTitle);
        rightTop.add(new JLabel("Año desde:"));
        rightTop.add(tfYearFrom);
        rightTop.add(new JLabel("hasta:"));
        rightTop.add(tfYearTo);
        rightTop.add(btnFilter);

        String[] cols = {"ID", "Título", "Género", "Duración", "Rating", "Fecha estreno"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane sp = new JScrollPane(table);

        JPanel right = new JPanel(new BorderLayout());
        right.add(rightTop, BorderLayout.NORTH);
        right.add(sp, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setDividerLocation(360);
        getContentPane().add(split, BorderLayout.CENTER);
    }

    private void addListeners() {
        btnLimpiar.addActionListener(e -> clearForm());
        btnBuscarId.addActionListener(e -> doSearchById());
        btnBuscarTitulo.addActionListener(e -> doSearchByTitle());
        btnInsertar.addActionListener(e -> doInsert());
        btnModificar.addActionListener(e -> doUpdate());
        btnEliminar.addActionListener(e -> {
            try {
                doDelete();
            } catch (Exception ex) {
                Logger.getLogger(MovieUI.class.getName()).log(Level.SEVERE, null, ex);
            }
        });
        btnFilter.addActionListener(e -> doFilter());
        btnExport.addActionListener(e -> doExportCSV());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                tfId.setText(tableModel.getValueAt(row, 0).toString());
                tfTitle.setText(tableModel.getValueAt(row, 1).toString());
                tfGenre.setText(tableModel.getValueAt(row, 2).toString());
                tfDuration.setText(tableModel.getValueAt(row, 3).toString());
                tfRating.setText(tableModel.getValueAt(row, 4).toString());
                tfRelease.setText(tableModel.getValueAt(row, 5).toString());
            }
        });
    }

    private void loadAll() {
        try {
            List<Movie> all = service.listarTodos();
            refreshTable(all);
            populateGenres(all);
        } catch (Exception e) {
            showError("Error al cargar películas: " + e.getMessage());
        }
    }

    private void refreshTable(List<Movie> list) {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
            for (Movie m : list) {
                tableModel.addRow(new Object[]{
                        m.getId(),
                        m.getTitle(),
                        m.getGenre(),
                        m.getDurationMinutes(),
                        m.getRating(),
                        m.getReleaseDate() != null ? m.getReleaseDate().toString() : ""
                });
            }
        });
    }

    private void populateGenres(List<Movie> list) {
        java.util.Set<String> genres = list.stream().map(Movie::getGenre)
                .filter(g -> g != null && !g.trim().isEmpty())
                .collect(Collectors.toCollection(java.util.TreeSet::new));
        cbGenres.removeAllItems();
        cbGenres.addItem("Todos");
        for (String g : genres) cbGenres.addItem(g);
    }

    private void doSearchById() {
        try {
            int id = Integer.parseInt(tfId.getText().trim());
            service.buscarPorId(id).ifPresentOrElse(m -> refreshTable(List.of(m)), () -> showInfo("No existe película con ID=" + id));
        } catch (NumberFormatException e) { showError("ID inválido"); }
        catch (Exception e) { showError("Error: " + e.getMessage()); }
    }

    private void doSearchByTitle() {
        String t = tfTitle.getText().trim();
        if (t.isEmpty()) { showError("Ingrese parte del título para buscar"); return; }
        try {
            List<Movie> results = service.buscarPorTitulo(t);
            if (results.isEmpty()) showInfo("No se encontraron coincidencias");
            else refreshTable(results);
        } catch (Exception e) { showError("Error: " + e.getMessage()); }
    }

    private void doInsert() {
        ValidationResult vr = service.validarCampos(tfTitle.getText(), tfGenre.getText(), tfDuration.getText(), tfRating.getText(), tfRelease.getText(), false, null);
        if (!vr.valid()) { showValidationErrors(vr.getErrors()); return; }
        try {
            int dur = Integer.parseInt(tfDuration.getText().trim());
            double rat = Double.parseDouble(tfRating.getText().trim());
            LocalDate rel = LocalDate.parse(tfRelease.getText().trim());
            OperationResult res = service.insertar(tfTitle.getText().trim(), tfGenre.getText().trim(), dur, rat, rel);
            if (res.isSuccess()) {
                showInfo(res.getMessage());
                loadAll();
                clearForm();
            } else { showError(res.getMessage()); }
        } catch (Exception e) { showError("Error: " + e.getMessage()); }
    }

    private void doUpdate() {
        ValidationResult vr = service.validarCampos(tfTitle.getText(), tfGenre.getText(), tfDuration.getText(), tfRating.getText(), tfRelease.getText(), true, tfId.getText());
        if (!vr.valid()) { showValidationErrors(vr.getErrors()); return; }
        try {
            int id = Integer.parseInt(tfId.getText().trim());
            int dur = Integer.parseInt(tfDuration.getText().trim());
            double rat = Double.parseDouble(tfRating.getText().trim());
            LocalDate rel = LocalDate.parse(tfRelease.getText().trim());
            OperationResult res = service.modificar(id, tfTitle.getText().trim(), tfGenre.getText().trim(), dur, rat, rel);
            if (res.isSuccess()) { showInfo(res.getMessage()); loadAll(); }
            else showError(res.getMessage());
        } catch (Exception e) { showError("Error: " + e.getMessage()); }
    }

    private void doDelete() throws Exception {
        try {
            int id = Integer.parseInt(tfId.getText().trim());
            int opt = JOptionPane.showConfirmDialog(this, "¿Confirma eliminar la película ID=" + id + " ?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (opt != JOptionPane.YES_OPTION) return;
            OperationResult res = service.eliminar(id);
            if (res.isSuccess()) { showInfo(res.getMessage()); loadAll(); clearForm(); }
            else showError(res.getMessage());
        } catch (NumberFormatException e) { showError("ID inválido"); }
    }

    private void doFilter() {
        try {
            String selectedGenre = (String) cbGenres.getSelectedItem();
            String titlePart = tfFilterTitle.getText().trim();
            String yearFromStr = tfYearFrom.getText().trim();
            String yearToStr = tfYearTo.getText().trim();
            int yearFrom = yearFromStr.isEmpty() ? Integer.MIN_VALUE : Integer.parseInt(yearFromStr);
            int yearTo = yearToStr.isEmpty() ? Integer.MAX_VALUE : Integer.parseInt(yearToStr);

            List<Movie> filtered;
            if (selectedGenre != null && !"Todos".equals(selectedGenre)) filtered = service.listarPorGenero(selectedGenre);
            else filtered = service.listarTodos();

            filtered = filtered.stream()
                    .filter(m -> titlePart.isEmpty() || m.getTitle().toLowerCase().contains(titlePart.toLowerCase()))
                    .filter(m -> m.getReleaseDate() != null &&
                                 m.getReleaseDate().getYear() >= yearFrom &&
                                 m.getReleaseDate().getYear() <= yearTo)
                    .toList();

            refreshTable(filtered);
        } catch (NumberFormatException e) { showError("Año inválido"); }
        catch (Exception e) { showError("Error al filtrar: " + e.getMessage()); }
    }

    private void doExportCSV() {
        try {
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Guardar CSV");
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                String path = fc.getSelectedFile().getAbsolutePath();
                if (!path.toLowerCase().endsWith(".csv")) path += ".csv";
                try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
                    pw.println("id,title,genre,duration_minutes,rating,release_date");
                    for (int r = 0; r < tableModel.getRowCount(); r++) {
                        String line = String.format("%s,\"%s\",\"%s\",%s,%s,%s",
                                tableModel.getValueAt(r,0),
                                tableModel.getValueAt(r,1).toString().replace("\"","\"\""),
                                tableModel.getValueAt(r,2),
                                tableModel.getValueAt(r,3),
                                tableModel.getValueAt(r,4),
                                tableModel.getValueAt(r,5));
                        pw.println(line);
                    }
                }
                showInfo("Exportado con éxito.");
            }
        } catch (Exception e) { showError("Error exportando CSV: " + e.getMessage()); }
    }

    private void clearForm() {
        tfId.setText(""); tfTitle.setText(""); tfGenre.setText(""); tfDuration.setText(""); tfRating.setText(""); tfRelease.setText("");
    }

    private void showValidationErrors(Map<String,String> errors) {
        StringBuilder sb = new StringBuilder("Errores de validación:\n");
        errors.forEach((k,v) -> sb.append("- ").append(v).append("\n"));
        JOptionPane.showMessageDialog(this, sb.toString(), "Validación", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    private void showInfo(String msg) { JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE); }
}
