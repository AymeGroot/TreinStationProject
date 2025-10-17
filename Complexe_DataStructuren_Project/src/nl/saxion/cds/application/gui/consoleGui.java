package nl.saxion.cds.application.gui;

import nl.saxion.app.SaxionApp;
import nl.saxion.app.interaction.GameLoop;
import nl.saxion.app.interaction.KeyboardEvent;
import nl.saxion.app.interaction.MouseEvent;
import nl.saxion.cds.application.domain.Station;
import nl.saxion.cds.application.io.CSVReader;
import nl.saxion.cds.collection.SaxArrayList;

import java.awt.*;

public class consoleGui implements GameLoop {
        private SaxArrayList<Station> stations;
        private String userInput = "";
        private String stationInfo = "Typ een stationcode of naam en druk op enter";

    @Override
    public void init() {
        stations = CSVReader.loadStations("resources/stations.csv");
    }

    @Override
    public void loop() {
        SaxionApp.clear();
        SaxionApp.setTextDrawingColor(Color.WHITE);

        SaxionApp.drawText("Zoek station:", 20, 50, 20);
        SaxionApp.drawText("> " + userInput, 20, 80, 20);

        int y = 150;
        for (String line : stationInfo.split("\n")) {
            SaxionApp.drawText(line, 20, y, 20);
            y += 30; // afstand tussen regels
        }
    }


    @Override
    public void keyboardEvent(KeyboardEvent event) {
        if (event.isKeyPressed()) {
            char key = (char) event.getKeyCode();

            if (key == '\n') {
                stationInfo = searchStation(userInput.trim());
                userInput = "";
            } else if (key == '\b') {
                if (!userInput.isEmpty()) {
                    userInput = userInput.substring(0, userInput.length() - 1);
                }
            } else {
                userInput += key;
            }
        }
    }

    @Override
    public void mouseEvent(MouseEvent mouseEvent) {

    }

    private String searchStation(String input) {
        StringBuilder result = new StringBuilder();
        for (Station s : stations) {
            if (s.getCode().equalsIgnoreCase(input)
                    || s.getName().equalsIgnoreCase(input)
                    || s.getName().toLowerCase().contains(input.toLowerCase())
                    || s.getCode().toLowerCase().contains(input.toLowerCase())) {

                result.append("Gevonden: ")
                        .append(s.getName()).append(" (").append(s.getCode()).append(")\n")
                        .append(" Type: ").append(s.getType()).append("\n")
                        .append(" Locatie: ").append(s.getCoordinate()).append("\n\n");
            }
        }

        if (result.length() == 0) {
            return "Geen station gevonden met invoer: " + input;
        }
        return result.toString();
    }
}
