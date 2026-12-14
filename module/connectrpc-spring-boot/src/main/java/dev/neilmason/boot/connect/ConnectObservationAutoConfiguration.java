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

package dev.neilmason.boot.connect;

import dev.neilmason.connect.ConnectServiceRegistry;
import dev.neilmason.connect.GlobalConnectInterceptor;
import io.grpc.BindableService;
import io.micrometer.core.instrument.binder.grpc.GrpcServerObservationConvention;
import io.micrometer.core.instrument.binder.grpc.ObservationGrpcServerInterceptor;
import io.micrometer.observation.ObservationRegistry;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;

/**
 * {@link org.springframework.boot.autoconfigure.EnableAutoConfiguration
 * Auto-configuration} for instrumenting Connect protocol dispatch with Micrometer, by
 * registering {@link ObservationGrpcServerInterceptor} as a
 * {@link GlobalConnectInterceptor}.
 *
 * @author Neil Mason
 */
// Spring Boot's AutoConfigurationSorter sorts candidates alphabetically by
// fully-qualified
// class name before applying any before/after constraints -- "dev.neilmason..." sorts
// before "org.springframework.boot.micrometer.observation.autoconfigure..." with no
// explicit ordering declared, so without afterName below, @ConditionalOnBean(
// ObservationRegistry.class) is evaluated before Boot's own ObservationAutoConfiguration
// (a separate module since Spring Boot 4) has registered that bean, and this class backs
// off silently in any real app that gets ObservationRegistry from Boot's own
// autoconfiguration rather than a hand-wired bean. afterName (not a hard `after` class
// reference) avoids forcing a compile dependency on that module, which this library
// doesn't otherwise need.
@AutoConfiguration(after = ConnectAutoConfiguration.class,
		afterName = "org.springframework.boot.micrometer.observation.autoconfigure.ObservationAutoConfiguration")
@ConditionalOnClass({ BindableService.class, ObservationRegistry.class, ObservationGrpcServerInterceptor.class })
// ConnectServiceRegistry: see ConnectHealthAutoConfiguration for why gating on it (rather
// than connect.enabled directly) matters -- without it, this still registered a real
// ObservationGrpcServerInterceptor bean when Connect dispatch itself was disabled.
@ConditionalOnBean({ ObservationRegistry.class, ConnectServiceRegistry.class })
@ConditionalOnProperty(prefix = "connect", name = "observation.enabled", havingValue = "true", matchIfMissing = true)
public class ConnectObservationAutoConfiguration {

	@Bean
	@Order(0)
	@GlobalConnectInterceptor
	@ConditionalOnMissingBean
	public ObservationGrpcServerInterceptor connectObservationInterceptor(ObservationRegistry observationRegistry,
			ObjectProvider<GrpcServerObservationConvention> customConvention) {
		ObservationGrpcServerInterceptor interceptor = new ObservationGrpcServerInterceptor(observationRegistry);
		customConvention.ifAvailable(interceptor::setCustomConvention);
		return interceptor;
	}

}
