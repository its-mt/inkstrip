package local.inkstrip;

final class Placement {
    private static final int LEFT = 39, RIGHT = 367;
    final int iconX, start, available;

    Placement(boolean right, int iconWidth) {
        int reserved = iconWidth == 0 ? 0 : iconWidth + 12;
        iconX = right ? RIGHT - iconWidth : LEFT;
        start = right ? LEFT : LEFT + reserved;
        available = RIGHT - LEFT - reserved;
    }

    float lineX(int alignment, int width) {
        return start + alignment * (available - width) / 2f;
    }
}
