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

package dev.neilmason.boot.connect.testapp;

import dev.neilmason.boot.connect.ConnectAutoConfiguration;
import dev.neilmason.boot.connect.ConnectHealthAutoConfiguration;
import dev.neilmason.boot.connect.ConnectObservationAutoConfiguration;
import io.grpc.BindableService;
import io.micrometer.core.instrument.binder.grpc.ObservationGrpcServerInterceptor;
import io.micrometer.observation.ObservationRegistry;
import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.micrometer.observation.autoconfigure.ObservationAutoConfiguration;
import org.springframework.boot.test.context.runner.ReactiveWebApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

// Backstops reviews/run-B-boot.md finding #1: every other test here gets its
// ObservationRegistry from a hand-declared @Configuration bean (see
// ConnectAutoConfigurationTests.ObservationRegistryConfiguration), which Spring always
// processes before any @AutoConfiguration class runs, regardless of declared ordering -- so
// that suite couldn't have caught ConnectObservationAutoConfiguration silently never
// activating against Boot's *real* ObservationAutoConfiguration (its own module since Spring
// Boot 4, sorted alphabetically ahead of this library's autoconfiguration with no explicit
// ordering declared). This runner loads that real autoconfiguration instead, the shape every
// actual Micrometer + Actuator Spring Boot app actually has.
class ConnectObservationAutoConfigurationOrderingTests {

	private final ReactiveWebApplicationContextRunner contextRunner = new ReactiveWebApplicationContextRunner()
		.withBean(BindableService.class, GreetServiceImpl::new)
		.withConfiguration(AutoConfigurations.of(ObservationAutoConfiguration.class, ConnectAutoConfiguration.class,
				ConnectHealthAutoConfiguration.class, ConnectObservationAutoConfiguration.class));

	@Test
	void observationRegistryFromBootsOwnAutoConfiguration_stillActivatesConnectObservationInterceptor() {
		this.contextRunner.run((context) -> {
			assertThat(context).hasSingleBean(ObservationRegistry.class);
			assertThat(context).hasSingleBean(ObservationGrpcServerInterceptor.class);
		});
	}

}
