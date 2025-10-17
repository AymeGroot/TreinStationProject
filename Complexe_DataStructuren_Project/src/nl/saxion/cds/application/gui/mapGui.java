package nl.saxion.cds.application.gui;

import nl.saxion.app.SaxionApp;
import nl.saxion.app.interaction.GameLoop;
import nl.saxion.app.interaction.KeyboardEvent;
import nl.saxion.app.interaction.MouseEvent;
import nl.saxion.cds.application.domain.Station;
import nl.saxion.cds.application.domain.Track;
import nl.saxion.cds.application.io.CSVReader;
import nl.saxion.cds.collection.SaxArrayList;
import nl.saxion.cds.collection.SaxHashMap;

import java.awt.*;

/**
 * Deze klasse tekent het spoorwegnetwerk van Nederland.
 * De stations en verbindingen komen uit CSV-bestanden.
 * De positie van de stations wordt geschaald zodat drie referentiepunten (HDR, MT, DZ) op de juiste plaats staan.
 * Het kaartbeeld van Nederland wordt geschaald naar het venster.
 */
public class mapGui implements GameLoop {

    private SaxArrayList<Track> tracks;
    private SaxArrayList<Station> stations;         // Voor tekenen
    private SaxHashMap<String, Station> stationMap; // Voor snelle lookup
    private Station selectedStation = null;

    // Coördinaten van de gegeven stations in lengte- en breedtegraad
    private double lonHDR, latHDR, lonMT, latMT, lonDZ, latDZ;

    // Pixelposities van de gegeven stations op de originele kaart
    private static final double HDR_X = 600;
    private static final double HDR_Y = 400;
    private static final double MT_X = 1024;
    private static final double MT_Y = 1840;
    private static final double DZ_X = 1490;
    private static final double DZ_Y = 150;

    // Originele grootte van de kaartafbeelding
    private static final double IMAGE_WIDTH = 1620, IMAGE_HEIGHT = 1920;

    /**
     * Constructor. Maakt lege lijsten voor tracks en stations.
     */
    public mapGui() {
        tracks = new SaxArrayList<>();
        stations = new SaxArrayList<>();
        stationMap = new SaxHashMap<>();
    }

    /**
     * Wordt 1x aangeroepen aan het begin.
     * Laadt tracks en stations uit CSV-bestanden en bepaalt de referentie-coördinaten.
     */
    @Override
    public void init() {
        tracks = CSVReader.loadTrucks("resources/tracks.csv");
        stations = CSVReader.loadStations("resources/stations.csv");


        // Vul de HashMap
        for (Station s : stations) {
            stationMap.put(s.getCode(), s);
        }

        // Zoek de stations HDR, MT, DZ en sla hun coördinaten op.
        Station hdr = findStationByCode("HDR");
        Station mt = findStationByCode("MT");
        Station dz = findStationByCode("DZ");

        if (hdr != null && mt != null && dz != null) {
            lonHDR = hdr.getCoordinate().longitude();
            latHDR = hdr.getCoordinate().latitude();
            lonMT  = mt.getCoordinate().longitude();
            latMT  = mt.getCoordinate().latitude();
            lonDZ  = dz.getCoordinate().longitude();
            latDZ  = dz.getCoordinate().latitude();
        } else {
            System.out.println("Referentiestations ontbreken!");
        }

        // Print de berekende pixelposities van de referentiestations (voor debuggen)
        printReferencePositions();
    }

    /**
     * Wordt elke frame aangeroepen.
     * Tekent de kaart, alle tracks en alle stations.
     */
    @Override
    public void loop() {
        SaxionApp.clear();
        SaxionApp.drawImage("resources/Nederland.png", 0, 0, SaxionApp.getWidth(), SaxionApp.getHeight());
        printAllTracks();
        printAllStations();

        // teken naam van aangeklikt station
        if (selectedStation != null) {
            SaxionApp.setTextDrawingColor(Color.white);
            SaxionApp.drawText(
                    selectedStation.getName(),
                    (int)getScreenX(selectedStation.getCoordinate().longitude()) + 12,
                    (int)getScreenY(selectedStation.getCoordinate().latitude()) - 5,
                    20
            );
        }
    }

    @Override
    public void keyboardEvent(KeyboardEvent keyboardEvent) {

    }

