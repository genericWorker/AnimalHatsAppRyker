package edu.dccc.animalhats;

import edu.dccc.store.CircularLinkedList;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ListIterator;

public class AnimalHatsApp extends Application {

    // Helper class to manage each individual layer (Background, Animal, Hat)
    static class Layer {
        private final CircularLinkedList<Picture> pictures;
        private final ListIterator<Picture> iterator;
        private final String title;
        private final Label label = new Label();
        private final ImageView imageView = new ImageView();
        private final Spinner<Integer> index = new Spinner<>();
        private final ToggleButton autoplay = new ToggleButton("Auto");

        Layer(String title, CircularLinkedList<Picture> pictures) {
            this.pictures = pictures;
            this.iterator = pictures.iterator();
            this.title = title;

            // Fix 1: Properly initialize Spinner Value Factory
            index.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(Integer.MIN_VALUE, Integer.MAX_VALUE, 0));
            index.setEditable(true);

            // Set initial state
            if (!pictures.isEmpty()) {
                setData(pictures.get(0));
            }

            // Fix 2: Prevent recursive updates by checking if index actually changed
            index.valueProperty().addListener((observable, before, after) -> {
                setIteratorIndex(after);
                // Peek at next item without moving iterator permanently in a way that skips
                if (iterator.hasNext()) {
                    setData(iterator.next());
                }
            });

            autoplay.setOnAction(e -> autoplay.setText(autoplay.isSelected() ? "Stop" : "Auto"));
        }

        private void setIteratorIndex(int target) {
            int size = pictures.size();
            if (size == 0) return;

            int normalizedIndex = ((target % size) + size) % size;

            // Shortest path logic
            while (iterator.nextIndex() % size != normalizedIndex) {
                int current = iterator.nextIndex() % size;
                int diff = (normalizedIndex - current + size) % size;
                if (diff <= size / 2) {
                    iterator.next();
                } else {
                    iterator.previous();
                }
            }
        }

        private void setData(Picture picture) {
            if (picture != null) {
                imageView.setImage(picture.getImage());
                label.setText(String.format("%s: %s", title, picture.getName()));
            }
        }

        public void auto() {
            if (autoplay.isSelected()) {
                // Incrementing the spinner value triggers the listener automatically
                index.getValueFactory().setValue(index.getValue() + 1);
            }
        }

        public Node getControls() {
            HBox controls = new HBox(5, index, autoplay);
            controls.setAlignment(Pos.CENTER_LEFT);
            VBox vbox = new VBox(5, label, controls);
            vbox.setAlignment(Pos.CENTER_LEFT);
            return vbox;
        }
    }

    private CircularLinkedList<Picture> readCSV(String path) throws IOException {
        CircularLinkedList<Picture> list = new CircularLinkedList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                // Fix 3: Handle potential whitespace in CSV and image loading
                if (data.length >= 2) {
                    Image img = new Image(data[0].trim(), true); // 'true' enables background loading
                    list.add(new Picture(img, data[1].trim()));
                }
            }
        }
        return list;
    }

    @Override
    public void start(Stage stage) {
        CircularLinkedList<Picture> backgroundList, animalList, hatList;
        try {
            // Ensure paths are correct relative to project root
            backgroundList = readCSV("images/backgrounds.csv");
            animalList = readCSV("images/animals.csv");
            hatList = readCSV("images/hats.csv");
        } catch (IOException e) {
            System.err.println("Could not load CSV files. Make sure 'images' folder exists at project root.");
            throw new RuntimeException(e);
        }

        Layer backgrounds = new Layer("Background", backgroundList);
        Layer animals = new Layer("Animal", animalList);
        Layer hats = new Layer("Hat", hatList);

        // Fix 4: Set ImageView sizing so they stack correctly
        for (Layer l : new Layer[]{backgrounds, animals, hats}) {
            l.imageView.setFitWidth(400);
            l.imageView.setPreserveRatio(true);
        }

        VBox controlsArea = new VBox(20, hats.getControls(), animals.getControls(), backgrounds.getControls());
        controlsArea.setPadding(new Insets(10));
        controlsArea.setAlignment(Pos.CENTER);

        StackPane imageDisplay = new StackPane(backgrounds.imageView, animals.imageView, hats.imageView);
// Pin the images to the top of the StackPane area
        imageDisplay.setAlignment(Pos.TOP_CENTER);

        HBox root = new HBox(10, imageDisplay, controlsArea);
        root.setAlignment(Pos.CENTER);
      //  root.setPadding(new Insets(5, 20, 20, 20));

        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(3), e -> {
            backgrounds.auto();
            animals.auto();
            hats.auto();
        }));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();

        stage.setScene(new Scene(root, 850, 590));
        stage.sizeToScene();
        stage.setTitle("Animal Hats");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}