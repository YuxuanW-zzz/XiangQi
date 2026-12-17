package edu.sustech.xiangqi.ai;

public enum Difficulty {
    EASY(2, 250), NORMAL(3, 850), HARD(4, 2000);

    public final int depth;
    final int millis;

    Difficulty(int depth, int millis) {
        this.depth = depth;
        this.millis = millis;
    }
}
