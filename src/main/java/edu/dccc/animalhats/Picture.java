package edu.dccc.animalhats;

import javafx.scene.image.Image;

class Picture {
    private final Image image;
    private final String name;

    Picture(Image image, String name) {
        this.image = image;
        this.name = name;
    }

    public Image getImage() {
        return image;
    }

    public String getName() {
        return name;
    }
}
