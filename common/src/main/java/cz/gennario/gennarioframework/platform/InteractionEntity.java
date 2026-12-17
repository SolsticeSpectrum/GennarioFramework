package cz.gennario.gennarioframework.platform;

public interface InteractionEntity {

    @FunctionalInterface
    interface ClickHandler {
        void click(Viewer viewer, boolean leftClick);
    }

    void onClick(ClickHandler handler);

    void destroy();

}
