package windows;

import logik.Player;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class Menu extends JFrame {
    private final Player currentPlayer;
    private final CardLayout cardLayout;
    private final JPanel container;

    public Menu(Player player) {
        super("Швидка Арифметика");
        this.currentPlayer = player;

        setIconImage(new ImageIcon("Photo/Icon/menu_icon.png").getImage());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(750, 550);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        container = new JPanel(cardLayout);

        Buttonns menuPanel = new Buttonns(this, currentPlayer);
        container.add(menuPanel, "MENU");

        add(container);
        cardLayout.show(container, "MENU");
    }

    public void showScreen(String name) {
        cardLayout.show(container, name);
    }

    public void addScreen(JPanel panel, String name) {
        container.add(panel, name);
        cardLayout.show(container, name);
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }
}

class Buttonns extends JPanel implements Runnable {
    private final Menu parentWindow;
    private final Player currentPlayer;
    private final Image fon = new ImageIcon("Photo/fon/fon1.jpg").getImage();
    private final ImageIcon rawIcon = new ImageIcon("Photo/Botton/Menu_Botton.png");

    private final JButton autor = new JButton("Про Автора");
    private final JButton rules = new JButton("Правила гри");
    private final JButton start = new JButton("Почати гру");
    private final JButton leaderboard = new JButton("Лідерборд");
    private final JButton exit = new JButton("Вихід");

    private int marqueeX = 750;
    private final String marqueeText;
    private final Thread marqueeThread;

    public Buttonns(Menu parentWindow, Player player) {
        this.parentWindow = parentWindow;
        this.currentPlayer = player;
        this.marqueeText = "Вітаємо у грі «Швидка Арифметика», " + player.getUsername() + "! Перевір свою швидкість лічби!";

        setLayout(null);
        ButtonsEvents listener = new ButtonsEvents();

        setupButton(autor, rawIcon, listener);
        setupButton(rules, rawIcon, listener);
        setupButton(start, rawIcon, listener);
        setupButton(leaderboard, rawIcon, listener);
        setupButton(exit, rawIcon, listener);

        // Запускаємо потік для рухомого рядка
        marqueeThread = new Thread(this);
        marqueeThread.start();
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            marqueeX -= 2;
            if (marqueeX < -650) {
                marqueeX = getWidth() > 0 ? getWidth() : 750;
            }
            repaint();
            try {
                Thread.sleep(20);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void setupButton(JButton btn, ImageIcon icon, ActionListener listener) {
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalTextPosition(SwingConstants.CENTER);
        btn.setVerticalTextPosition(SwingConstants.CENTER);
        btn.setFont(new Font("Arial", Font.BOLD, 16));
        btn.setIcon(icon);
        btn.addActionListener(listener);
        add(btn);
    }

    private void resizeButtonStyle(JButton btn, int w, int h, int fontSize) {
        if (w > 0 && h > 0) {
            Image scaled = rawIcon.getImage().getScaledInstance(w, h, Image.SCALE_FAST);
            btn.setIcon(new ImageIcon(scaled));
            btn.setFont(new Font("Arial", Font.BOLD, fontSize));
        }
    }

    @Override
    public void doLayout() {
        super.doLayout();
        int w = getWidth();
        int h = getHeight();

        int btnWidth = (int) (w * 0.21);
        int btnHeight = (int) (h * 0.15);
        int startWidth = (int) (w * 0.28);
        int startHeight = (int) (h * 0.20);

        int margin = (int) (w * 0.03);
        int bottomY = h - btnHeight - (int) (h * 0.05);

        int totalButtonsWidth = btnWidth * 4;
        int availableSpace = w - (margin * 2) - totalButtonsWidth;
        int gap = availableSpace / 3;

        int x1 = margin;
        int x2 = x1 + btnWidth + gap;
        int x3 = x2 + btnWidth + gap;
        int x4 = x3 + btnWidth + gap;

        autor.setBounds(x1, bottomY, btnWidth, btnHeight);
        rules.setBounds(x2, bottomY, btnWidth, btnHeight);
        leaderboard.setBounds(x3, bottomY, btnWidth, btnHeight);
        exit.setBounds(x4, bottomY, btnWidth, btnHeight);

        start.setBounds((w - startWidth) / 2, bottomY - startHeight - (int) (h * 0.02), startWidth, startHeight);

        int normalFont = Math.max(11, btnHeight / 5);
        int startFont = Math.max(14, startHeight / 4);

        resizeButtonStyle(autor, btnWidth, btnHeight, normalFont);
        resizeButtonStyle(rules, btnWidth, btnHeight, normalFont);
        resizeButtonStyle(leaderboard, btnWidth, btnHeight, normalFont);
        resizeButtonStyle(exit, btnWidth, btnHeight, normalFont);
        resizeButtonStyle(start, startWidth, startHeight, startFont);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(fon, 0, 0, getWidth(), getHeight(), this);

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2d.setColor(new Color(0, 0, 0, 140));
        g2d.fillRect(0, 0, getWidth(), 34);

        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.setColor(new Color(255, 220, 50));
        g2d.drawString(marqueeText, marqueeX, 23);
    }

    class ButtonsEvents implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == autor) {
                parentWindow.addScreen(new Author(parentWindow), "AUTHOR");
            } else if (e.getSource() == start) {
                parentWindow.addScreen(new Game(parentWindow, currentPlayer), "GAME");
            } else if (e.getSource() == rules) {
                parentWindow.addScreen(new Rules(parentWindow), "RULES");
            } else if (e.getSource() == leaderboard) {
                parentWindow.addScreen(new LeaderboardWindow(parentWindow), "LEADERBOARD");
            } else if (e.getSource() == exit) {
                marqueeThread.interrupt();
                System.exit(0);
            }
        }
    }
}