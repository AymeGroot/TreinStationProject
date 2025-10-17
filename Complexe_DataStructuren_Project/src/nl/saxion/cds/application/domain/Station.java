package nl.saxion.cds.application.domain;

import nl.saxion.cds.collection.SaxGraph;

public record Station(String code, String name, String type, Coordinate coordinate) {
    public static final SaxGraph.Estimator<Station> HAVERSINE_ESTIMATOR = (o1, o2) -> o1.coordinate().haversineDistance(o2.coordinate());

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Station) {
            return code.equals(((Station) obj).code());
        }
        return false;
    }

    //geeft de geografische coordinate terug
    public Coordinate getCoordinate(){
        return coordinate;
    }
    //geeft de type terug bijv. ("megastation")
    public String getType(){
        return type;
    }
    //geeft de name terug
    public String getName(){
        return name;
    }
    //geeft de code terug
    public String getCode(){
        return code;
    }

    @Override
    public String toString() {
        return name + '(' + code + ')';
    }
}
