/*
 * Copyright 2026-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.neilmason.boot.connect.test.testapp;

import dev.neilmason.boot.connect.test.testapp.greet.v1.GreetServiceGrpc;
import dev.neilmason.boot.connect.test.testapp.greet.v1.SayHelloRequest;
import dev.neilmason.boot.connect.test.testapp.greet.v1.SayHelloResponse;
import io.grpc.stub.StreamObserver;

import org.springframework.stereotype.Component;

@Component
public class GreetServiceImpl extends GreetServiceGrpc.GreetServiceImplBase {

	@Override
	public void sayHello(SayHelloRequest request, StreamObserver<SayHelloResponse> responseObserver) {
		responseObserver.onNext(SayHelloResponse.newBuilder().setGreeting("Hello, " + request.getName() + "!").build());
		responseObserver.onCompleted();
	}

	@Override
	public void ack(SayHelloRequest request, StreamObserver<SayHelloResponse> responseObserver) {
		responseObserver.onNext(SayHelloResponse.getDefaultInstance());
		responseObserver.onCompleted();
	}

}
