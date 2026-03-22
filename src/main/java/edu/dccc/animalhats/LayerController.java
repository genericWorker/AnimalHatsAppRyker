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
        // Guard against empty lists
        if (pictures == null || pictures.isEmpty()) {
            System.err.println("Warning: No pictures loaded for " + title);
            return;
        }

        this.title = title;
        this.pictures = pictures;
        this.iterator = pictures.iterator();
        this.imageView = imageView;

        indexSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(Integer.MIN_VALUE, Integer.MAX_VALUE, 0)
        );
        indexSpinner.setEditable(true);

        // Initial update
        updateDisplay(pictures.get(0));

        indexSpinner.valueProperty().addListener((obs, oldVal, newVal) -> {
            setIteratorIndex(newVal);
            // Move to target and update display
            if (iterator.hasNext()) {
                updateDisplay(iterator.next());
            }
        });
    }

    private void updateDisplay(Picture pic) {
        if (pic != null) {
            imageView.setImage(pic.getImage());
            statusLabel.setText(String.format("%s: %s", title, pic.getName()));
        }
    }

    private void setIteratorIndex(int index) {
        int size = pictures.size();
        int normalizedIndex = ((index % size) + size) % size;

        // Current position of iterator
        int currentPos = iterator.nextIndex() % size;
        int distance = normalizedIndex - currentPos;

        // Logic to find the shortest wrap-around distance
        if (Math.abs(distance) > size / 2) {
            distance = (distance > 0) ? distance - size : distance + size;
        }

        if (distance > 0) {
            for (int i = 0; i < distance; i++) iterator.next();
        } else {
            for (int i = 0; i < Math.abs(distance); i++) iterator.previous();
        }
    }

    public void autoStep() {
        if (autoplayBtn.isSelected()) {
            indexSpinner.getValueFactory().setValue(indexSpinner.getValue() + 1);
        }
    }

    @FXML
    private void onToggleAutoplay() {
        autoplayBtn.setText(autoplayBtn.isSelected() ? "Stop" : "Auto");
    }
}