package net.joeclark;

import java.io.IOException;

import dev.tamboui.layout.Constraint;
import dev.tamboui.layout.Layout;
import dev.tamboui.style.Color;
import dev.tamboui.style.Style;
import dev.tamboui.terminal.Backend;
import dev.tamboui.terminal.BackendFactory;
import dev.tamboui.terminal.Frame;
import dev.tamboui.terminal.Terminal;
import dev.tamboui.tui.event.EventParser;
import dev.tamboui.tui.event.KeyEvent;
import dev.tamboui.widgets.block.Block;
import dev.tamboui.widgets.paragraph.Paragraph;

public class TheLastTerminal {

    private static final int FPS = 12;
    private static final int INTERVAL = 1000/FPS;


    public static void main(String[] args) throws Exception {
        try( var backend = BackendFactory.create()) {

            backend.enableRawMode(); // disable line buffering
            backend.hideCursor();
            backend.enterAlternateScreen();
            var terminal = new Terminal<>(backend);

            // initialize game data
            Game game = new Game();


            // game loop
            boolean gameOver = false;
            while(!gameOver) {
                //boolean timeTaken = false;
                long start = System.nanoTime();

                // 1. draw screen
                terminal.draw(frame -> render(frame, game));
                // 2. check and process input
                gameOver = processInput(backend, game);
                // 3. if (time taken) update world
                // 4. sleep until interval reached
                long elapsed = (System.nanoTime() - start) / 1000000;
                if(elapsed > 0) Thread.sleep(INTERVAL - elapsed);
                // 5. update animations
                game.animatePlayer();

            }
        }
    }

    private static boolean processInput(Backend backend, Game game) throws Exception {
        var event = EventParser.readEvent(backend, 20);
        switch(event) {
            case KeyEvent k when k.isCharIgnoreCase('q') : return true;
            case KeyEvent k : handleKey(k, game); // do something with k
            case null, default : { }
        }

        // if(event instanceof KeyEvent k &&
        //     (k.isCharIgnoreCase('q') || k.isCtrlC())
        // ) {
        //     return true;
        // }
        return false;
    }

    private static void handleKey(KeyEvent k, Game game) {
        if(k.isUp()) {
            --game.y;
        }
        if(k.isDown()) {
            ++game.y;
        }
        if(k.isLeft()) {
            --game.x;
        }
        if(k.isRight()) {
            ++game.x;
        }
    }

    private static void render(Frame frame, Game game) {

        // split layout into 3 parts
        var mainLayout = Layout.vertical()
            .constraints(
                Constraint.length(1),
                Constraint.fill(),
                Constraint.length(4))
            .split(frame.area());

        // draw title
        var header = Paragraph.builder()
                .text("The Last Terminal")
                .centered()
                .style(Style.EMPTY.fg(Color.BLACK).bg(Color.BLUE))
                .build();
        frame.renderWidget(header, mainLayout.get(0));

        // draw message box
        var footer = Paragraph.builder()
                .text("Press Q to quit in despair.")
                .block(Block.bordered())
                .style(Style.EMPTY.fg(Color.CYAN))
                .build();
        frame.renderWidget(footer, mainLayout.get(2));

        // draw @ in the center
        frame.buffer().setString(
            game.x, game.y, "@", 
            Style.EMPTY.fg(game.getAtColor()));

    }
    
}
