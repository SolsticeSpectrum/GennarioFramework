package cz.gennario.gennarioframework.platform;

import java.util.List;

public interface TextDisplayEntity extends DisplayEntity {

    void text(String text);

    void updateText(Viewer viewer, List<String> lines);

    void scale(float scale);

    void defaultBackground();

    void fixedBillboard();

}
