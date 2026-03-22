package edu.dccc.animalhats;

import edu.dccc.store.CircularLinkedList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.ImageView;
import java.util.ListIterator;

public class LayerController {
    @FXML private Label statusLabel;
    @FXML private Spinner<Integer> indexSpinner;
    @FXML private ToggleButton autoplayBtn;

    private String title;
    private CircularLinkedList<Picture> pictures;
    private ListIterator<Picture> iterator;
    private ImageView imageView;

    public void init(String title, CircularLinkedList<Picture> pictures, ImageView imageView) {
        this.title = title;
        this.pictures = pictures;
        this.iterator = pictures.iterator();
        this.imageView = imageView;

        // Initialize Spinner with a wide range and current value 0
        indexSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(Integer.MIN_VALUE, Integer.MAX_VALUE, 0)
        );
        indexSpinner.setEditable(true);

        // Initial update
        updateDisplay(pictures.get(0));

        // Listener for manual spinner changes
        indexSpinner.valueProperty().addListener((obs, oldVal, newVal) -> {
            setIteratorIndex(newVal);
            // After moving the iterator to the right spot, peek at the next item
            updateDisplay(iterator.next());
            // We call .next() but the setIteratorIndex ensures the 'next' item is the one we want
        });
    }

    private void updateDisplay(Picture pic) {
        // Updated to use the getter methods from your Picture class
        imageView.setImage(pic.getImage());
        statusLabel.setText(String.format("%s: %s", title, pic.getName()));
    }

    private void setIteratorIndex(int index) {
        int size = pictures.size();
        // Normalize the index to handle negative numbers from the spinner
        int normalizedIndex = ((index % size) + size) % size;

        int distance = normalizedIndex - (iterator.nextIndex() % size);
        int cutoff = size / 2;

        // Implementation of your "Shortest Path" logic
        if ((distance >= 0 && distance < cutoff) || (distance < 0 && -distance > cutoff)) {
            while (iterator.nextIndex() % size != normalizedIndex) {
                iterator.next();
            }
        } else {
            while (iterator.nextIndex() % size != normalizedIndex) {
                iterator.previous();
            }
        }
    }

    public void autoStep() {
        if (autoplayBtn.isSelected()) {
            // Incrementing the spinner value automatically triggers the listener above
            indexSpinner.getValueFactory().setValue(indexSpinner.getValue() + 1);
        }
    }

    @FXML
    private void onToggleAutoplay() {
        autoplayBtn.setText(autoplayBtn.isSelected() ? "Stop" : "Auto");
    }
}