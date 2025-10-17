package nl.saxion.cds.application.io;

import nl.saxion.cds.application.domain.Coordinate;
import nl.saxion.cds.application.domain.Station;
import nl.saxion.cds.application.domain.Track;
import nl.saxion.cds.collection.SaxArrayList;
import nl.saxion.cds.collection.SaxList;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class CSVReader {


    /**
    * Laad alle stations uit van een CSV.
    * Geeft een filename mee, wordt gecheckt of die geldig is.
    * returnt een lijst met alle station erin.
    *
    */
    public static SaxArrayList<Station> loadStations(String filename) {
        SaxArrayList<Station> stations = new SaxArrayList<>();
        try (Scanner sc = new Scanner(new File(filename))) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                if(line.trim().isEmpty() || line.trim().startsWith("code")) continue;

                String[] split = line.split(",");
                String codeStation = split[0];
                String nameStation = split[1];
                String typeStation = split[2];
                double latitude = Double.parseDouble(split[3]);
                double longitude = Double.parseDouble(split[4]);

                Coordinate coordinate = new Coordinate(nameStation, latitude, longitude);
                Station station = new Station(codeStation, nameStation, typeStation, coordinate);

                stations.addElement(station);
            }

        } catch (FileNotFoundException fnfe) {
            throw new RuntimeException("Can't open file " + filename, fnfe);
        }
        return stations;
    }



    public static SaxArrayList<Track> loadTrucks(String fileName) {
        SaxArrayList<Track> tracks = new SaxArrayList<>();
        try(Scanner sc = new Scanner(new File(fileName))) {
            while( sc.hasNextLine()) {
                String line = sc.nextLine();
                if(line.trim().isEmpty() || line.trim().startsWith("from")) continue;

                String[] split = line.split(",");
                String fromTrackName = split[0];
                String toTrackName = split[1];
                double cost =  Double.parseDouble(split[2]);
                double lengthInKm = Double.parseDouble(split[3]);

                Track track = new Track(fromTrackName, toTrackName, cost, lengthInKm);
                tracks.addElement(track);
            }
        }catch (FileNotFoundException fnfe){
            throw new RuntimeException("file not found" + fileName, fnfe);
        }
        return tracks;
    }
}
