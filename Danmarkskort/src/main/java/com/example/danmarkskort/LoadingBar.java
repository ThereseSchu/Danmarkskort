package com.example.danmarkskort;

public class LoadingBar {
    int loadingState = 0;
    private static LoadingBar loadingBarInstance;
    private boolean isDone = false;

    public static LoadingBar getInstance() {
        if (loadingBarInstance == null) {
            loadingBarInstance = new LoadingBar();
        }
        return loadingBarInstance;
    }

    public void setLoadingState(int state) {
        this.loadingState = state;
    }

    public int getLoadingState() {
        return loadingState;
    }

    public boolean isDone() {
        return isDone;
    }

    public void setDone(boolean done) {
        isDone = done;
    }
}
