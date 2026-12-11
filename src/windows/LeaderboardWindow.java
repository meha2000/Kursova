package windows;

import logik.Player;
import logik.ScoreNetworkClient;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public class LeaderboardWindow extends JPanel {
    private static final String DATA_FILE = "players_data.dat";
    private final Menu parentWindow;
    private final DefaultTableModel model;
    private List<Player> players;
    private final JTextField txtSearch;
    private final ScoreNetworkClient networkClient;

    public LeaderboardWindow(Menu parentWindow) {
        this.parentWindow = parentWindow;
        this.networkClient = new ScoreNetworkClient();

        setLayout(new BorderLayout());
        setBackground(new Color(30, 30, 40));

        // --- ВЕРХНЯ ПАНЕЛЬ ---
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(30, 30, 40));

        JLabel lblTitle = new JLabel("Таблиця рекордів", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));
        topPanel.add(lblTitle, BorderLayout.NORTH);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        controlPanel.setBackground(new Color(30, 30, 40));

        JButton btnOriginal = new JButton("До сортування");
        JButton btnSortScore = new JButton("За рекордом");
        JButton btnSortName = new JButton("За іменем");

        txtSearch = new JTextField(12);
        txtSearch.setFont(new Font("Arial", Font.PLAIN, 14));
        txtSearch.setBackground(new Color(20, 20, 28));
        txtSearch.setForeground(Color.WHITE);
        txtSearch.setCaretColor(Color.WHITE);

        JButton btnSearch = new JButton("Пошук");

        styleButton(btnOriginal, new Color(45, 55, 75), new Color(65, 80, 110), new Color(130, 170, 220));
        styleButton(btnSortScore, new Color(35, 95, 70), new Color(45, 125, 90), new Color(0, 220, 120));
        styleButton(btnSortName, new Color(75, 55, 95), new Color(100, 75, 125), new Color(180, 120, 255));
        styleButton(btnSearch, new Color(45, 65, 90), new Color(65, 90, 125), new Color(56, 189, 248));

        controlPanel.add(btnOriginal);
        controlPanel.add(btnSortScore);
        controlPanel.add(btnSortName);
        controlPanel.add(new JLabel("<html><font color='white'>Нік:</font></html>"));
        controlPanel.add(txtSearch);
        controlPanel.add(btnSearch);

        topPanel.add(controlPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // --- ЦЕНТРАЛЬНА ТАБЛИЦЯ ---
        String[] columnNames = {"Місце", "Гравець", "Найкращий результат"};
        model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        players = loadPlayers();
        updateTableWithIterator(players);

        JTable table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setRowHeight(25);
        table.setBackground(new Color(24, 24, 34));
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(55, 55, 75));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(45, 50, 68));
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(new Color(24, 24, 34));
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        add(scrollPane, BorderLayout.CENTER);

        // --- ОБРОБНИКИ ПОДІЙ ---
        btnOriginal.addActionListener(e -> showOriginalCollection());
        btnSortScore.addActionListener(e -> sortByScore());
        btnSortName.addActionListener(e -> sortByName());
        btnSearch.addActionListener(e -> searchPlayerByName());
        txtSearch.addActionListener(e -> searchPlayerByName());

        // --- НИЖНЯ ПАНЕЛЬ ---
        JButton btnSendBest = new JButton("Надіслати мій рекорд");
        btnSendBest.setFont(new Font("Arial", Font.BOLD, 13));
        styleButton(btnSendBest, new Color(30, 75, 115), new Color(45, 105, 160), new Color(56, 189, 248));
        btnSendBest.addActionListener(e -> sendBestScoreToServer(btnSendBest));

        JButton btnBack = new JButton("Назад у меню");
        btnBack.setFont(new Font("Arial", Font.BOLD, 13));
        styleButton(btnBack, new Color(55, 40, 45), new Color(85, 50, 55), new Color(220, 50, 50));
        btnBack.addActionListener(e -> parentWindow.showScreen("MENU"));

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        bottomPanel.setBackground(new Color(30, 30, 40));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0));
        bottomPanel.add(btnSendBest);
        bottomPanel.add(btnBack);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void sendBestScoreToServer(JButton btnSendBest) {
        Player current = parentWindow.getCurrentPlayer();
        if (current == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Активного гравця не знайдено.",
                    "Помилка",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        btnSendBest.setEnabled(false);
        btnSendBest.setText("Надсилання...");

        networkClient.sendScoreHttpAsync(current.getUsername(), current.getBestScore(), 1)
                .thenAccept(response -> SwingUtilities.invokeLater(() -> {
                    btnSendBest.setEnabled(true);
                    if (response.statusCode() >= 200 && response.statusCode() < 300) {
                        btnSendBest.setText("Надіслано ✓");
                        JOptionPane.showMessageDialog(
                                this,
                                "Рекорд гравця " + current.getUsername() + " (" + current.getBestScore() + " балів) надіслано на сервер!",
                                "Успіх",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                    } else {
                        btnSendBest.setText("Надіслати мій рекорд");
                        JOptionPane.showMessageDialog(
                                this,
                                "Сервер повернув статус: " + response.statusCode(),
                                "Помилка сервера",
                                JOptionPane.WARNING_MESSAGE
                        );
                    }
                }))
                .exceptionally(ex -> {
                    SwingUtilities.invokeLater(() -> {
                        btnSendBest.setEnabled(true);
                        btnSendBest.setText("Надіслати мій рекорд");
                        JOptionPane.showMessageDialog(
                                this,
                                "Не вдалося підключитися до сервера:\n" + ex.getMessage(),
                                "Помилка мережі",
                                JOptionPane.ERROR_MESSAGE
                        );
                    });
                    return null;
                });
    }

    private void styleButton(JButton btn, Color bgColor, Color hoverColor, Color borderColor) {
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 2),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) {
                    btn.setBackground(hoverColor);
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) {
                    btn.setBackground(bgColor);
                }
            }
        });
    }

    private void updateTableWithIterator(List<Player> list) {
        model.setRowCount(0);
        Iterator<Player> iterator = list.iterator();
        int rank = 1;
        while (iterator.hasNext()) {
            Player p = iterator.next();
            Object[] row = {rank++, p.getUsername(), p.getBestScore()};
            model.addRow(row);
        }
    }

    private void showOriginalCollection() {
        players = loadPlayers();
        updateTableWithIterator(players);
    }

    private void sortByScore() {
        Collections.sort(players, new ScoreComparator());
        updateTableWithIterator(players);
    }

    private void sortByName() {
        Collections.sort(players, new NameComparator());
        updateTableWithIterator(players);
    }

    private void searchPlayerByName() {
        String query = txtSearch.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            updateTableWithIterator(players);
            return;
        }

        List<Player> foundPlayers = new ArrayList<>();
        Iterator<Player> iterator = players.iterator();
        while (iterator.hasNext()) {
            Player p = iterator.next();
            if (p.getUsername().toLowerCase().contains(query)) {
                foundPlayers.add(p);
            }
        }

        if (foundPlayers.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Гравця з таким іменем не знайдено.", "Пошук", JOptionPane.INFORMATION_MESSAGE);
        } else {
            updateTableWithIterator(foundPlayers);
        }
    }

    private static class ScoreComparator implements Comparator<Player> {
        @Override
        public int compare(Player p1, Player p2) {
            return Integer.compare(p2.getBestScore(), p1.getBestScore());
        }
    }

    private static class NameComparator implements Comparator<Player> {
        @Override
        public int compare(Player p1, Player p2) {
            return p1.getUsername().compareToIgnoreCase(p2.getUsername());
        }
    }

    @SuppressWarnings("unchecked")
    private List<Player> loadPlayers() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (List<Player>) ois.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}