import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class LayananGUI extends JFrame {
    private JTextField tfId, tfNama, tfHarga, tfEstimasi;
    private JButton btnAdd, btnDelete, btnRefresh;
    private JTable table;
    private DefaultTableModel model;

    // Database connection info
    private static final String URL = "jdbc:mysql://localhost:3306/laundry";
    private static final String USER = "root";
    private static final String PASS = "";

    public LayananGUI() {
        super("Manajemen Layanan Laundry - JDBC + Swing");

        // --- Top Panel (Input) ---
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        inputPanel.add(new JLabel("ID Layanan (misal: LYN006):"));
        tfId = new JTextField(15);
        inputPanel.add(tfId);

        inputPanel.add(new JLabel("Nama Layanan:"));
        tfNama = new JTextField(15);
        inputPanel.add(tfNama);

        inputPanel.add(new JLabel("Harga per Kg (misal: Rp7000.00):"));
        tfHarga = new JTextField(15);
        inputPanel.add(tfHarga);

        inputPanel.add(new JLabel("Estimasi Waktu (misal: 2 hari):"));
        tfEstimasi = new JTextField(15);
        inputPanel.add(tfEstimasi);

        // --- Button Panel ---
        JPanel buttonPanel = new JPanel();
        btnAdd = new JButton("Tambah");
        btnDelete = new JButton("Hapus");
        btnRefresh = new JButton("Refresh");
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);

        // --- Table ---
        model = new DefaultTableModel(new String[]{"ID Layanan", "Nama Layanan", "Harga per Kg", "Estimasi Waktu"}, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        // --- Layout ---
        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // --- Event Listeners ---
        btnAdd.addActionListener(e -> addLayanan());
        btnDelete.addActionListener(e -> deleteLayanan());
        btnRefresh.addActionListener(e -> loadLayanan());

        // --- Frame setup ---
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        loadLayanan();
        setVisible(true);
    }

    // --- Load table data from DB ---
    private void loadLayanan() {
        model.setRowCount(0);
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM layanan")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id_layanan"),
                    rs.getString("nama_layanan"),
                    rs.getString("harga_per_kg"),
                    rs.getString("estimasi_waktu")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
    }

    // --- Add new layanan ---
    private void addLayanan() {
        String id = tfId.getText().trim();
        String nama = tfNama.getText().trim();
        String harga = tfHarga.getText().trim();
        String estimasi = tfEstimasi.getText().trim();

        if (id.isEmpty() || nama.isEmpty() || harga.isEmpty() || estimasi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Harap isi semua kolom!");
            return;
        }

        String sql = "INSERT INTO layanan (id_layanan, nama_layanan, harga_per_kg, estimasi_waktu) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, nama);
            ps.setString(3, harga);
            ps.setString(4, estimasi);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Layanan berhasil ditambahkan!");
            tfId.setText("");
            tfNama.setText("");
            tfHarga.setText("");
            tfEstimasi.setText("");
            loadLayanan();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error menambah data: " + e.getMessage());
        }
    }

    // --- Delete selected layanan ---
    private void deleteLayanan() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris yang ingin dihapus terlebih dahulu!");
            return;
        }

        String id = (String) model.getValueAt(selectedRow, 0);
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement("DELETE FROM layanan WHERE id_layanan = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Layanan berhasil dihapus!");
            loadLayanan();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error menghapus data: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LayananGUI::new);
    }
}