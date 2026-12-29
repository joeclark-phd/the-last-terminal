package net.joeclark;

import java.io.IOException;

import dev.tamboui.layout.Constraint;
import dev.tamboui.layout.Layout;
import dev.tamboui.style.Color;
import dev.tamboui.style.Style;
import dev.tamboui.terminal.BackendFactory;
import dev.tamboui.terminal.Frame;
import dev.tamboui.terminal.Terminal;
import dev.tamboui.tui.event.EventParser;
import dev.tamboui.tui.event.KeyEvent;
import dev.tamboui.widgets.block.Block;
import dev.tamboui.widgets.paragraph.Paragraph;

public class TheLastTerminal {

    public static void main(String[] args) throws Exception {
        try( var backend = BackendFactory.create()) {

            backend.enableRawMode(); // disable line buffering
            backend.hideCursor();
            backend.enterAlternateScreen();
            var terminal = new Terminal<>(backend);

            // game loop
            boolean gameOver = false;
            while(!gameOver) {

                // render screen
                terminal.draw(frame -> render(frame));

                // wait for "Q" to quit
                var event = EventParser.readEvent(backend, 100);
                if(event instanceof KeyEvent k &&
                    (k.isCharIgnoreCase('q') || k.isCtrlC())
                ) {
                    gameOver = true;
                }

            }
        }
    }

    private static void render(Frame frame) {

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
        frame.buffer().setString(10, 10, "@", Style.EMPTY.fg(Color.YELLOW));

    }
    
}
