package org.example;

import io.grpc.Server;
import io.grpc.ServerBuilder;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class ExampleServer {

	// Singleton instance
	protected static final ExampleServer I = new ExampleServer();

	// Singleton getter
	public static ExampleServer get() {return I;}

	protected Server server;

	public void start(int port) throws IOException {
		if (server != null) {
			throw new IllegalStateException();
		}

		// Create our server object, register our "Example" service.
		server = ServerBuilder.forPort(port)
				.addService(new ExampleServiceImpl())
				.build();
		server.start();

		// Verify service was registered
		IO.println("Services offered by the server:");
		server.getServices().forEach(service -> {
			IO.println("\t" + service.getServiceDescriptor().getName());
		});
	}

	public void shutdown() throws InterruptedException {
		if (server != null) {
			IO.println("*****Stopping Server*****");
			// We'll just wait a bit then shutdown the server
			// This is mostly for async calls to finish up for
			// our simple test cases
			server.awaitTermination(3, TimeUnit.SECONDS);
			server = null;
		}
	}

	static void main(String[] args) throws IOException {
		IO.println("*****Starting Server*****");
		ExampleServer.get().start(Main.PORT);
	}
}
