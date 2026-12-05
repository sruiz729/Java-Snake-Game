import javax.swing.JFrame;

public class Snake {
    public static void main(String[] args) {

        final int WIDTH = 800;
        final int HEIGHT = 600;

        JFrame window = new JFrame("Snake"); //JFrame is the window itself
        SnakeGame game = new SnakeGame(WIDTH, HEIGHT);
        window.add(game);

        window.setSize(WIDTH, HEIGHT);
        window.setLocationRelativeTo(null); //places window in the center of the screen
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);
        window.setVisible(true);
        window.pack();

        game.gameStart();
    }
}