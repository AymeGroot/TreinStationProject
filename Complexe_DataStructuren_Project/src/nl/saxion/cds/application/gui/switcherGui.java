package nl.saxion.cds.application.gui;

import nl.saxion.app.SaxionApp;
import nl.saxion.app.interaction.GameLoop;
import nl.saxion.app.interaction.KeyboardEvent;
import nl.saxion.app.interaction.MouseEvent;

public class switcherGui implements GameLoop {

    private mapGui map;
    private consoleGui console;
    private boolean showMap = true;

    @Override
    public void init() {
        map = new mapGui();
        console = new consoleGui();
        map.init();
        console.init();
    }

    @Override
    public void loop() {
        SaxionApp.clear();
        if (showMap) {
            map.loop();
        } else {
            console.loop();
        }

        SaxionApp.drawText("Druk op TAB om te wisselen", 20, SaxionApp.getHeight() - 40, 20);
    }

    @Override
    public void keyboardEvent(KeyboardEvent event) {
        if (event.isKeyPressed() && event.getKeyCode() == KeyboardEvent.VK_TAB) {
            showMap = !showMap;
        }

        // stuur events door naar de actieve GUI
        if (showMap) {
            map.keyboardEvent(event);
        } else {
            console.keyboardEvent(event);
        }
    }

    @Override
    public void mouseEvent(MouseEvent mouseEvent) {
        if (showMap) {
            map.mouseEvent(mouseEvent);
        } else {
            console.mouseEvent(mouseEvent);
        }
    }
}

