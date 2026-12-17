package cz.gennario.gennarioframework.utils.centermessage;

public final class CenterMessage {

    private final static int CENTER_PX = 154;

    public static String getCenteredMessage(String message) {
        if (message == null || message.equals("")) return ("");

        int messagePxSize = 0;
        boolean previousCode = false;
        boolean isBold = false;

        int hex = 0;
        for (char c : message.toCharArray()) {
            // the six digits of a §#rrggbb colour take no width
            if (hex > 0) {
                hex--;
            } else if (c == '§') {
                previousCode = true;
                continue;
            } else if (previousCode == true) {
                previousCode = false;
                if (c == '#') {
                    hex = 6;
                    isBold = false;
                } else if (c == 'l' || c == 'L') {
                    isBold = true;
                    continue;
                } else isBold = false;
            } else {
                DefaultFontInfo dFI = DefaultFontInfo.getDefaultFontInfo(c);
                messagePxSize += isBold ? dFI.getBoldLength() : dFI.getLength();
                messagePxSize++;
            }
        }

        int halvedMessageSize = messagePxSize / 2;
        int toCompensate = CENTER_PX - halvedMessageSize;
        int spaceLength = DefaultFontInfo.SPACE.getLength() + 1;
        int compensated = 0;
        StringBuilder sb = new StringBuilder();
        while (compensated < toCompensate) {
            sb.append(" ");
            compensated += spaceLength;
        }
        return (sb.toString() + message);
    }

}
