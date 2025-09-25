package org.example;

import com.example.example_service.ExampleRequest;
import com.example.example_service.ExampleResponse;
import com.example.example_service.ExampleServiceGrpc;
import com.example.example_service.ExampleVoid;
import io.grpc.Channel;
import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;
import io.grpc.stub.StreamObserver;

public class ExampleClient {

	// There are two stubs for making the RPC call: sync & async
	protected ExampleServiceGrpc.ExampleServiceStub asyncStub;
	protected ExampleServiceGrpc.ExampleServiceBlockingStub syncStub;

	public ExampleClient(String address) {
		Channel channel = Grpc.newChannelBuilder(
						address,
						// As this is an example, not going to stress security
						// In production, yeah, secure your connections.
						InsecureChannelCredentials.create())
				.build();

		// Create sync/async stubs
		asyncStub = ExampleServiceGrpc.newStub(channel);
		syncStub = ExampleServiceGrpc.newBlockingStub(channel);
	}

	public ExampleResponse doExampleCall(ExampleRequest request) {
		return syncStub.doExampleCall(request);
	}

	public void doExampleCall(ExampleRequest request, StreamObserver<ExampleResponse> observer) {
		asyncStub.doExampleCall(request, observer);
	}

	@SuppressWarnings("unused")
	public void requestShutdown() {
		var result = syncStub.shutdown(ExampleVoid.getDefaultInstance());
	}

	public static void main(String[] args) {
		IO.println("*****Starting Client*****");
		ExampleClient client = new ExampleClient("localhost:" + Main.PORT);

		ExampleRequest request = ExampleRequest.newBuilder()
				.setExampleString("This is an example string")
				.build();

		ExampleResponse response = client.doExampleCall(request);
		IO.println("Response for doExampleCall: " + response.getResponse());
		// We'll issue a shutdown request to cleanly end
		// the example program.
		client.requestShutdown();

		IO.println("*****Stopping Client*****");
	}
}
