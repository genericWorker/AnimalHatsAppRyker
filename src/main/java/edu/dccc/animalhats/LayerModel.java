package edu.dccc.animalhats;

import edu.dccc.store.CircularLinkedList;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.util.ListIterator;

public class LayerModel {
    private final CircularLinkedList<Picture> pictures;
    private final ListIterator<Picture> iterator;
    private final String title;
    // We use a property so the View can "listen" for changes
    private final ObjectProperty<Picture> currentPicture = new SimpleObjectProperty<>();

    public LayerModel(String title, CircularLinkedList<Picture> pictures) {
        this.title = title;
        this.pictures = pictures;
        this.iterator = pictures.iterator();
        this.currentPicture.set(pictures.get(0));
    }

    public void next() {
        currentPicture.set(iterator.next());
    }

    public void previous() {
        currentPicture.set(iterator.previous());
    }

    // Getters for the title and the currentPicture property
    public ObjectProperty<Picture> currentPictureProperty() { return currentPicture; }
    public String getTitle() { return title; }
}
