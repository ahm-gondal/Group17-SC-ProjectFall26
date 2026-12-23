package presentation;

import java.util.ArrayList;
import java.util.List;

public class ScreenEventManager {
    private List<ScreenObserver> observers = new ArrayList<>();
    private String latestEvent;

    public void addObserver(ScreenObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(ScreenObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers(String event) {
        latestEvent = event;
        for (ScreenObserver observer : observers) {
            observer.update(latestEvent);
        }
    }
}
