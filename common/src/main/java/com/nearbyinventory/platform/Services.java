package com.nearbyinventory.platform;

import java.util.ServiceLoader;

/**
 * Resolves loader-specific service implementations via {@link ServiceLoader}.
 */
public final class Services {
        public static final Platform PLATFORM = load(Platform.class);

        private Services() {
        }

        private static <T> T load(Class<T> service) {
                return ServiceLoader.load(service)
                        .findFirst()
                        .orElseThrow(() -> new IllegalStateException("No implementation registered for " + service.getName()));
        }
}
