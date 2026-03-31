import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

// 🎮 MAIN HUB
public class UltimateGameHub extends JFrame {

    CardLayout layout = new CardLayout();
    JPanel container = new JPanel(layout);

    public UltimateGameHub() {
        setTitle("Ultimate Game Hub");
        setSize(500, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        container.add(new MainMenuPanel(this), "Menu");
        container.add(new GalaxyBlasterPanel(this), "Space");
        container.add(new ZombieSurvivorPanel(this), "Zombie");

        add(container);
        setVisible(true);

        showScreen("Menu");
    }

    void showScreen(String name) {
        layout.show(container, name);

        for (Component c : container.getComponents()) {
            if (c.isVisible()) {
                c.requestFocusInWindow();
                break;
            }
        }
    }

    public static void main(String[] args) {
        new UltimateGameHub();
    }
}

//////////////////////////////////////////////////////

// 🎯 MENU
class MainMenuPanel extends JPanel {
    public MainMenuPanel(UltimateGameHub hub) {
        setLayout(new GridLayout(3,1));

        JButton space = new JButton("Space Shooter 🚀");
        JButton zombie = new JButton("Zombie Survival 🧟");

        space.addActionListener(e -> hub.showScreen("Space"));
        zombie.addActionListener(e -> hub.showScreen("Zombie"));

        add(new JLabel("Select Game", SwingConstants.CENTER));
        add(space);
        add(zombie);
    }
}

//////////////////////////////////////////////////////

// 🚀 SPACE SHOOTER (ADVANCED)
class GalaxyBlasterPanel extends JPanel implements ActionListener, KeyListener {

    int shipX = 200;
    int score = 0;
    boolean gameOver = false;

    java.util.List<Rectangle> lasers = new ArrayList<>();
    java.util.List<Rectangle> aliens = new ArrayList<>();
    java.util.List<Rectangle> enemyBullets = new ArrayList<>();

    Random randomGen = new Random();

    javax.swing.Timer gameTimer;
    UltimateGameHub hubRef;

    public GalaxyBlasterPanel(UltimateGameHub hub) {
        this.hubRef = hub;
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        gameTimer = new javax.swing.Timer(30, this);
        gameTimer.start();
    }

    public void actionPerformed(ActionEvent e) {

        if (!gameOver) {

            for (Rectangle l : lasers) l.y -= 12;

            if (randomGen.nextInt(15) == 0)
                aliens.add(new Rectangle(randomGen.nextInt(450), 0, 30, 30));

            for (Rectangle a : aliens) {
                a.y += 4;

                // enemy shoots
                if (randomGen.nextInt(50) == 0)
                    enemyBullets.add(new Rectangle(a.x + 10, a.y + 30, 5, 10));
            }

            for (Rectangle eb : enemyBullets) eb.y += 8;

            // collision bullets vs enemies
            java.util.List<Rectangle> removeL = new ArrayList<>();
            java.util.List<Rectangle> removeA = new ArrayList<>();

            for (Rectangle l : lasers) {
                for (Rectangle a : aliens) {
                    if (l.intersects(a)) {
                        removeL.add(l);
                        removeA.add(a);
                        score += 10;
                    }
                }
            }

            lasers.removeAll(removeL);
            aliens.removeAll(removeA);

            // collision enemy bullets vs player
            Rectangle player = new Rectangle(shipX, 400, 40, 40);

            for (Rectangle eb : enemyBullets) {
                if (player.intersects(eb)) {
                    gameOver = true;
                    gameTimer.stop();
                }
            }

            // cleanup
            lasers.removeIf(l -> l.y < 0);
            aliens.removeIf(a -> a.y > 500);
            enemyBullets.removeIf(eb -> eb.y > 500);
        }

        repaint();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(Color.CYAN);
        g.fillRect(shipX, 400, 40, 40);

        g.setColor(Color.YELLOW);
        for (Rectangle l : lasers)
            g.fillRect(l.x, l.y, 5, 10);

        g.setColor(Color.RED);
        for (Rectangle a : aliens)
            g.fillRect(a.x, a.y, 30, 30);

        g.setColor(Color.ORANGE);
        for (Rectangle eb : enemyBullets)
            g.fillRect(eb.x, eb.y, 5, 10);

        g.setColor(Color.WHITE);
        g.drawString("Score: " + score, 10, 40);
        g.drawString("ESC = Menu", 10, 20);

        if (gameOver)
            g.drawString("GAME OVER!", 180, 250);
    }