    @Override
    public void mouseEvent(MouseEvent mouseEvent) {
        if(mouseEvent.isMouseUp() && mouseEvent.isLeftMouseButton()){
            int mouseX = mouseEvent.getX();
            int mouseY = mouseEvent.getY();

            Station closestStation = null;
            double minDistance = Double.MAX_VALUE;

            for(Station station : stations){
                double stationX = getScreenX(station.getCoordinate().longitude());
                double stationY = getScreenY(station.getCoordinate().latitude());

                double dx = mouseX - stationX;
                double dy = mouseY - stationY;
                double distance = Math.sqrt(dx * dx + dy * dy);

                if(distance <= 10 && distance < minDistance){
                    minDistance = distance;
                    closestStation = station;
                }
            }

            if(closestStation != null) {
                System.out.println("Geklikt op station: " + closestStation.getName());
                selectedStation = closestStation;
            }
        }
    }

    /**
     * Tekent alle stations
     */
    private void printAllStations() {
        for (Station station : stations) {
            drawStation(station);
        }
    }

    /**
     * Tekent een station als een cirkel (rood voor megastation, groen voor normaal)
     * en zet de naam erbij als het een megastation is.
     */
    private void drawStation(Station station) {
        double x = getScreenX(station.getCoordinate().longitude());
        double y = getScreenY(station.getCoordinate().latitude());

        if (station.getType().equalsIgnoreCase("megastation")) {
            SaxionApp.setFill(Color.RED);
            SaxionApp.drawCircle((int)x, (int)y, 8);
        } else if (station.getType().equalsIgnoreCase("knooppuntIntercitystation")) {
            SaxionApp.setFill(Color.BLUE);
            SaxionApp.drawCircle((int)x, (int)y, 6);

        }else{
            SaxionApp.setFill(Color.GREEN);
            SaxionApp.drawCircle((int)x, (int)y, 4);
        }
    }

    /**
     * Tekent alle tracks (lijnen tussen stations)
     * pakt de x en y van de stations en tekent een lijn ertussen
     */
    private void printAllTracks() {
        for (Track track : tracks) {
            Station from = findStationByCode(track.from());
            Station to = findStationByCode(track.to());
            if (from != null && to != null) {
                double x1 = getScreenX(from.getCoordinate().longitude());
                double y1 = getScreenY(from.getCoordinate().latitude());
                double x2 = getScreenX(to.getCoordinate().longitude());
                double y2 = getScreenY(to.getCoordinate().latitude());
                SaxionApp.setTextDrawingColor(Color.black);
                SaxionApp.drawLine((int)x1, (int)y1, (int)x2, (int)y2);
            }
        }
    }

    /**
     * Je berekent hoe ver het station tussen Den Helder en Delfzijl in ligt,
     * en vertaalt dat naar de pixel-positie tussen HDR_X en DZ_X.
     * ______________________________________
     * lon: de lengtegraad van het station.
     * lonHDR: lengtegraad van Den Helder (links-anker).
     * lonDZ: lengtegraad van Delfzijl (rechts-anker).
     * HDR_X: de vaste x-pixel van Den Helder op de kaart.
     * DZ_X: de vaste x-pixel van Delfzijl op de kaart.
     */
    private double getImageX(double lon) {
        return HDR_X + (lon - lonHDR) / (lonDZ - lonHDR) * (DZ_X - HDR_X);
    }

    /**
     * Hier bereken hoe ver het station tussen Maastricht en Delfzijl in ligt,
     * en vertaalt dat naar de juiste y-pixel.
     * ______________________________________
     * lat: de breedtegraad van het station.
     * latMT: breedtegraad van Maastricht (onder-anker).
     * latDZ: breedtegraad van Delfzijl (boven-anker).
     * MT_Y: de vaste y-pixel van Maastricht op de kaart.
     * DZ_Y: de vaste y-pixel van Delfzijl op de kaart.
     */
    private double getImageY(double lat) {
        return MT_Y + (lat - latMT) / (latDZ - latMT) * (DZ_Y - MT_Y);
    }

    /**
     * Schaal de pixelpositie op de originele kaart naar het venster.
     */
    private double getScreenX(double lon) {
        return getImageX(lon) * SaxionApp.getWidth() / IMAGE_WIDTH;
    }
    private double getScreenY(double lat) {
        return getImageY(lat) * SaxionApp.getHeight() / IMAGE_HEIGHT;
    }

    /**
     * Zoek een station op code.
     *  met een hasmap want zoeken met hasmap is O(1) en met een lijst O(n)
     *  @return het station of null als niet gevonden
     */
    private Station findStationByCode(String code) {
        return stationMap.get(code);
    }

    /**
     * Print de pixelpositie van de referentiestations (voor debuggen).
     */
    private void printReferencePositions() {
        String[] codes = {"HDR", "MT", "DZ"};
        for (String code : codes) {
            Station s = findStationByCode(code);
            if (s != null) {
                double x = getScreenX(s.getCoordinate().longitude());
                double y = getScreenY(s.getCoordinate().latitude());
                System.out.println(code + " pixel position: x=" + x + ", y=" + y);
            }
        }
    }
}