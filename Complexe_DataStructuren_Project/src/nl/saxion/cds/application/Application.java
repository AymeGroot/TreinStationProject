package nl.saxion.cds.application;

import nl.saxion.app.SaxionApp;
import nl.saxion.cds.application.gui.consoleGui;
import nl.saxion.cds.application.gui.mapGui;
import nl.saxion.cds.application.gui.switcherGui;
import nl.saxion.cds.collection.SaxHashMap;

public class Application {

    public static void main(String[] args) {
        SaxionApp.startGameLoop(new switcherGui(), 810, 960, 60);

    }
}
