package nl.saxion.cds.application.domain;

public record Track(String from, String to, double cost, double distance) {
    @Override
    public String toString() {
        return "{" + from + "=>" + to + "=" + distance + "}";
    }


    //De code van de begin station
    public String from(){
        return from;
    }
    //De code van eind station
    public String to(){
        return to;
    }
}