    public void keyPressed(KeyEvent e) {
        if (!gameOver) {
            if (e.getKeyCode() == KeyEvent.VK_LEFT) shipX -= 20;
            if (e.getKeyCode() == KeyEvent.VK_RIGHT) shipX += 20;

            if (e.getKeyCode() == KeyEvent.VK_SPACE)
                lasers.add(new Rectangle(shipX + 15, 400, 5, 10));
        }

        if (e.getKeyCode() == KeyEvent.VK_ESCAPE)
            hubRef.showScreen("Menu");
    }

    public void keyReleased(KeyEvent e) {}
    public void keyTyped(KeyEvent e) {}
}

//////////////////////////////////////////////////////

// 🧟 ZOMBIE SURVIVAL
class ZombieSurvivorPanel extends JPanel implements ActionListener, KeyListener {

    int playerX = 200;
    int playerY = 400;
    int score = 0;

    java.util.List<Rectangle> zombiesList = new ArrayList<>();
    Random randGen = new Random();

    javax.swing.Timer zombieTimer;
    UltimateGameHub hubRef;

    boolean gameOver = false;

    public ZombieSurvivorPanel(UltimateGameHub hub) {
        this.hubRef = hub;
        setBackground(Color.GRAY);
        setFocusable(true);
        addKeyListener(this);

        zombieTimer = new javax.swing.Timer(30, this);
        zombieTimer.start();
    }

    public void actionPerformed(ActionEvent e) {

        if (!gameOver) {

            if (randGen.nextInt(20) == 0)
                zombiesList.add(new Rectangle(randGen.nextInt(450), 0, 30, 30));

            for (Rectangle z : zombiesList) {
                if (z.y < playerY) z.y += 2;
                if (z.x < playerX) z.x += 1;
                if (z.x > playerX) z.x -= 1;
            }

            Rectangle player = new Rectangle(playerX, playerY, 40, 40);

            for (Rectangle z : zombiesList) {
                if (player.intersects(z)) {
                    gameOver = true;
                    zombieTimer.stop();
                }
            }

            score++;

            zombiesList.removeIf(z -> z.y > 500);
        }

        repaint();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(Color.BLUE);
        g.fillRect(playerX, playerY, 40, 40);

        g.setColor(Color.GREEN);
        for (Rectangle z : zombiesList)
            g.fillRect(z.x, z.y, 30, 30);

        g.setColor(Color.WHITE);
        g.drawString("Score: " + score, 10, 40);
        g.drawString("ESC = Menu", 10, 20);

        if (gameOver)
            g.drawString("GAME OVER!", 180, 250);
    }

    public void keyPressed(KeyEvent e) {
        if (!gameOver) {
            if (e.getKeyCode() == KeyEvent.VK_LEFT) playerX -= 10;
            if (e.getKeyCode() == KeyEvent.VK_RIGHT) playerX += 10;
            if (e.getKeyCode() == KeyEvent.VK_UP) playerY -= 10;
            if (e.getKeyCode() == KeyEvent.VK_DOWN) playerY += 10;
        }

        if (e.getKeyCode() == KeyEvent.VK_ESCAPE)
            hubRef.showScreen("Menu");
    }

    public void keyReleased(KeyEvent e) {}
    public void keyTyped(KeyEvent e) {}
}