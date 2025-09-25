package org.example;

import com.example.example_service.*;
import io.grpc.stub.StreamObserver;

// We are supposed to extend the generated base class, then override
// each of the methods declared in the .proto file.
public class ExampleServiceImpl extends ExampleServiceGrpc.ExampleServiceImplBase {

	// This is our example service call to override and provide proper implementation.
	@Override
	public void doExampleCall(ExampleRequest request, StreamObserver<ExampleResponse> responseObserver) {
		// Not a fan of having to do this try/catch block
		try {
			responseObserver.onNext(mapResponse(request));
			responseObserver.onCompleted();
		}
		catch (Throwable t) {
			responseObserver.onError(t);
		}
	}

	// Phony response builder, just for demo purposes.
	@SuppressWarnings("unused")
	protected ExampleResponse mapResponse(ExampleRequest request) {

		// We'll pretend to have an error/NPE if we find "null"
		if (request.getExampleString().contains("null")) {
			throw new NullPointerException();
		}

		String response = request.getExampleString().contains("async") ?
				"This is an async response!" :
				"This is a sync response";

		// Can conditionally return responses later.
		return ExampleResponse.newBuilder()
				.setResponse(response)
				.setError(ExampleError.newBuilder()
						.setErrId(0)
						.setErrMsg("No error")
						.build())
				.setSuccess(true)
				.build();
	}

	@Override
	public void shutdown(ExampleVoid v, StreamObserver<ExampleVoid> responseObserver) {
		try {
			// In practice, this operation doesn't really need to send a response
			// HOWEVER, we have to send something (via onNext(...)) before
			// we send onCompleted()
			ExampleServer.get().shutdown();
			responseObserver.onNext(ExampleVoid.getDefaultInstance());
			responseObserver.onCompleted();
		}
		catch (InterruptedException e) {
			responseObserver.onError(e);
		}
	}
}
