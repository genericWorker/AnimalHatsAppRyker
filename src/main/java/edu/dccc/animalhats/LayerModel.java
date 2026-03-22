package edu.dccc.animalhats;

import edu.dccc.animalhats.Picture;
import edu.dccc.store.CircularLinkedList;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.util.ListIterator;

public class LayerModel {
    private final CircularLinkedList<Picture> pictures;
    private final ListIterator<Picture> iterator;
    private final String title;
    private final ObjectProperty<Picture> currentPicture = new SimpleObjectProperty<>();

    public LayerModel(String title, CircularLinkedList<Picture> pictures) {
        this.title = title;
        this.pictures = pictures;
        this.iterator = pictures.iterator();
        // Initialize state
        if (!pictures.isEmpty()) {
            this.currentPicture.set(iterator.next());
        }
    }

    public void next() {
        // If we were moving 'previous', we might need to skip one to avoid repeating
        currentPicture.set(iterator.next());
    }

    public void previous() {
        // CircularLinkedList iterators handle the wrap-around
        currentPicture.set(iterator.previous());
    }

    public void setIndex(int targetIndex) {
        int size = pictures.size();
        if (size == 0) return;

        int normalizedTarget = ((targetIndex % size) + size) % size;

        // Move iterator to the target index using shortest path
        // (Move this logic from your Controller to here!)
        while (getCurrentIndex() != normalizedTarget) {
            if (shouldMoveForward(normalizedTarget)) {
                next();
            } else {
                previous();
            }
        }
    }

    private int getCurrentIndex() {
        // ListIterator.nextIndex() returns the index of the element
        // that would be returned by a call to next().
        return (iterator.nextIndex() - 1 + pictures.size()) % pictures.size();
    }

    private boolean shouldMoveForward(int target) {
        // Logic to determine if forward or backward is faster
        int current = getCurrentIndex();
        int diff = (target - current + pictures.size()) % pictures.size();
        return diff <= pictures.size() / 2;
    }

    public ObjectProperty<Picture> currentPictureProperty() { return currentPicture; }
    public String getTitle() { return title; }
}