package org.example;

import java.io.IOException;

public class Main {

	// hard-coding port for simplicity
	protected static final int PORT = 50001;

	static void main(String[] args) throws IOException, InterruptedException {
		IO.println("*****Example Start!*****");
		ExampleServer.main(args); // start a server
		ExampleClient.main(args); // run a client against it
		IO.println("*****Example End!*****");
	}
}
