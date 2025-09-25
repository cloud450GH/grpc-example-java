package org.example;

import com.example.example_service.ExampleRequest;
import com.example.example_service.ExampleResponse;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;

class ExampleUnitTest {

	@BeforeAll
	public static void beforeAll() throws IOException {
		ExampleServer.get().start(Main.PORT);
	}

	protected ExampleClient createTestClient() {
		return new ExampleClient("localhost:" + Main.PORT);
	}

	@Test
	public void testSyncRequest() {
		// Create our request object (parameter for our gRPC call)
		ExampleRequest request = ExampleRequest.newBuilder()
				.setExampleString("This is a test")
				.build();

		ExampleClient client = createTestClient();
		IO.println("Requesting a response from our server...");
		// Get and print return value
		ExampleResponse response = client.doExampleCall(request);
		IO.println("\tResponse was: " + response.getResponse());
	}

	@Test
	public void testAsyncRequest() {
		ExampleRequest request = ExampleRequest.newBuilder()
				.setExampleString("This is an async test")
				.build();

		// This feels clunky. If there's a better way to do this, LMK.
		StreamObserver<ExampleResponse> observer = new StreamObserver<>() {
			@Override
			public void onNext(ExampleResponse value) {
				IO.println("\tAsync response: " + value.getResponse());
			}
			@Override
			public void onError(Throwable t) {IO.println("\tAsync exception: " + t);}
			@Override
			public void onCompleted() {IO.println("\tAsync completed.");}
		};

		ExampleClient client = createTestClient();

		IO.println("Issuing ASYNC request...");
		client.doExampleCall(request, observer);
	}

	@AfterAll
	public static void afterAll() throws InterruptedException {
		ExampleServer.get().shutdown();
	}
}