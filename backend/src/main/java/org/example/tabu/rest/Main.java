package org.example.tabu.rest;

/** Entry point for running the REST API as a standalone process */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Server.start(8080);
    }
}
