import java.awt.*;
import javax.swing.*;

import java.awt.event.*;
import java.awt.font.TextLayout;
import java.util.List;
import java.util.Random;
import java.util.ArrayList;
import java.util.HashSet;


public class SnakeGame extends JPanel implements ActionListener{
    private final int width;
    private final int height;
    private final int cellSize;
    private final Random random = new Random();
    private static final int FRAME_RATE = 20;
    private boolean gameStarted = false;
    private boolean gameOver = false;
    private int highScore;
    private Direction currDirection = Direction.RIGHT;
    private Direction newDirection = Direction.RIGHT;
    private final List<GamePoint> ekans = new ArrayList<>();
    private GamePoint food;

    private enum Direction {
        UP, DOWN, LEFT, RIGHT
    }

    public SnakeGame(final int width, final int height) {
        this.width = width;
        this.height = height;
        this.cellSize = width / (FRAME_RATE * 2);

        setPreferredSize(new Dimension(width, height));
        setBackground(Color.BLACK);
    }

    public void gameStart() {
        resetGameData();

        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        requestFocusInWindow();

        //addition of Key Listener for keyboard presses
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(final KeyEvent e) {
                handleKeyEvent(e.getKeyCode());
            }
        });

        new Timer(1000 / FRAME_RATE, this).start();
    }

    private void resetGameData() {
        ekans.clear();
        ekans.add(new GamePoint(width / 2, height / 2));
        makeFood();
    }

    @Override
    protected void paintComponent (Graphics graphic) {
        super.paintComponent(graphic);

        if (!gameStarted) {
        // graphic.setColor(Color.WHITE);
        // graphic.setFont(graphic.getFont().deriveFont(30F));

        // int currentHeight = height / 3;
        // final var graphic2D = (Graphics2D) graphic;
        // final var frc = graphic2D.getFontRenderContext();

        // final String msg = "Press the SPACEBAR\nto START!";

        // //For-each used to center a multi-line String
        // for (final var line : msg.split("\n")) {
        //     final var layout = new TextLayout (line, graphic.getFont(), frc);
        //     final var bounds = layout.getBounds();
        //     final var targetWidth = (float) ((width - bounds.getWidth()) / 2);

        //     layout.draw(graphic2D, targetWidth, currentHeight);
        //     currentHeight += graphic.getFontMetrics().getHeight();
        print (graphic, "Press the SPACEBAR\nto START!");
        }
    
        else {
            //Putting the food in the panel
            graphic.setColor(Color.RED);
            graphic.fillRect(food.x, food.y, cellSize, cellSize);
            
            //Creating the snake in the panel
            Color snakeColor = new Color (127, 18, 232);
            for (final var point : ekans) {
                graphic.setColor(snakeColor);
                graphic.fillRect(point.x, point.y, cellSize, cellSize);

                snakeColor = new Color((int)(snakeColor.getRed() * 0.95), (int)(snakeColor.getGreen() * 0.95), (int)(snakeColor.getBlue() * 0.95));
            }

            if (gameOver) {
                final int currentScore = ekans.size() - 1;
                if (currentScore > highScore) {
                    highScore = currentScore;
                }
                print (graphic, "Game Over\nHigh Score: "+highScore+"\n Score: "+currentScore+"\n Press SPACE to\nplay again!");
            }
        }
    }

    private void move() {
        currDirection = newDirection;

        final GamePoint currentHead = ekans.getFirst();
        final GamePoint newHead = switch(currDirection) {
            case UP ->
                new GamePoint(currentHead.x, currentHead.y - cellSize);
            case DOWN ->
                new GamePoint(currentHead.x, currentHead.y + cellSize);
            case LEFT ->
                new GamePoint(currentHead.x - cellSize, currentHead.y);
            case RIGHT ->
                new GamePoint(currentHead.x + cellSize, currentHead.y);
        };
        ekans.addFirst(newHead);

        if (newHead.equals(food)) {
            makeFood();
        }
        else if (isCollision()) {
            gameOver = true;
            ekans.removeFirst();
        }
        else {
            ekans.removeLast();
        }
    }

    private void makeFood () {
        do {
            food = new GamePoint(random.nextInt(width / cellSize) * cellSize, random.nextInt(height/cellSize) * cellSize);
        } while (ekans.contains(food));
    }

    private void handleKeyEvent(final int keyCode) {
        if (!gameStarted) {
            if (keyCode == KeyEvent.VK_SPACE) {
                    gameStarted = true;
                }
        }
        else if (!gameOver) {
            switch (keyCode) {
                case KeyEvent.VK_W:
                case KeyEvent.VK_UP:
                    if (currDirection != Direction.DOWN) {
                    newDirection = Direction.UP;
                    }
                    break;
                
                case KeyEvent.VK_A:
                case KeyEvent.VK_LEFT:
                    if (currDirection != Direction.RIGHT) {
                    newDirection = Direction.LEFT;
                    }
                    break;

                case KeyEvent.VK_D:
                case KeyEvent.VK_RIGHT:
                    if (currDirection != Direction.LEFT) {
                    newDirection = Direction.RIGHT;
                    }
                    break;

                case KeyEvent.VK_S:
                case KeyEvent.VK_DOWN:
                    if (currDirection != Direction.UP) {
                    newDirection = Direction.DOWN;
                    }
                    break;
            }
        }
        else if (keyCode == KeyEvent.VK_SPACE) {
            gameStarted = false;
            gameOver = false;
            resetGameData();
        }
    }

    private boolean isCollision() {
        final GamePoint head = ekans.getFirst();
        if (head.x < 0 || head.y < 0 || head.x >= width || head.y >= height || ekans.size() != new HashSet<>(ekans).size()) {
            return true;
        }
        else {
            return false;
        }
    }


    private void print(final Graphics graphic, final String msg) {
        graphic.setColor(Color.WHITE);
        graphic.setFont(graphic.getFont().deriveFont(30F));

        int currentHeight = height / 3;
        final var graphic2D = (Graphics2D) graphic;
        final var frc = graphic2D.getFontRenderContext();

        // final String msg = "Press the SPACEBAR\nto START!";

        //For-each used to center a multi-line String
        for (final var line : msg.split("\n")) {
            final var layout = new TextLayout (line, graphic.getFont(), frc);
            final var bounds = layout.getBounds();
            final var targetWidth = (float) ((width - bounds.getWidth()) / 2);

            layout.draw(graphic2D, targetWidth, currentHeight);
            currentHeight += graphic.getFontMetrics().getHeight();
        }
    }

    @Override
    public void actionPerformed (final ActionEvent e) {
        if (gameStarted && !gameOver) {
            move();
        }
        repaint();
    }

    private record GamePoint (int x, int y) {}
}

