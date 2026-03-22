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

    static class Picture {
        private final Image image;
        private final String name;

        Picture(Image image, String name) {
            this.image = image;
            this.name = name;
        }
    }

    static class Layer {
        private final CircularLinkedList<Picture> pictures;
        private final ListIterator<Picture> iterator;
        private final String title;
        private final Label label = new Label();
        private final ImageView imageView = new ImageView();
        private final Spinner<Integer> index = new Spinner<>(Integer.MIN_VALUE, Integer.MAX_VALUE, 0);
        private final ToggleButton autoplay = new ToggleButton("Auto");

        Layer(String title, CircularLinkedList<Picture> pictures) {
            this.pictures = pictures;
            this.iterator = pictures.iterator();
            this.title = title;
            setData(pictures.get(0));

            index.setEditable(true);
            index.valueProperty().addListener((observable, before, after) -> {
                setIteratorIndex(after);
                setData(iterator.next());
            });

            autoplay.setOnAction(e -> {
                if (autoplay.isSelected()) {
                    autoplay.setText("Stop");
                } else {
                    autoplay.setText("Auto");
                }
            });
        }

        /**
         * Run through the iterator until the nextIndex is the desired index
         * @param index the index to set to
         */
        private void setIteratorIndex(int index) {
            // ensure the index is between 0 and pictures.size() - 1
            final int normalizedIndex = ((index % pictures.size()) + pictures.size()) % pictures.size();
            final int distance = normalizedIndex - iterator.nextIndex();
            final int cutoff = pictures.size() / 2;

            // Take the shortest path around the circle
            if ((distance >= 0 && distance < cutoff) || (distance < 0 && -distance > cutoff)) {
                while (iterator.nextIndex() % pictures.size() != normalizedIndex) {
                    iterator.next();
                }
            } else {
                while (iterator.nextIndex() % pictures.size() != normalizedIndex) {
                    iterator.previous();
                }
            }
        }

        /**
         * Set the output nodes to display a Picture
         * @param picture the picture to display
         */
        private void setData(Picture picture) {
            imageView.setImage(picture.image);
            label.setText(String.format("%s: %s", title, picture.name));
        }

        /**
         * Advance iterator and update the display if autoplay is on
         * Called by a global Timeline below
         */
        public void auto() {
            if (autoplay.isSelected()) {
                iterator.next();
                index.getValueFactory().setValue(index.getValue() + 1);
            }
        }

        /**
         * Package all the controls into a Node
         * @return the node with the controls
         */
        public Node getControls() {
            final VBox vbox = new VBox(label, new HBox(index, autoplay));
            vbox.setAlignment(Pos.CENTER_LEFT);

            return vbox;
        }
    }

    private CircularLinkedList<Picture> readCSV(String path) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(path));
        CircularLinkedList<Picture> list = new CircularLinkedList<>();

        String line = null;
        while ((line = reader.readLine()) != null) {
            final String[] data = line.split(",");
            list.add(new Picture(new Image(data[0]), data[1]));
        }

        reader.close();

        return list;
    }

    @Override
    public void start(Stage stage) {
        CircularLinkedList<Picture> backgroundList, animalList, hatList;
        try {
            backgroundList = readCSV("images/backgrounds.csv");
            animalList = readCSV("images/animals.csv");
            hatList = readCSV("images/hats.csv");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Layer backgrounds = new Layer("Background", backgroundList);
        Layer animals = new Layer("Animal", animalList);
        Layer hats = new Layer("Hat", hatList);

        VBox controls = new VBox(hats.getControls(), animals.getControls(), backgrounds.getControls());
        controls.setAlignment(Pos.CENTER);
        VBox.setMargin(controls, new Insets(10));

        HBox hbox = new HBox(new StackPane(backgrounds.imageView, animals.imageView, hats.imageView), controls);
        hbox.setAlignment(Pos.CENTER);
        HBox.setMargin(controls, new Insets(10));

        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(3), e -> {
            backgrounds.auto();
            animals.auto();
            hats.auto();
        }));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();

        Scene scene = new Scene(hbox, 600, 400);
        stage.setScene(scene);
        stage.setTitle("Animals try on hats!");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }

}
